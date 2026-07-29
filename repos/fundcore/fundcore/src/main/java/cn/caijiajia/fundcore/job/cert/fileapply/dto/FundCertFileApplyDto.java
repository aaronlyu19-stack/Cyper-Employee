package cn.caijiajia.fundcore.job.cert.fileapply.dto;

import lombok.*;

/**
 * 文件申请dto
 *
 * @author wanweiying
 * @className FundCertFileApplyDto
 * @date 2025/10/23 11:27
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FundCertFileApplyDto {

    /**
     * 请求资方
     */
    private String bank;

    /**
     * 日期
     */
    private String bizDate;
}
