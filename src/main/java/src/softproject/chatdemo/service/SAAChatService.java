/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package src.softproject.chatdemo.service;

import java.time.LocalDateTime;
 

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import org.springframework.ai.chat.client.ChatClient;
 
import org.springframework.stereotype.Service;
import src.softproject.chatdemo.dto.AiDiagnosisRequest;
import src.softproject.chatdemo.dto.AiDiagnosisResponse;
import src.softproject.chatdemo.entity.AiDiagnosis;
import src.softproject.chatdemo.mapper.AiDiagnosisMapper;


import javax.validation.Valid;

/**
 * @author yuluo
 * @author <a href="mailto:yuluo08290126@gmail.com">yuluo</a>
 */

@Service
public class SAAChatService {

	private static final Logger log = LoggerFactory.getLogger(SAAChatService.class);

	private final ChatClient chatClient;

	@Resource
	private AiDiagnosisMapper aiDiagnosisMapper;

    public SAAChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }


    //流式输出， 需要租户id 病人id 医生id 然后流式返回 / 写入数据库
	public Flux<String> chat(AiDiagnosisRequest request) {

		QueryWrapper<AiDiagnosis> queryWrapper = new QueryWrapper<>();
		//TODO: 租户id
		queryWrapper.eq("tenant_id", request.getTenantId())
				.eq("patient_id", request.getPatientId())
				.eq("doctor_id", request.getDoctorId())
				.orderByDesc("gmt_create")
				.last("LIMIT 1");

		AiDiagnosis existingDiagnosis = aiDiagnosisMapper.selectOne(queryWrapper);
		if (existingDiagnosis != null) {
			return Flux.just(existingDiagnosis.getAiResponse());
		}

		String prompt = String.format(
				"你现在是医生的辅助工具，请你以严谨的态度，科学的依据，根据以下症状进行医学诊断分析，请使用Markdown格式返回，包含以下结构：\n" +
					"## 体格检查建议\n" +
					"## 辅助检查建议\n" +
					"## 初步诊断\n" +
					"## 诊断依据\n" +
					"## 注意事项\n\n" +
					"患者症状：%s\n\n" +
					"请用中文回答，使用**加粗**、*斜体*等Markdown格式突出重点内容。",
				request.getSymptoms()
		);

		Flux<String> contentFlux = chatClient.prompt().user(prompt).stream().content();
		Flux<String> shared = contentFlux.share();

		shared.collectList().publishOn(Schedulers.boundedElastic()).subscribe(parts -> {
			String full = String.join("", parts);
			AiDiagnosis diagnosis = AiDiagnosis.builder()
					.tenantId(request.getTenantId())
					.patientId(request.getPatientId())
					.doctorId(request.getDoctorId())
					.diagnosisType(1)
					.userQuery(request.getSymptoms())
					.aiResponse(full)
					.gmtCreate(LocalDateTime.now())
					.gmtModified(LocalDateTime.now())
					.build();
			aiDiagnosisMapper.insert(diagnosis);
		}, err -> {
			log.error("保存AI诊断失败：{}", err.getMessage(), err);
		});

		return shared;
	}





	public Object aiDiagnosis(@Valid AiDiagnosisRequest request) {

		try {
			// 1. 先查询是否已有该病人的AI诊断记录
			QueryWrapper<AiDiagnosis> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("tenant_id", request.getTenantId())
					.eq("patient_id", request.getPatientId())
					.eq("doctor_id", request.getDoctorId())
					.orderByDesc("gmt_create")
					.last("LIMIT 1");

			AiDiagnosis existingDiagnosis = aiDiagnosisMapper.selectOne(queryWrapper);

			if (existingDiagnosis != null) {
				// 2. 如果有记录，返回历史诊断结果
				return AiDiagnosisResponse.builder()
						.id(existingDiagnosis.getId())
						.userQuery(existingDiagnosis.getUserQuery())
						.aiResponse(existingDiagnosis.getAiResponse())
						.gmtCreate(existingDiagnosis.getGmtCreate())
						.isFromHistory(true) // 标记这是历史记录
						.build();
			}

			// 3. 如果没有记录，调用AI接口生成诊断（同步）
			String prompt = String.format(
					"你现在是医生的辅助工具，请你以严谨的态度，科学的依据，根据以下症状进行医学诊断分析，请使用Markdown格式返回，包含以下结构：\n" +
						"## 体格检查建议\n" +
						"## 辅助检查建议\n" +
						"## 初步诊断\n" +
						"## 诊断依据\n" +
						"## 注意事项\n\n" +
						"患者症状：%s\n\n" +
						"请用中文回答，使用**加粗**、*斜体*等Markdown格式突出重点内容。",
					request.getSymptoms()
			);
			String aiResponse = chatClient.prompt().user(prompt).call().content();

			// 4. 保存到数据库
			AiDiagnosis diagnosis = AiDiagnosis.builder()
					.tenantId(request.getTenantId())
					.patientId(request.getPatientId())
					.doctorId(request.getDoctorId())
					.diagnosisType(1)
					.userQuery(request.getSymptoms())
					.aiResponse(aiResponse)
					.gmtCreate(LocalDateTime.now())
					.gmtModified(LocalDateTime.now())
					.build();

			aiDiagnosisMapper.insert(diagnosis);

			// 5. 返回新生成的诊断结果
			return AiDiagnosisResponse.builder()
					.id(diagnosis.getId())
					.userQuery(diagnosis.getUserQuery())
					.aiResponse(diagnosis.getAiResponse())
					.gmtCreate(diagnosis.getGmtCreate())
					.isFromHistory(false) // 标记这是新生成的
					.build();

		} catch (Exception e) {
			log.error("Error in AI diagnosis: {}", e.getMessage(), e);
			throw new RuntimeException("AI诊断失败", e);
		}


	}
}
