package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class CouponFrontListResp2CouponListTransferTest {

    @Mock
    private Configs configs;

    @InjectMocks
    private CouponFrontListResp2CouponListTransfer couponFrontListResp2CouponListTransfer;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testTransfer() {
        when(configs.getCouponDisableMessage()).thenReturn(DEFAULT_MSG_MAP);
        when(configs.getCouponLendConfigBo()).thenReturn(new CouponLendConfigBo());
        // Prepare data
        List<CouponInfoVo> couponInfoVos = getCouponInfoVos();
        couponFrontListResp2CouponListTransfer.transfer(couponInfoVos, 3, 100000, 1000000);
    }


    private static List<CouponInfoVo> getCouponInfoVos() {
        List<CouponInfoVo> couponInfoVos = JSON.parseArray("[{\"actionName\":\"立即使用\",\"actualAnnualFeeRate\":\"0.32713494229028584\",\"applyToApp\":\"[\\\"hb\\\",\\\"hb_pay\\\",\\\"hb_cash\\\",\\\"weapp\\\",\\\"weapp_cash\\\",\\\"hb_ds\\\",\\\"hb_zhxloan\\\",\\\"baidumini\\\",\\\"hb_fzzx\\\",\\\"weapp_zhxloan\\\",\\\"alipay_h5\\\"]\",\"approachExpired\":\"0\",\"campaignCode\":\"VIPSHIP\",\"campaignName\":\"铂金会员专享抵息券\",\"cornerMarkUrl\":\"\",\"couponId\":\"94735ee78e314e3-630961337776599040\",\"createdAt\":1701111305000,\"desp\":\"借满1000元,满6期可用,最高减10元\",\"discountAmount\":\"1000\",\"effective\":false,\"effectiveFrom\":1701100800000,\"effectiveTimeslot\":\"2023.11.28-2023.12.29\",\"effectiveTo\":1703865599000,\"event\":\"\",\"filterNotShow\":false,\"jumpUrl\":\"huanbei://lc/borrow?bizType=CASH\",\"loanRequirement\":{},\"mainTitle\":\"{\\\"type\\\":2,\\\"content\\\":\\\"￥10\\\"}\",\"minLoan\":1000,\"name\":\"息费优惠券\",\"reqId\":\"2d1d230b-5458-4449-bc0a-c34064a4607d\",\"status\":\"ACTIVATED\",\"subTitle\":\"\",\"templateCode\":\"INTEREST_DISCOUNT_COUPON_10_7C27062B\",\"templateName\":\"铂金会员专享抵息券\",\"type\":\"INTEREST_DISCOUNT_COUPON\",\"useCondDetail\":\"借满1000元,满6期可用,最高减10元\",\"useConditionInfo\":[{\"applyToBizTypes\":[\"BALANCE_TRANSFER\",\"CASH\",\"HUGE_LOAN\",\"BUSINESS_LOAN\"],\"discountRatio\":\"20%\",\"firstLoan\":false,\"fullMinus\":false,\"maxLoan\":100000,\"maxStages\":24,\"minLoan\":1000,\"minStages\":6}],\"useConditions\":\"[{\\\"redeemAmtMaxLimit\\\":\\\"10\\\",\\\"minLoan\\\":1000,\\\"maxLoan\\\":100000,\\\"minStages\\\":6,\\\"fullMinus\\\":false,\\\"maxStages\\\":24,\\\"firstLoan\\\":false,\\\"discountRatioValue\\\":\\\"20\\\",\\\"applyToBizTypes\\\":[\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"BUSINESS_LOAN\\\"],\\\"paymentSet\\\":{\\\"effectiveComponentList\\\":[\\\"WARRANTY_FEE\\\",\\\"INTEREST\\\"],\\\"rebate\\\":true},\\\"discountRatio\\\":\\\"20%\\\"}]\",\"value\":10,\"valueStr\":\"10\"},{\"actionName\":\"立即使用\",\"applyToApp\":\"[\\\"hb\\\",\\\"hb_pay\\\",\\\"hb_cash\\\",\\\"weapp\\\",\\\"weapp_cash\\\",\\\"hb_ds\\\",\\\"hb_zhxloan\\\",\\\"baidumini\\\",\\\"hb_fzzx\\\",\\\"weapp_zhxloan\\\",\\\"alipay_h5\\\"]\",\"approachExpired\":\"0\",\"campaignCode\":\"VIPSHIP\",\"campaignName\":\"铂金会员专享抵息券\",\"cornerMarkUrl\":\"\",\"couponId\":\"94735ee78e314e3-630961338091134976\",\"createdAt\":1701111305000,\"desp\":\"借满7000元,满6期可用,最高减70元\",\"disableCode\":\"1002\",\"disableMsg\":\"本次放款金额不支持使用该优惠券\",\"discountAmount\":\"0\",\"effective\":false,\"effectiveFrom\":1701100800000,\"effectiveTimeslot\":\"2023.11.28-2023.12.29\",\"effectiveTo\":1703865599000,\"event\":\"\",\"filterNotShow\":false,\"jumpUrl\":\"huanbei://lc/borrow?bizType=CASH\",\"loanRequirement\":{},\"mainTitle\":\"{\\\"type\\\":2,\\\"content\\\":\\\"￥70\\\"}\",\"minLoan\":7000,\"name\":\"息费优惠券\",\"reqId\":\"294f6f98-ae3e-41bb-b962-560898f3b308\",\"status\":\"ACTIVATED\",\"subTitle\":\"\",\"templateCode\":\"INTEREST_DISCOUNT_COUPON_70_7BE4B106\",\"templateName\":\"铂金会员专享抵息券\",\"type\":\"INTEREST_DISCOUNT_COUPON\",\"useCondDetail\":\"借满7000元,满6期可用,最高减70元\",\"useConditionInfo\":[{\"applyToBizTypes\":[\"BALANCE_TRANSFER\",\"CASH\",\"HUGE_LOAN\",\"BUSINESS_LOAN\"],\"discountRatio\":\"20%\",\"firstLoan\":false,\"fullMinus\":false,\"maxLoan\":100000,\"maxStages\":24,\"minLoan\":7000,\"minStages\":6}],\"useConditions\":\"[{\\\"redeemAmtMaxLimit\\\":\\\"70\\\",\\\"minLoan\\\":7000,\\\"maxLoan\\\":100000,\\\"minStages\\\":6,\\\"fullMinus\\\":false,\\\"maxStages\\\":24,\\\"firstLoan\\\":false,\\\"discountRatioValue\\\":\\\"20\\\",\\\"applyToBizTypes\\\":[\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"BUSINESS_LOAN\\\"],\\\"paymentSet\\\":{\\\"effectiveComponentList\\\":[\\\"WARRANTY_FEE\\\",\\\"INTEREST\\\"],\\\"rebate\\\":true},\\\"discountRatio\\\":\\\"20%\\\"}]\",\"value\":70,\"valueStr\":\"70\"},{\"actionName\":\"立即使用\",\"applyToApp\":\"[\\\"hb\\\",\\\"hb_pay\\\",\\\"hb_cash\\\",\\\"weapp\\\",\\\"weapp_cash\\\",\\\"hb_ds\\\",\\\"hb_zhxloan\\\",\\\"baidumini\\\",\\\"hb_fzzx\\\",\\\"weapp_zhxloan\\\",\\\"alipay_h5\\\"]\",\"approachExpired\":\"0\",\"campaignCode\":\"VIPSHIP\",\"campaignName\":\"铂金会员专享抵息券\",\"cornerMarkUrl\":\"\",\"couponId\":\"94735ee78e314e3-630961338388967424\",\"createdAt\":1701111305000,\"desp\":\"借满5000元,满6期可用,最高减50元\",\"disableCode\":\"1002\",\"disableMsg\":\"本次放款金额不支持使用该优惠券\",\"discountAmount\":\"0\",\"effective\":false,\"effectiveFrom\":1701100800000,\"effectiveTimeslot\":\"2023.11.28-2023.12.29\",\"effectiveTo\":1703865599000,\"event\":\"\",\"filterNotShow\":false,\"jumpUrl\":\"huanbei://lc/borrow?bizType=CASH\",\"loanRequirement\":{},\"mainTitle\":\"{\\\"type\\\":2,\\\"content\\\":\\\"￥50\\\"}\",\"minLoan\":5000,\"name\":\"息费优惠券\",\"reqId\":\"46a098c4-f0c0-4cdd-a0a4-a914f6b089f9\",\"status\":\"ACTIVATED\",\"subTitle\":\"\",\"templateCode\":\"INTEREST_DISCOUNT_COUPON_50_0C1FC69E\",\"templateName\":\"铂金会员专享抵息券\",\"type\":\"INTEREST_DISCOUNT_COUPON\",\"useCondDetail\":\"借满5000元,满6期可用,最高减50元\",\"useConditionInfo\":[{\"applyToBizTypes\":[\"BALANCE_TRANSFER\",\"CASH\",\"HUGE_LOAN\",\"BUSINESS_LOAN\"],\"discountRatio\":\"20%\",\"firstLoan\":false,\"fullMinus\":false,\"maxLoan\":100000,\"maxStages\":24,\"minLoan\":5000,\"minStages\":6}],\"useConditions\":\"[{\\\"redeemAmtMaxLimit\\\":\\\"50\\\",\\\"minLoan\\\":5000,\\\"maxLoan\\\":100000,\\\"minStages\\\":6,\\\"fullMinus\\\":false,\\\"maxStages\\\":24,\\\"firstLoan\\\":false,\\\"discountRatioValue\\\":\\\"20\\\",\\\"applyToBizTypes\\\":[\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"BUSINESS_LOAN\\\"],\\\"paymentSet\\\":{\\\"effectiveComponentList\\\":[\\\"WARRANTY_FEE\\\",\\\"INTEREST\\\"],\\\"rebate\\\":true},\\\"discountRatio\\\":\\\"20%\\\"}]\",\"value\":50,\"valueStr\":\"50\"},{\"actionName\":\"立即使用\",\"applyToApp\":\"[\\\"hb\\\",\\\"hb_pay\\\",\\\"hb_cash\\\",\\\"weapp\\\",\\\"weapp_cash\\\",\\\"hb_ds\\\",\\\"hb_zhxloan\\\",\\\"baidumini\\\",\\\"hb_fzzx\\\",\\\"weapp_zhxloan\\\",\\\"alipay_h5\\\"]\",\"approachExpired\":\"0\",\"campaignCode\":\"VIPSHIP\",\"campaignName\":\"铂金会员专享抵息券\",\"cornerMarkUrl\":\"\",\"couponId\":\"94735ee78e314e3-630961338825125888\",\"createdAt\":1701111305000,\"desp\":\"借满3000元,满6期可用,最高减30元\",\"disableCode\":\"1002\",\"disableMsg\":\"本次放款金额不支持使用该优惠券\",\"discountAmount\":\"0\",\"effective\":false,\"effectiveFrom\":1701100800000,\"effectiveTimeslot\":\"2023.11.28-2023.12.29\",\"effectiveTo\":1703865599000,\"event\":\"\",\"filterNotShow\":false,\"jumpUrl\":\"huanbei://lc/borrow?bizType=CASH\",\"loanRequirement\":{},\"mainTitle\":\"{\\\"type\\\":2,\\\"content\\\":\\\"￥30\\\"}\",\"minLoan\":3000,\"name\":\"息费优惠券\",\"reqId\":\"e2c7704f-fdf1-434c-92ad-69c7aee21275\",\"status\":\"ACTIVATED\",\"subTitle\":\"\",\"templateCode\":\"INTEREST_DISCOUNT_COUPON_30_79082B63\",\"templateName\":\"铂金会员专享抵息券\",\"type\":\"INTEREST_DISCOUNT_COUPON\",\"useCondDetail\":\"借满3000元,满6期可用,最高减30元\",\"useConditionInfo\":[{\"applyToBizTypes\":[\"BALANCE_TRANSFER\",\"CASH\",\"HUGE_LOAN\",\"BUSINESS_LOAN\"],\"discountRatio\":\"20%\",\"firstLoan\":false,\"fullMinus\":false,\"maxLoan\":100000,\"maxStages\":24,\"minLoan\":3000,\"minStages\":6}],\"useConditions\":\"[{\\\"redeemAmtMaxLimit\\\":\\\"30\\\",\\\"minLoan\\\":3000,\\\"maxLoan\\\":100000,\\\"minStages\\\":6,\\\"fullMinus\\\":false,\\\"maxStages\\\":24,\\\"firstLoan\\\":false,\\\"discountRatioValue\\\":\\\"20\\\",\\\"applyToBizTypes\\\":[\\\"BALANCE_TRANSFER\\\",\\\"CASH\\\",\\\"HUGE_LOAN\\\",\\\"BUSINESS_LOAN\\\"],\\\"paymentSet\\\":{\\\"effectiveComponentList\\\":[\\\"WARRANTY_FEE\\\",\\\"INTEREST\\\"],\\\"rebate\\\":true},\\\"discountRatio\\\":\\\"20%\\\"}]\",\"value\":30,\"valueStr\":\"30\"}]",
                CouponInfoVo.class);
        return couponInfoVos;
    }
    /**
     * 默认提示信息
     */
    private final static Map<String, String> DEFAULT_MSG_MAP;

    static {
        Map<String, String> defaultMsgMap = new HashMap<>();
        // 满额券校验未通过提示
        defaultMsgMap.put("10021", "当前情况不可用原因<br/><span style='color:#FF595A;'>借款{maxAmountLimit}元可用，当前借款金额{lendAmount}元</span>");
        // 借款金额校验未通过-优惠券仅露出下限金额
        defaultMsgMap.put("10022", "当前情况不可用原因<br/><span style='color:#FF595A;'>借满{minTradeLimit}元可用，当前借款金额{lendAmount}元</span>");
        // 借款金额校验未通过-优惠券仅露出上限金额
        defaultMsgMap.put("10023", "当前情况不可用原因<br/><span style='color:#FF595A;'>借款金额不高于{maxTradeLimit}元可用，当前借款金额{lendAmount}元</span>");
        // 借款金额校验未通过-优惠券露出上限金额、下限金额
        defaultMsgMap.put("10031", "当前情况不可用原因<br/><span style='color:#FF595A;'>适用范围{minTradeLimit}-{maxTradeLimit}元，当前借款金额{lendAmount}元</span>");
        // 借款分期校验未通过-优惠券露出分期范围
        defaultMsgMap.put("10032", "当前情况不可用原因<br/><span style='color:#FF595A;'>借款{minTradeStageLimit}-{maxTradeStageLimit}期可用，当前借款{lendStage}期</span>");
        // 借款分期校验未通过-优惠券露出单分期
        defaultMsgMap.put("10051", "当前情况不可用原因<br/><span style='color:#FF595A;'>借款{minTradeStageLimit}期可用，当前借款{lendStage}期</span>");
        DEFAULT_MSG_MAP = Collections.unmodifiableMap(defaultMsgMap);
    }
}