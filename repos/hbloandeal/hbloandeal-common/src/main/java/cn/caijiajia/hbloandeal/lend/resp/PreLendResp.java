package cn.caijiajia.hbloandeal.lend.resp;

import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款提交
 * @author wangtingting
 * */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreLendResp {

    @ApiModelProperty("下一步动作")
    private LendSubmitNextStep lendSubmitNextStep;

    private OpenAccount openAccount;

    private TransactionCode transactionCode;

    private NeedFaceIdentifyResp faceIdentifyResp;

    private PbcAgreementResp pbcAgreement;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @ApiModelProperty("代理域名")
    private String assetBankProxyTag;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OpenAccount {
        @ApiModelProperty("开户地址")
        private  String redirectUrl;
        @ApiModelProperty("失败原因")
        private String failedInfo;
        @ApiModelProperty("开户状态")
        private String openAcctStatus;

        private ShowMoreBanksAlert showMoreBanksAlert;

        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class ShowMoreBanksAlert {
            @ApiModelProperty("是否弹窗")
            private boolean showAlert;
            @ApiModelProperty("文案")
            private String message;
            @ApiModelProperty("按钮文案")
            private String buttonMessage;
        }
    }


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionCode {

        /** 资方token*/
        private String bankInfoToken;

        @ApiModelProperty("资方Banks")
        private String banks;

        @ApiModelProperty("资方assetIds")
        private String assetIds;

        @ApiModelProperty("电话")
        private String mobile;

        @ApiModelProperty("动码发送及验证使用场景")
        private String scene;

    }

}
