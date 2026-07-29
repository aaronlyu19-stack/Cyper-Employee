package cn.caijiajia.hbloandeal.lend.v2.prelend;

import cn.caijiajia.hbloandeal.contants.LendSubmitNextStep;
import cn.caijiajia.hbloandeal.lend.resp.NeedFaceIdentifyResp;
import cn.caijiajia.hbloandeal.lend.resp.PbcAgreementResp;
import cn.caijiajia.hbloandeal.lend.v2.common.*;
import cn.caijiajia.hbloandeal.lend.v4.ToastInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * PreLendV2Resp - prelendRest
 *
 * @author: huang_jiangling
 * @date: 2019/11/7
 **/
@Getter
@Setter
@NoArgsConstructor
public class PreLendV2Resp extends SupplementCommonBo {

    @ApiModelProperty("下一步动作")
    private LendSubmitNextStep lendSubmitNextStep;

    private OpenAccount openAccount;

    private TransactionCode transactionCode;

    private NeedFaceIdentifyResp faceIdentifyResp;

    private PbcAgreementResp pbcAgreement;

    @ApiModelProperty("是否从贷中补件可选弹窗来")
    private Boolean isOptionalSupplement;

    @ApiModelProperty("反欺诈交易安全唯一标志，基于借款提交生成")
    private String tradeSafeToken;

    @ApiModelProperty("代理域名")
    private String assetBankProxyTag;

    @ApiModelProperty("借款倒计时唯一流水号")
    private String bizSerial;

    @ApiModelProperty("轻资产h5所在地弹框")
    private LightH5LendLocationAlert lightH5LendLocationAlert;

    @ApiModelProperty("拦截码")
    private String reasonCode;

    @ApiModelProperty("拦截原因")
    private String reasonDesc;

    @ApiModelProperty("金额超出范围二次路由标识")
    private boolean amountOverSecondReRouteFlag = false;

    @ApiModelProperty("可用额度")
    private Integer availableMaxLend;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OpenAccount {
        @ApiModelProperty("开户地址")
        private String redirectUrl;
        @ApiModelProperty("失败原因")
        private String failedInfo;
        @ApiModelProperty("开户状态")
        private String openAcctStatus;

        @ApiModelProperty("H5开户页面关闭上限次数")
        private Integer backLimitCount;

        private ShowMoreBanksAlert showMoreBanksAlert;

        @ApiModelProperty("资方")
        private String bank;

        @Data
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


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionCode {
        /**
         * 资方token
         */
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

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LightH5LendLocationAlert {

        /** 标题栏 */
        private String title;

        /** 提示 */
        private String tips;

        /** 输入框标题 */
        private String inputKey;

        /**输入框内容*/
        private String inputValue;

        /**
         * 拒绝按钮信息
         */
        private ConfirmInfo.NegativeInfo negativeInfo;

        /**
         * 成功按钮信息
         */
        private ConfirmInfo.PositiveInfo positiveInfo;

        /** 底部提示 */
        private String bottomTips;

    }


    @Builder(toBuilder = true)
    public PreLendV2Resp(TryLendV2NextStep nextStep, ConfirmInfo confirmInfo, AlertInfo alertInfo,
                         String announcement, LoanSupplementInfo loanSupplementList, ContactInfo contactInfo,
                         ExitInterceptInfo exitInterceptInfo, List<LoanQuestion> loanQuestions,
                         String loanSupplementUniqueId, String loanLifeToken,
                         LendSubmitNextStep lendSubmitNextStep, OpenAccount openAccount, TransactionCode transactionCode,
                         NeedFaceIdentifyResp faceIdentifyResp, PbcAgreementResp pbcAgreement, Boolean isOptionalSupplement, boolean needSupplementContact, String tradeSafeToken, String mpaasRouteUrl,
                         LightH5LendLocationAlert lightH5LendLocationAlert, String riskBlockType, ConfirmInfo blockConfirmInfo, AlertInfo blockAlertInfo, ToastInfo toastInfo,String reasonCode,
                         String reasonDesc,Integer supplementSkipUpperLimit,String needSupplementItem, boolean amountOverSecondReRouteFlag,Integer availableMaxLend) {
        super(nextStep, confirmInfo, alertInfo, announcement, loanSupplementList, contactInfo, exitInterceptInfo, loanQuestions, loanSupplementUniqueId, loanLifeToken,needSupplementContact,mpaasRouteUrl,riskBlockType,blockConfirmInfo,blockAlertInfo,toastInfo,supplementSkipUpperLimit,needSupplementItem);

        this.lendSubmitNextStep = lendSubmitNextStep;
        this.openAccount = openAccount;
        this.transactionCode = transactionCode;
        this.faceIdentifyResp = faceIdentifyResp;
        this.pbcAgreement = pbcAgreement;
        this.isOptionalSupplement = isOptionalSupplement;
        this.tradeSafeToken = tradeSafeToken;
        this.lightH5LendLocationAlert = lightH5LendLocationAlert;
        this.reasonCode = reasonCode;
        this.reasonDesc = reasonDesc;
        this.amountOverSecondReRouteFlag = amountOverSecondReRouteFlag;
        this.availableMaxLend = availableMaxLend;

    }
}
