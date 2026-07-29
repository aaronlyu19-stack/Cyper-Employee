package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleTip;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import cn.caijiajia.hbloandeal.lend.resp.RepaymentTrialResp;
import cn.caijiajia.hbloandeal.repay.bo.AmcPopupInfoBo;
import cn.caijiajia.hbloandeal.repay.bo.FeeDetailDescription;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.req
 * @date:2020/8/26
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页-还款校验返回参数")
public class PendingRepayCheckSubmitResp {

    @ApiModelProperty("AMC弹窗信息")
    private AmcPopupInfoBo amcPopupInfo;

    @ApiModelProperty("确认框提示信息")
    private ConfirmInfo confirmInfo;

    @ApiModelProperty("挽留弹窗还款优化6.0")
    private ConfirmInfoV2 confirmInfoV2;

    @ApiModelProperty("产品类型")
    private String productType;

    @ApiModelProperty("卡片详情信息列表")
    private List<CardBriefResp> cards;

    @ApiModelProperty("卡片详情信息列表")
    private RepayDebitVo debit;

    @ApiModelProperty("支付工具顺序")
    private List<RepayToolVo> repayTool;

    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    @ApiModelProperty("实际还款金额")
    private Integer actualRepayAmount;

    @ApiModelProperty("24还款金额")
    private Integer normalRepayAmount;

    @ApiModelProperty("AMC支付金额")
    private Integer amcPayAmount;

    @ApiModelProperty("AMC支付描述")
    private String amcPayDesc;

    @ApiModelProperty("最少还款金额")
    private Integer minRepayAmount;

    @ApiModelProperty("最大还款金额")
    private Integer maxRepayAmount;

    @ApiModelProperty("支持的第三方支付类型")
    private List<String> thirdPayTypeList;

    @ApiModelProperty("支持的第三方支付类型")
    private List<ThirdPayVo> thirdPayList;

    @ApiModelProperty("添加新储蓄卡话术")
    private String addDebitCardTip;

    @ApiModelProperty("放款资方")
    private String assetBank;

    @ApiModelProperty("放款机构")
    private String assetId;

    @ApiModelProperty("放款资金包")
    private String assetProductId;

    @ApiModelProperty("当前还款提交资方是否需要后置验码")
    private Boolean vcodePostVerify;

    @ApiModelProperty("还款金额组成")
    private RepayAmountComponent repayAmountComponent;

    @ApiModelProperty("溢缴款")
    private Overpayment overpayment;

    @ApiModelProperty("返现金额")
    private Integer rebateAmount;

    @ApiModelProperty("线下还款")
    private ReverseRepayVo reverseRepay;

    @ApiModelProperty("返现提示")
    private String rebateTip;

    @ApiModelProperty("返现说明")
    private String rebateTipExplain;

    @ApiModelProperty("禁用换绑卡")
    private Boolean concealBindEntry;

    @ApiModelProperty("还款卡不存在提示")
    private String notExistRepayCardTips;

    @ApiModelProperty("禁用换绑卡提示")
    private String concealEntryTips;

    @ApiModelProperty("是否展示提前结清违约金")
    private Boolean showEarlySettleFee;

    @ApiModelProperty("提前结清违约金")
    private Integer earlySettleFee;

    @ApiModelProperty("还款金额明细")
    private RepayAmtDetails repayAmtDetails;

    @ApiModelProperty("支付方式样式信息")
    private RepayToolStyle repayToolStyle;

    @ApiModelProperty("还款check页底部提示信息")
    private String repayBottomTips;

    @ApiModelProperty("还款优惠券信息列表")
    private List<RepaymentTrialResp.RepayCoupon> couponBoList;

    @ApiModelProperty("是否新流程获取还款优惠券")
    private Boolean newProcessGetCoupons = false;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayToolStyle {

        @ApiModelProperty("推荐支付方式是否折叠")
        private Boolean recommendSetFold;

        @ApiModelProperty("其他支付方式是否折叠")
        private Boolean otherSetFold;

    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContractInfo {

        @ApiModelProperty("协议描述")
        private String contractDesc;

        @ApiModelProperty("协议跳转链接")
        private String contractUrl;

        @ApiModelProperty("协议场景code")
        private String contractSceneCode;

        @ApiModelProperty("协议场景子code")
        private String contractSubSceneCode;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayAmtDetails {

        @ApiModelProperty("费项列表")
        private List<FeeDetailDescription> feeItemList;

        @ApiModelProperty("本金")
        private String capitalAmt;

        @ApiModelProperty("息费")
        private String interestFeeAmt;

        @ApiModelProperty("提前结清手续费")
        private String earlySettleFeeAmt;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReverseRepayVo {

        @ApiModelProperty("线下还款显示名称")
        private String displayName;

        @ApiModelProperty("线下还款描述")
        private String description;


        @ApiModelProperty("线下还款银行卡描述")
        private String cardDescription;

        @ApiModelProperty("线下还款允许时间")
        private String repayAllowTime;

        @ApiModelProperty("是否选中")
        private Boolean defaultSelected;

        @ApiModelProperty("是否不可点击")
        private Boolean available;

    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDebitVo {
        @ApiModelProperty("还款银行卡描述")
        private String cardDescription;

        @ApiModelProperty("显示名称")
        private String displayName;

        @ApiModelProperty("默认展示的卡张数")
        private Integer unfoldCardNum;

        @ApiModelProperty("资方支持说明")
        private String assetSupportDesc;

        @ApiModelProperty("卡片详情信息列表")
        private List<CardBriefResp> cards;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ThirdPayVo {

        @ApiModelProperty("标签名称")
        private String tag;

        @ApiModelProperty("文案描述")
        private String description;

        @ApiModelProperty("支付方式-显示")
        private String repayWayName;

        @ApiModelProperty("支付方式")
        private String repayWay;

        @ApiModelProperty("是否选中")
        private Boolean defaultSelected;

        @ApiModelProperty("是否不可点击")
        private Boolean available;

    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Overpayment {

        @ApiModelProperty("溢缴款金额")
        private Integer overpaymentAmount;

        @ApiModelProperty("是否选中")
        private Boolean defaultSelected;

        @ApiModelProperty("溢缴款icon url")
        private String overpaymentIconUrl;

    }

    @ApiModelProperty("提前结清提示")
    private EarlySettleTip earlySettleTip;

    @ApiModelProperty("是否是提前结清")
    private Boolean earlySettle = false;

    @ApiModelProperty("弹框信息")
    private PopInfo popInfo;

    @ApiModelProperty("需要客服审核的订单号/帐期号集合")
    private List<String> earlySettleOrderNoList;

    @ApiModelProperty("是否展示弹框")
    private boolean showDialog = false;

    @ApiModelProperty("还款token")
    private String repayToken;

    @ApiModelProperty("注册手机号")
    private String registerMobile;

    @ApiModelProperty("采集行为ID")
    private String behaviorId;

    /**
     * {@link cn.caijiajia.hbloandeal.repay.bo.common.RepayOrderTypeEnum}
     */
    @ApiModelProperty("还款订单类型")
    private String repayOrderType;

    @ApiModelProperty("试算子类型")
    private String trialSubType;

    /**
     * 信息采集traceid
     */
    @JSONField(name = "traceid")
    private String traceId;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ConfirmInfo {
        @ApiModelProperty("弹窗提示文案")
        private String message;

        @ApiModelProperty("弹窗标题")
        private String title;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ConfirmInfoV2 {

        @ApiModelProperty("提前结清挽留弹窗弹出页面类型，由策略输出，透传给前端")
        private String earlySettlePageType;

        @ApiModelProperty("已使用优惠券弹窗")
        private RepayCheckCouponUsedPopUp repayCheckCouponUsedPopUp;

        @ApiModelProperty("无优惠券提前还款挽留弹窗")
        private RepayCheckCouponPopUp repayCheckCouponPopUp;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayToolVo {
        @ApiModelProperty("支付方式类型")
        private String type;

        @ApiModelProperty("顺序")
        private Integer order;

        @ApiModelProperty("是否折叠")
        private Boolean fold;

        @ApiModelProperty("分组表识")
        private String groupFlag;

        @ApiModelProperty("默认选中")
        private Boolean defaultChosen;

        @ApiModelProperty("支付方式对应协议信息")
        private ContractInfo repayTypeContractInfo;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayCheckCouponPopUp {
        @ApiModelProperty("弹窗标题")
        private String title;
        @ApiModelProperty("按期还款标题")
        private String repayPlanTitle;
        @ApiModelProperty("按期还款提示")
        private String repayPlanTips;
        @ApiModelProperty("提升额度标题")
        private String raiseLimitTitle;
        @ApiModelProperty("累计信用标题")
        private String raiseCreditTitle;
        @ApiModelProperty("享福利标题")
        private String welfareTitle;
        @ApiModelProperty("提升额度内容")
        private String raiseLimitContent;
        @ApiModelProperty("累计信用内容")
        private String raiseCreditContent;
        @ApiModelProperty("享福利内容")
        private String welfareContent;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayCheckCouponUsedPopUp {
        @ApiModelProperty("弹窗标题")
        private String title;

        @ApiModelProperty("优惠券名称")
        private String couponName;

        @ApiModelProperty("优惠金额描述")
        private String couponAmountDesc;

        @ApiModelProperty("享受优惠提示")
        private String couponTips;

        @ApiModelProperty("使用优惠券的描述")
        private String couponUsedDesc;
    }
}
