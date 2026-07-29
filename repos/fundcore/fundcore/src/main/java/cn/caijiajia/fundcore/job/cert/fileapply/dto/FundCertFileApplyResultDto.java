package cn.caijiajia.fundcore.job.cert.fileapply.dto;

import lombok.*;

/**
 * 文件申请结果dto
 *
 * @author wanweiying
 * @className FundCertFileApplyResultDto
 * @date 2025/10/27 16:39
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class FundCertFileApplyResultDto {

    /**
     * 请求资方
     */
    private String bank;

    /**
     * 日期
     */
    private String bizDate;
}
