package cn.caijiajia.repayengine.service.handler;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.coupon.common.constants.CouponStatus;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.CouponClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.*;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.CouponWrapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lujie
 * @date 2018/11/29
 */
@Service
public class PayToolsHandler {

    @Autowired
    private CardClient cardClient;
    @Autowired
    private CouponClient couponClient;
    @Autowired
    private AccountClient accountClient;

    /**
     * 根据已知的支付工具重新构建支付工具列表，主要是为了补充不同支付方式的支付工具相关属性
     *
     * @param payToolList 原始请求的支付工具列表
     * @return 重构后的支付工具列表
     **/
    public List<PayToolItem> refreshPayTools(List<PayToolItem> payToolList) {
        List<PayToolItem> refreshedPayToolList = Lists.newArrayList();
        payToolList.forEach(payToolItem -> {
            switch (payToolItem.getPayType()) {
                case DEBIT_CARD:
                    refreshedPayToolList.add(refreshDebitCardPay(payToolItem));
                    break;
                case WECHAT_PAY:
                    refreshedPayToolList.add(refreshWeChatPay(payToolItem));
                    break;
                case ALIPAY_SDK:
                    refreshedPayToolList.add(refreshAliPaySDK(payToolItem));
                    break;
                case ALIPAY_API:
                    refreshedPayToolList.add(refreshAliPayAPI(payToolItem));
                    break;
                case OVER_PAY:
                    refreshedPayToolList.add(refreshOverAccountPay(payToolItem));
                    break;
                case COUPON_PAY:
                    refreshedPayToolList.add(refreshCouponPay(payToolItem));
                    break;
                case DEDUCT_PAY:
                    refreshedPayToolList.add(refreshDeductPay(payToolItem));
                    break;
                case AO_OFFLINE_PAY:
                    refreshedPayToolList.add(refreshAoOfflinePay(payToolItem));
                    break;
                case BGW_OFFLINE_PAY:
                    refreshedPayToolList.add(refreshBgwOfflinePay(payToolItem));
                    break;
                case FUND_OFFLINE_PAY:
                    refreshedPayToolList.add(refreshFundOfflinePay(payToolItem));
                    break;
                case ZHONGYUAN_PAY:
                case MEITUAN_PAY:
                case HAIER_PAY:
                case ZA_PAY:
                case XYXJ_PAY:
                case XWBANK_PAY:
                case FMFR_PAY:
                    refreshedPayToolList.add(refreshZhongYuanPay(payToolItem));
                    break;
                default:
                    throw REExceptionUtils.newServerException(ErrorCode.REPAY_METHOD_NOT_FOUND, payToolItem.toString());
            }

        });
        if (CollectionUtils.isEmpty(refreshedPayToolList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_METHOD_NOT_FOUND, payToolList);
        }
        refreshedPayToolList.sort(Comparator.comparingInt(a -> getPayToolPriority(a.getPayType())));
        return refreshedPayToolList;
    }

    private FundOfflinePayTool refreshFundOfflinePay(PayToolItem payToolItem) {
        FundOfflinePayTool fundOfflinePayTool = new FundOfflinePayTool();
        fundOfflinePayTool.setBizSerial(payToolItem.getPayInstrumentNo());
        fundOfflinePayTool.setPayableAmount(payToolItem.getPayableAmount());
        fundOfflinePayTool.setPayedAmount(0);
        fundOfflinePayTool.setPayAmount(0);
        fundOfflinePayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        fundOfflinePayTool.setPayType(payToolItem.getPayType());
        fundOfflinePayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        fundOfflinePayTool.setPayNo(payToolItem.getPayInstrumentNo());
        fundOfflinePayTool.setUid(payToolItem.getUid());
        return fundOfflinePayTool;
    }


    private ZhongYuanPayTool refreshZhongYuanPay(PayToolItem payToolItem) {
        ZhongYuanPayTool zhongYuanPayTool = new ZhongYuanPayTool();
        zhongYuanPayTool.setBizSerial(payToolItem.getPayInstrumentNo());
        zhongYuanPayTool.setPayableAmount(payToolItem.getPayableAmount());
        zhongYuanPayTool.setPayedAmount(0);
        zhongYuanPayTool.setPayAmount(0);
        zhongYuanPayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        zhongYuanPayTool.setPayType(payToolItem.getPayType());
        zhongYuanPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        zhongYuanPayTool.setPayNo(payToolItem.getPayInstrumentNo());
        zhongYuanPayTool.setUid(payToolItem.getUid());
        zhongYuanPayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return zhongYuanPayTool;
    }

    private WeChatPayTool refreshWeChatPay(PayToolItem payToolItem) {
        WeChatPayTool weChatPayTool = new WeChatPayTool();
        weChatPayTool.setBizSerial(payToolItem.getPayInstrumentNo());
        weChatPayTool.setPayableAmount(payToolItem.getPayableAmount());
        weChatPayTool.setPayedAmount(0);
        weChatPayTool.setPayAmount(0);
        weChatPayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        weChatPayTool.setPayType(payToolItem.getPayType());
        weChatPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        weChatPayTool.setPayNo(payToolItem.getPayInstrumentNo());
        weChatPayTool.setUid(payToolItem.getUid());
        weChatPayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        weChatPayTool.setWeChatParams(payToolItem.getWeChatParams());
        return weChatPayTool;
    }

    private AliPaySDKTool refreshAliPaySDK(PayToolItem payToolItem) {
        AliPaySDKTool aliPaySDKTool = new AliPaySDKTool();
        aliPaySDKTool.setBizSerial(payToolItem.getPayInstrumentNo());
        aliPaySDKTool.setPayableAmount(payToolItem.getPayableAmount());
        aliPaySDKTool.setPayedAmount(0);
        aliPaySDKTool.setPayAmount(0);
        aliPaySDKTool.setLimitedAmount(payToolItem.getLimitedAmount());
        aliPaySDKTool.setPayType(payToolItem.getPayType());
        aliPaySDKTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        aliPaySDKTool.setPayNo(payToolItem.getPayInstrumentNo());
        aliPaySDKTool.setUid(payToolItem.getUid());
        aliPaySDKTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return aliPaySDKTool;
    }

    private AliPayAPITool refreshAliPayAPI(PayToolItem payToolItem) {
        AliPayAPITool aliPayAPITool = new AliPayAPITool();
        aliPayAPITool.setBizSerial(payToolItem.getPayInstrumentNo());
        aliPayAPITool.setPayableAmount(payToolItem.getPayableAmount());
        aliPayAPITool.setPayedAmount(0);
        aliPayAPITool.setPayAmount(0);
        aliPayAPITool.setLimitedAmount(payToolItem.getLimitedAmount());
        aliPayAPITool.setPayType(payToolItem.getPayType());
        aliPayAPITool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        aliPayAPITool.setPayNo(payToolItem.getPayInstrumentNo());
        aliPayAPITool.setUid(payToolItem.getUid());
        aliPayAPITool.setExtInfoMap(payToolItem.getExtInfoMap());
        return aliPayAPITool;
    }

    private AoOfflinePayTool refreshAoOfflinePay(PayToolItem payToolItem) {
        AoOfflinePayTool aoOfflinePayTool = new AoOfflinePayTool();
        aoOfflinePayTool.setBizSerial(payToolItem.getPayInstrumentNo());
        aoOfflinePayTool.setPayableAmount(payToolItem.getPayableAmount());
        aoOfflinePayTool.setPayedAmount(0);
        aoOfflinePayTool.setPayAmount(0);
        aoOfflinePayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        aoOfflinePayTool.setPayType(payToolItem.getPayType());
        aoOfflinePayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        aoOfflinePayTool.setPayNo(payToolItem.getPayInstrumentNo());
        aoOfflinePayTool.setUid(payToolItem.getUid());
        aoOfflinePayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return aoOfflinePayTool;
    }


    private BGWOfflinePayTool refreshBgwOfflinePay(PayToolItem payToolItem) {
        BGWOfflinePayTool bgwOfflinePayTool = new BGWOfflinePayTool();
        bgwOfflinePayTool.setPayableAmount(payToolItem.getPayableAmount());
        bgwOfflinePayTool.setPayedAmount(0);
        bgwOfflinePayTool.setPayAmount(0);
        bgwOfflinePayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        bgwOfflinePayTool.setPayType(payToolItem.getPayType());
        bgwOfflinePayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        bgwOfflinePayTool.setBizSerial(payToolItem.getPayInstrumentNo());
        bgwOfflinePayTool.setUid(payToolItem.getUid());
        bgwOfflinePayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return bgwOfflinePayTool;
    }

    public DebitCardPayTool refreshDebitCardPay(PayToolItem payToolItem) {
        CardWrapper cardWrapper = cardClient.getCardByCardId(payToolItem.getUid(),payToolItem.getPayInstrumentNo());
        if (cardWrapper == null || cardWrapper.getCard() == null) {
            throw REExceptionUtils.newClientException(ErrorCode.DEBIT_CARD_NOT_FOUND);
        }
        if(CardType.DEBIT != cardWrapper.getCard().getCardType()){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR,"非储蓄卡");
        }
        DebitCardPayTool debitCardPayTool = new DebitCardPayTool();
        debitCardPayTool.setCardNo(cardWrapper.getCard().getCardNo());
        debitCardPayTool.setPayType(payToolItem.getPayType());
        debitCardPayTool.setPayableAmount(payToolItem.getPayableAmount());
        debitCardPayTool.setPayedAmount(0);
        debitCardPayTool.setPayAmount(0);
        debitCardPayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        debitCardPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        debitCardPayTool.setPayNo(debitCardPayTool.getCardNo());
        debitCardPayTool.setBankName(cardWrapper.getCard().getBankName());
        debitCardPayTool.setUid(payToolItem.getUid());
        debitCardPayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return debitCardPayTool;
    }

    private CouponPayTool refreshCouponPay(PayToolItem payToolItem) {
        CouponWrapper couponWrapper = couponClient.getCouponByCouponId(payToolItem.getPayInstrumentNo());
        if (!(ObjectUtils.anyNotNull(couponWrapper) && ObjectUtils.anyNotNull(couponWrapper.getValue()))) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        if (!CouponStatus.ACTIVATED.equals(couponWrapper.getStatus())) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        if (!CouponTypeEnum.REPAY_INTEREST.equals(couponWrapper.getType())) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        //优惠券需要看value条件，useConditions 条件无用
        CouponPayTool couponPayTool = new CouponPayTool();
        couponPayTool.setUid(payToolItem.getUid());
        couponPayTool.setCouponId(couponWrapper.getCouponId());
        couponPayTool.setPayType(payToolItem.getPayType());
        couponPayTool.setPayableAmount(payToolItem.getPayableAmount());
        couponPayTool.setPayedAmount(0);
        couponPayTool.setPayAmount(0);
        couponPayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        couponPayTool.setLimitedAmount(Lists.newArrayList(IntegerUtil.valueof(couponWrapper.getValue()) * 100, payToolItem.getPayableAmount()).stream().mapToInt((value) -> IntegerUtil.valueof(value)).min().getAsInt());
        couponPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        couponPayTool.setUid(payToolItem.getUid());
        couponPayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        return couponPayTool;
    }

    private DeductPayTool refreshDeductPay(PayToolItem payToolItem) {
        CouponWrapper couponWrapper = couponClient.getCouponByCouponId(payToolItem.getPayInstrumentNo());
        // 注意此处不能用 allNotNull进行判断
        if (!(ObjectUtils.anyNotNull(couponWrapper) && ObjectUtils.anyNotNull(couponWrapper.getUseConditions()) && ObjectUtils.anyNotNull(JSONArray.parseArray(couponWrapper.getUseConditions())))) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        if (!CouponStatus.ACTIVATED.equals(couponWrapper.getStatus())) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        if (!CouponTypeEnum.REPAY_INTEREST_DISCOUNT.equals(couponWrapper.getType())) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        JSONArray jsonArray = JSONArray.parseArray(couponWrapper.getUseConditions());
        //折扣券需要看useConditions条件，value 条件无用
        DeductPayTool deductPayTool = new DeductPayTool();
        deductPayTool.setUid(payToolItem.getUid());
        deductPayTool.setCouponId(couponWrapper.getCouponId());
        deductPayTool.setPayType(payToolItem.getPayType());
        deductPayTool.setPayableAmount(payToolItem.getPayableAmount());
        deductPayTool.setPayedAmount(0);
        deductPayTool.setPayAmount(0);
        deductPayTool.setUid(payToolItem.getUid());
        deductPayTool.setRedeemAmtMaxLimit(new BigDecimalBuilder(jsonArray.getJSONObject(0).getString("redeemAmtMaxLimit")).multiply(100).intValue());
        deductPayTool.setDiscountRatioValue(new BigDecimalBuilder(jsonArray.getJSONObject(0).getString("discountRatioValue")).divide(100).valueof());
        deductPayTool.setLimitedAmount(Lists.newArrayList(deductPayTool.getRedeemAmtMaxLimit(), payToolItem.getPayableAmount()).stream().mapToInt((value) -> IntegerUtil.valueof(value)).min().getAsInt());
        deductPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        deductPayTool.setExtInfoMap(payToolItem.getExtInfoMap());
        //折扣金额校验
        if (IntegerUtil.add(deductPayTool.getRedeemAmtMaxLimit(), -1 * payToolItem.getPayableAmount()) < 0) {
            throw REExceptionUtils.newClientException(ErrorCode.COUPON_CAN_NOT_BE_USED, payToolItem.getPayInstrumentNo());
        }
        return deductPayTool;
    }


    private OverPayTool refreshOverAccountPay(PayToolItem payToolItem) {
        OverPayTool overAcctPayTool = new OverPayTool();
        List<AccountWrapper> accountWrapperList =
                accountClient.getAccount(payToolItem.getUid(),
                        AccountTypeEnum.DEBIT, null);
        if (accountWrapperList == null || accountWrapperList.isEmpty()) {
            throw REExceptionUtils.newClientException(ErrorCode.OVER_ACCOUNT_CAN_NOT_BE_USED);
        }
        AccountWrapper accountWrapper = accountWrapperList.stream()
                .filter(account -> BusinessTypeEnum.ENJOY_PAY.name().equals(account.getBusinessType()) || BusinessTypeEnum.FUN_PAY.name().equals(account.getBusinessType()))
                .collect(Collectors.toList()).get(0);

        overAcctPayTool.setOverPayAccountNo(accountWrapper.getAccountNo());
        overAcctPayTool.setPayableAmount(payToolItem.getPayableAmount());
        overAcctPayTool.setPayedAmount(0);
        overAcctPayTool.setPayAmount(0);
        overAcctPayTool.setLimitedAmount(payToolItem.getLimitedAmount());
        overAcctPayTool.setPayType(payToolItem.getPayType());
        overAcctPayTool.setPayInstrumentNo(payToolItem.getPayInstrumentNo());
        overAcctPayTool.setUid(payToolItem.getUid());
        overAcctPayTool.setExtInfoMap(payToolItem.getExtInfoMap());

        return overAcctPayTool;
    }

    /**
     * 获取并移除指定类型的支付工具
     *
     * @param payToolList 支付工具列表
     * @param payToolType 特定支付类型，如果不存在则返回 null
     * @return 特定支付类型的工具列表
     */
    public List<PayToolItem> getPayToolsByPayType(List<PayToolItem> payToolList, PayType payToolType) {
        Iterator<PayToolItem> iterator = payToolList.iterator();
        List<PayToolItem> resultPayToolList = Lists.newArrayList();
        while (iterator.hasNext()) {
            PayToolItem payToolItem = iterator.next();
            if (payToolItem.getPayType() == payToolType) {
                resultPayToolList.add(payToolItem);
            }
        }
        return resultPayToolList;
    }

    /**
     * 获取制定支付方式支付工具的优先级，此处优惠券的优先级影响了后续扣款单的优先级
     * 优惠券一般需要放在最后，不然可能出现无法预料的后果
     *
     * 理论上支付方式的优先级和扣款单的优先级关联关系应该下沉到 BY 支付方式阶段
     */
    public int getPayToolPriority(PayType payType) {
        if (payType == PayType.OVER_PAY || payType == PayType.BALANCE_PAY) {
            return 10;
        } else if (payType == PayType.WECHAT_PAY) {
            return 20;
        } else if (payType == PayType.DEBIT_CARD) {
            return 30;
        } else if (payType == PayType.COUPON_PAY) {
            return 50;
        } else {
            return 100;
        }
    }
}
