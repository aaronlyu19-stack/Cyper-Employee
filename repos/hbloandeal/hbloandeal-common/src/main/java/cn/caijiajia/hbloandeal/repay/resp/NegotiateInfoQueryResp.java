package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 展期信息查询返回
 *
 * @author 陈烨婷
 * @date 2023/11/28 3:27 下午
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NegotiateInfoQueryResp {

    @ApiModelProperty("跳转步骤")
    private String jumpStep;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("协商还款金额")
    private String negotiateAmountDesc;
    @ApiModelProperty("减免金额")
    private String deductAmountDesc;
    @ApiModelProperty("首期还款日")
    private String firstRepayDate;
    @ApiModelProperty("还款计划")
    private List<NegotiateStagePlan> negotiateStagePlanList;
    @ApiModelProperty("银行卡信息")
    private BankCard bankCard;
    @ApiModelProperty("赋强公正确认页 & 申请步骤失败页")
    private NotaryPageBo notaryPageBo;
    @ApiModelProperty("协商还款期数")
    private String negotiateStageSum;
    @ApiModelProperty("每月应还金额")
    private String monthlyAmount;
    @ApiModelProperty("人脸识别弹窗")
    private FaceIdentifyPopInfo faceIdentifyPopInfo;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotaryPageBo {
        @ApiModelProperty("图片url")
        private String imageUrl;

        @ApiModelProperty("描述文案")
        private String desc;

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("提示")
        private String prompt;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NegotiateStagePlan {
        @ApiModelProperty("第几期")
        private String stageNo;
        @ApiModelProperty("应还款日 yyyy/mm/dd")
        private String repaymentDate;
        @ApiModelProperty("应还款金额")
        private String leftAmount;
    }


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BankCard {
        @ApiModelProperty("开户行")
        private String bankName;
        @ApiModelProperty("银行卡号")
        private String cardNo;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FaceIdentifyPopInfo {
        @ApiModelProperty("人脸识别")
        private String title;
        @ApiModelProperty("弹窗内容文案")
        private String content;
        @ApiModelProperty("弹窗描述")
        private String desc;
        @ApiModelProperty("弹窗提示")
        private String prompt;
        @ApiModelProperty("按钮文字")
        private String btnText;
    }


}
