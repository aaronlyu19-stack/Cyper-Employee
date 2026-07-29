package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.base.BaseLendengineMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Created by roderickWang on 5/19/17.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendSuccessMsg extends BaseLendengineMsg {
    private String uid;
    private Integer totalAmount;
    private Integer loanAmount;
    private Integer totalStages;
    private Integer stage;
    private Integer time;
    private String orderNo;
    private Date lendTime;
    //余额代偿借款卡 后四位
    private String creditCardTailNumber;
    //现金贷借款卡 后四位
    private String debitCardTailNumber;
    private String repayDate;
    private String repayAmount;
    private String cardBankName;
    private String leftLimit;
    private String trigger;
    private Integer saveAmount;
    private String bizType;
    private String bankName;
    private Integer availableLimit;

    private String bank;
    private String lendBankName;

    /** 合作商 */
    private String partner;

    //导流
    private String nextRepayDate;
    private String nextAmount;

    private String assetId;
    //余额代偿还款卡 后四位
    private String debitCardTailNum;
    private String orderType;
    /**
     * 借款银行卡名称
     */
    private String lendCardBankName;

    /**
     * 为了区分重建订单后，新老订单，该字段标识用户第一次提交借款后的订单号
     */
    private String firstOrderNo;

    /**
     * 轻重资产
     */
    private String assetType;


    //重建订单补发协议新增字段---其他场景用不到
    private String taskType;

    private String loanAmountByYuan;

    private String repayAmountByYuan;

    /**
     * 借款渠道
     */
    private String lendSource;

    // 只补协议使用
    private String repair;

    /**
     * 协议生成新方式
     */
    private boolean newGenerateFlag = false;

    private String applyPrincipalByYuan;
    private String reducePrincipalByYuan;
    private String couponType;
    private String cardAfterFour;


    /**
     * 闪付卡号后4位
     */
    private String flashPayTailNumber;

    /**
     * 闪付银行名称
     */
    private String flashPayBankName;

    /**
     * 闪付商户名称
     */
    private String flashPayMerchantName;

    /**
     * 闪付商品信息
     */
    private String flashPayGoodsName;

    /**
     * 闪付交易时间 tradeDate + tradeTime
     */
    private String flashPayTradeTime;

    /**
     * bizTypeTag
     */
    private String bizTypeTag;
}
