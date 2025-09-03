package src.softproject.chatdemo.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import org.apache.ibatis.annotations.Mapper;
import src.softproject.chatdemo.entity.AiDiagnosis;

/**
 * AI诊断记录Mapper接口
 */
@Mapper
public interface AiDiagnosisMapper extends BaseMapper<AiDiagnosis> {


}