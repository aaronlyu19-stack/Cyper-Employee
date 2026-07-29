package cn.caijiajia.hbloandeal.bo.insure;

import cn.caijiajia.hbloandeal.bo.LoanExtendInfo;
import cn.caijiajia.loanproduct.common.Resp.StagePlanDetailResp;
import lombok.*;

import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午7:29 2018/3/8
 * @Description:
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendInfoDetailResp {

    /** 订单总期数 */
    private Integer stageTotal;

    /** 订单状态 */
    private String orderStatus;

    /** 借款储蓄卡返回封装 */
    private String loanCreditCard;

    /** 借款信用卡银行 */
    private String loanCreditCardBankName;

    /** 借款信用卡银行Url */
    private String loanCreditCardBankPicUrl;

    /** 借款信用卡卡尾号 */
    private String loanCreditCardShortCardNo;

    /** 还款卡尾号 */
    private String repaymentCardShortCardNo;

    /** 借款金额 */
    private String lendPrinciple;

    /** 还款日 */
    private String lendDate;

    /** 借款储蓄卡名称 */
    private String loanCardString;

    /** orderId:历史原因 */
    private String orderNo;

    /** 借款状态话术返回 */
    private String lendingInstitute;

    /** 选择方式 */
    private String selectWay;

    /** 还款卡描述 */
    private String repaymentCard;

    /** 还款卡名称 */
    private String repaymentCardBankName;

    /** 还款卡logo, url */
    private String repaymentCardBankPicUrl;

    /** 状态描述 */
    private String statusDesp;

    /** 逾期金额 */
    private String exceedTotal;

    /** 小青消息 */
    private String detailMsg;

    /** 是卡标志 */
    private Boolean debitFlag;

    private String captions;

    /** 失败原因 */
    private String failReason;


    /** 储蓄卡列表 */
    private List<DebitCard> debitCards;

    /** 订单集合 */
    private List<PlanDetailInfo> allPlanList;

    /** 已经支付列表 */
    private List<PlanDetailInfo> repaidList;

    /** 可用的付款方式 */
    private List<String> availableThirdPay;

    /** 借款扩展相关：比如保险，付费会员信息 */
    private List<LoanExtendInfo> loanExtendInfo;

    /** 放款银行 **/
    private String bank;

    /** 放款机构assetId **/
    private String assetId;

    /**
     * 订单描述，如：上海银行用来展示二类户
     */
    private String orderDesp;

    /**
     * 当是大额贷时，重新发起借款url返回
     * */
    private String relendUrl;

    private boolean downgrading;  //是否降级  服务端用

    private Integer repaidStage;        //已还分期

    /**
     * 出让机构
     * */
    private String soldTo;

    @Setter
 @Getter
    public static class DebitCard {

        /** 银行URL */
        private String bankPicUrl;

        /** 银行code */
        private String bankCode;

        /** 是否为默认卡 */
        private Boolean isDefault;

        /** 卡信息 */
        private String cardInfo;

        /** 卡短号 */
        private String shortCardNo;

        /** 卡ID */
        private String cardId;

        /** 还款金额限制 */
        private Integer deductLimit;

        /** 银行名称 */
        private String bankName;
    }

    @Setter
 @Getter
    public static class PlanDetailInfo {

        /** 本金 */
        private String principle;

        /** 本金v2 */
        private String principleV2;

        /** 已还金额 */
        private String paid;

        /** 是否到期 */
        private Boolean expired;

        /** 颜色 */
        private String color;

        /** 期数 */
        private Integer stage;

        /** 还款日 */
        private String repaymentDate;

        /** 是否还清 */
        private Boolean payOff;

        /** 订单是否被锁 */
        private Boolean lock;

        /** 分期号 */
        private String stagePlanNo;

        /** 是否过去 */
        private Boolean isExpired;

        /** 状态编码 */
        private Integer statusCode;

        /** 点击详情 */
        private StagePlanDetailResp planDetail;

        /** 利息 */
        private String interest;

        /** 手续费 */
        private Integer lateFee;

        /** 待还总金额  元*/
        private String amount;

        /** 剩余待还金额  元*/
        private String leftAmount;
    }
}
