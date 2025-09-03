package src.softproject.chatdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiDiagnosisResponse {

    /**
     * 诊断记录ID
     */
    private Long id;


    /**
     * 用户输入的问题/症状描述
     */
    private String userQuery;

    /**
     * AI诊断回复
     */
    private String aiResponse;

    /**
     * 创建时间
     */
    private LocalDateTime gmtCreate;
    
    /**
     * 是否来自历史记录
     */
    private Boolean isFromHistory;
}