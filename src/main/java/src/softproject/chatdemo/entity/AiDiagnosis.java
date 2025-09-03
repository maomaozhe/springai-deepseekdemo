package src.softproject.chatdemo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * AI诊断记录实体类
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("clinic_ai_diagnosis")
public class AiDiagnosis {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 租户id
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 患者id
     */
    @TableField("patient_id")
    private Long patientId;


    /**
     * 医生id
     */
    @TableField("doctor_id")
    private Long doctorId;


    /**
     * 诊断类型：1-症状描述；2-检查结果；3-其他
     */
    @TableField("diagnosis_type")
    private Integer diagnosisType;

    /**
     * 问题/症状描述
     */
    @TableField("user_query")
    private String userQuery;

    /**
     * AI诊断回复
     */
    @TableField("ai_response")
    private String aiResponse;





    /**
     * 创建时间
     */
    @TableField(value = "gmt_create", fill = FieldFill.INSERT)
    private LocalDateTime gmtCreate;

    /**
     * 更新时间
     */
    @TableField(value = "gmt_modified", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime gmtModified;
}