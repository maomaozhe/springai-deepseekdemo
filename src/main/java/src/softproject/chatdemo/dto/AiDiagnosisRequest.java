package src.softproject.chatdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDiagnosisRequest {


    
    @NotNull(message = "租户ID不能为空")
    private Long tenantId;

    @NotNull(message = "患者ID不能为空")
    private Long patientId;
    

    private String symptoms;
    
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
}