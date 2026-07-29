package cn.caijiajia.fundcore.job.offlineRepay.dto;

import lombok.*;

/**
 * 贷后数据通知job入参
 *
 * @author wwy
 * @since 2025/11/18
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CompensatoryNotifyDto {
    /**
     * 请求资方
     */
    private String bank;

    /**
     * 日期
     */
    private String bizDate;
}
