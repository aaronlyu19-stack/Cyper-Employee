package cn.caijiajia.hbloandeal.bo.preloan.resp;

import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.SupplementCommonBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预借款提交返回
 *
 * @author gyk
 * @date 2022/8/25 2:31 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreSubmitResp extends SupplementCommonBo {

    @ApiModelProperty("业务类型")
    private String bizType;

    @ApiModelProperty("借款生命周期")
    private String loanLifeToken;

    @ApiModelProperty("下一步枚举")
    private LendSubmitNextStep lendSubmitNextStep;

    @ApiModelProperty("动码信息")
    private TransactionCode transactionCode;

    @ApiModelProperty("代理域名标识")
    private String assetBankProxyTag;

    @ApiModelProperty("反欺诈交易安全唯一标志")
    private String tradeSafeToken;

    @ApiModelProperty("强制阅读相关")
    private PbcAgreementResp pbcAgreement;


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionCode {

        @ApiModelProperty("电话")
        private String mobile;

        @ApiModelProperty("动码发送及验证使用场景")
        private String scene;

    }
}
