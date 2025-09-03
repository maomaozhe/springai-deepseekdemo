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

package src.softproject.chatdemo.controller;



import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import src.softproject.chatdemo.dto.AiDiagnosisRequest;
import src.softproject.chatdemo.service.SAAChatService;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author yuluo
 * @author <a href="mailto:yuluo08290126@gmail.com">yuluo</a>
 */

@RestController
@Tag(name = "Chat APIs")
@RequestMapping("/api/v1")
public class SAAChatController {

	private final SAAChatService chatService;


	public SAAChatController(SAAChatService chatService) {
		this.chatService = chatService;

	}

	/**
	 * Send the specified parameters to get the model response.
	 * 1. When the send prompt is empty, an error message is returned.
	 * 2. When sending a model, it is allowed to be empty, and when the parameter has a value and
	 * 	  is in the model configuration list, the corresponding model is called. If there is no return error.
	 * 	  If the model parameter is empty, set the default model. qwen-plus
	 * 3. The chatId chat memory, passed by the front-end, is of type Object and cannot be repeated
	 */
	//流式输出
	@PostMapping("/chat")
	@Operation(summary = "DashScope Flux Chat")
	public Flux<String> chat(
			HttpServletResponse response,
			@Validated @RequestBody AiDiagnosisRequest request
	) {



		response.setCharacterEncoding("UTF-8");
		return chatService.chat(request);
	}


	@PostMapping("/diagnosis")
//	@ApiOperation("AI诊断：先查询历史，没有则生成新的")
	public Object aiDiagnosis(@Valid @RequestBody AiDiagnosisRequest request) {
		return chatService.aiDiagnosis(request);
	}






}
