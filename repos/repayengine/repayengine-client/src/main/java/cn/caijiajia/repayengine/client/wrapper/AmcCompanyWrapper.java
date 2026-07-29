package cn.caijiajia.repayengine.client.wrapper;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * AMC 信息
 *
 * @author: wuqingwu
 * @create: 2025/07/10 15:19
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AmcCompanyWrapper {

    @ApiModelProperty("amc编码")
    private String amcCode;
    @ApiModelProperty("amc公司")
    private String amcCompany;
    @ApiModelProperty("统一社会信用代码")
    private String unifiedSocialCreditCode;
    @ApiModelProperty("AMC分润比例（1）")
    private BigDecimal profitSharingRatio1;
    @ApiModelProperty("AMC分润比例（2）")
    private BigDecimal profitSharingRatio2;
    @ApiModelProperty("分账类型")
    private String splitProfitsType;
}
