package cn.caijiajia.lendengine.service.impl.route;

import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.bo.Account;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.DecisionRouteKey;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.service.route.ILendRouteService;
import cn.caijiajia.lendengine.service.route.bo.LendRouteInput;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import java.util.Optional;

/**
 * 借款路由实现类
 *
 * @author jiangweifeng
 * @date
 */
@Slf4j
@Service
public class LendRouteServiceImpl extends AbstractRoute implements ILendRouteService {

    @Autowired
    private LoanAuditFeignClient loanAuditRpc;

    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Autowired
    private LendengineFunctions lendengineFunctions;

    @Autowired
    private DecisionClientService decisionClientService;

    @Autowired
    private ICardQueryHBCardService cardQueryHBCardService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Override
    public String doRoute(LendRouteInput input) {
        return doLendRoute(getRouteFacts(input));
    }

    /**
     * 获取路由facts
     *
     * @param input
     * @return
     */
    public Map<String, Object> getRouteFacts(LendRouteInput input) {
        String uid = input.getUserInfo().getUid();

        Map<String, Object> facts = getSelectBankInput(input);

        // 借款渠道
        facts.put("lendSource", LendSourceService.transferToAlias(input.getLendSource()));

        // 剔除当前的资方
        facts.put("exludedLendBanks", input.getCurrentAssetBanks());  // TODO:key拼写错了?

        facts.put("lastPollAssetId", input.getLastPollAssetProductId());

        facts.put("firstLend", lendengineFunctions.isFirstLend(uid));

        facts.put("lendRootRouteKey", "LEND_ROUTER");

        facts.put("bankUnavailable", "false");

        // 获取规则facts
        try {
            Map<String, Object> ruleMap = riskBizCoreService.getRuleParam(uid);
            if (null != ruleMap) {
                facts.putAll(ruleMap);
            }
        } catch (Exception e) {
            log.warn("get rule params from loanAudit warn, uid: {}", uid, e);
        }

        if (StringUtils.isBlank(input.getCurrentAssetBanks())) {
            facts.put("lendAccountType", input.getLendAccountType());

            // 获取轻资产facts
            if (UserAccTypeCode.LIGHT_ASSET.toString().equals(input.getLendAccountType())) {
                facts.putAll(getLightAssetInputItemFacts(uid));
            }
        }


        Map cashFeeAnnualRateMap = super.getCashFeeAnnualRateInfo(uid);
        if (cashFeeAnnualRateMap != null && cashFeeAnnualRateMap.isEmpty() == false) {
            facts.putAll(cashFeeAnnualRateMap);
        }

        facts.putAll(getAssetBankTodayValidLendAmount(uid));

        addExtFieldParams(facts, input.getExtField());

        facts.put(LendengineConstants.DECISIONFLOW_BIZSERIAL, input.getBizSerial());

        addSelfProduceMap(facts);
        facts.put("userAccTypeCode", UserAccTypeCode.HEAVY_ASSET.toString());

        if (!Strings.isNullOrEmpty(input.getProduct())) {
            facts.put("product", input.getProduct());
        }
        if (!Strings.isNullOrEmpty(input.getRequestSource())) {
            facts.put("requestSource", input.getRequestSource());
        }
        // 如果还享花交易，增加一个输入项，判断
        if (BizTypeCode.isFLASH_PAY(input.getBusinessType()) || BizTypeCode.isEnjoyPay(input.getBusinessType())
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(input.getBusinessType())) {
            CardQueryOutput hbCards = cardQueryHBCardService.getHBCards(uid);
            // 没有卡信息
            if ((null == hbCards) || CollectionUtils.isEmpty(hbCards.getDebitCards())) {
                facts.put("isHaveHBDebitCard", "false");
            } else {
                facts.put("isHaveHBDebitCard", "true");
            }

            facts.put("businessType", BusinessTypeEnum.ENJOY_PAY.name());
            facts.put("productCd", input.getProduct());
        }

        if (BizTypeCode.isEcomPay(input.getBusinessType())) {
            facts.put("businessType", BusinessTypeEnum.FUN_PAY.name());
            facts.put("productCd", input.getProduct());
        }
        facts.put("isSameDay", DateUtil.isSameDayNow(input.getApplyTime()).toString());
        log.debug("lend route input keys:{}", JSON.toJSONString(facts));
        return facts;
    }

    private void addSelfProduceMap(Map<String, Object> facts) {
        Map selfProduceMap = getSelfProducedInputInfo();
        if (MapUtils.isNotEmpty(selfProduceMap)) {
            facts.putAll(selfProduceMap);
        }
    }

    /**
     * 前端路由参数过滤后透传到后端,过滤后的key在routeFacts，以routeFacts为主,以防止前端乱透传参数
     *
     * @param routeFacts
     * @param extField
     */
    private void addExtFieldParams(Map<String, Object> routeFacts, Map<String, Object> extField) {
        getFunctions().extFieldParamsToRoute(routeFacts, extField);
    }

    /**
     * 执行借款路由
     *
     * @param routeFacts
     * @return
     */
    private String doLendRoute(Map<String, Object> routeFacts) {
        // 执行路由
        String routeResult = null;
        DecisionRouteResp decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                .routeKey(DecisionRouteKey.LEND_ROUTER_KEY)
                .facts(routeFacts)
                .notMatchList(new ArrayList<>())
                .build());
        if (decisionRouteResp != null) {
            routeResult = decisionRouteResp.getRouteResult();
        }

        if ("END".equals(routeResult) || StringUtils.isBlank(routeResult)) {
            return null;
        }
        return routeResult;
    }

    /**
     * @param input
     * @return
     */
    private Map<String, Object> getSelectBankInput(LendRouteInput input) {
        Date bizDate = new DateTime(lendengineFunctions.getSysDate()).withTimeAtStartOfDay().toDate();
        Map<String, Object> map = Maps.newHashMap();

        //TODO 查借款信用卡所属银行 ??????
        if (null != input.getLendCard()) {
            map.put("cardBank", input.getLendCard().getBankName());
            map.put("cardBin", input.getLendCard().getCardBin());
            map.put("lendCardType", input.getLendCard().getCardType());
        }

        CardBo repayCard = null;
        if (StringUtils.isNotBlank(input.getRepayCardId())) {
            //根据repayCardId查询还款卡
            repayCard = safetyRpc.getCardByCardId(input.getRepayCardId());
            if (repayCard != null) {
                map.put("repayCardNo", repayCard.getCardNo());
            }
        }

        String uid = input.getUserInfo().getUid();

        boolean dcpFlag = BizTypeCode.isFLASH_PAY(input.getBusinessType()) || BizTypeCode.isEcomPay(input.getBusinessType()) || BizTypeCode.isFLASH_PAY_EMPLOYEE(input.getBusinessType());
        // 获取费率
        getAnnualFeeRate(input, map, uid, dcpFlag);

        getRateFeeRate(input, map, uid, dcpFlag);

        map.put("principle", input.getLendAmount());
        map.put("uid", uid);
        map.put("lawId", input.getUserInfo().getLawId());
        map.put("identificationNo", input.getUserInfo().getIdentificationNo());
        map.put("mobile", input.getUserInfo().getMobile());
        map.put("hourOfDay", new DateTime().getHourOfDay());
        map.put("businessType", input.getBusinessType());
        map.put("product", input.getProduct());
        map.put("identCity", lendengineFunctions.getIdentCityByAddress(input.getUserInfo().getIdentAddress()));
        map.put("city", input.getUserInfo().getCity());
        map.put("accountLimit", input.getAccount().getLimit() / 100);
        map.put("stage", input.getStage());
        map.put("province", input.getUserInfo().getProvince());
        map.put("lendDate", new SimpleDateFormat("yyyyMMdd").format(bizDate));
        map.put("daysBetweenCreditAndLend", Days.daysBetween(
                new DateTime(input.getAccount().getCreatedAt()),
                new DateTime(lendengineFunctions.getSysDate())).getDays());
        map.put("btAccountCreatedAtTime", input.getAccount().getCreatedAt().getTime());
        try {
            map.put("age", LEUtils.getAgeByBirthday(input.getUserInfo().getIdentificationNo()));
        } catch (Exception ignored) {
        }

        // 获取借款输入项
        //Map<String, Object> lendInputParams = lendRpcService.getLendInputParams(uid);
        Map<String, Object> lendInputParams = super.getLendInputParamsV3(uid);
        if (null != lendInputParams) {
            map.putAll(lendInputParams);
        }

        for (BankEnum bankEnum : BankEnum.values()) {
            if (!map.containsKey(bankEnum.toString() + "CreditStatus")) {
                map.put(bankEnum + "CreditStatus", "SUCCESS");
            }
            if (!map.containsKey(bankEnum + "DefaultLimit")) {
                map.put(bankEnum + "DefaultLimit", 3000000);
            }
        }
        // BT账户创建日期
        map.put("btAccountCreatedAt", LendengineCommonUtils.getDateStr(
                input.getAccount().getCreatedAt(), "yyyyMMdd"));
        // 优惠券类型
        map.put("couponType", LEUtils.nvl(input.getCouponType(), LEConstants.INPUT_EMPTY));

        // 获取用户渠道facts(TODO:轻资产可能已经获取过一次)
        map.putAll(getUserChannelFacts(input.getUserInfo().getUid(), input.getCjjId()));

        return map;
    }

    public void getRateFeeRate(LendRouteInput input, Map<String, Object> map, String uid, boolean dcpFlag) {
        try {
            if (dcpFlag) {
                LeLoanTrialResp leLoanTrialResp = lendengineFunctions.rateCouponLoanTrialV2(input);
                BigDecimal calculationIRR = Optional.ofNullable(leLoanTrialResp)
                        .map(stream -> NumberArithmeticUtils.safeMultiply(stream.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED))
                        .orElse(BigDecimal.ZERO);
                map.put("rateOrderFeeRate", calculationIRR);
            } else {
                LoanTrialResp loanTrialResp = lendengineFunctions.rateCouponLoanTrial(input);
                if (loanTrialResp != null) {
                    map.put("rateOrderFeeRate", loanTrialResp.getCalculationIRR());
                } else {
                    map.put("rateOrderFeeRate", 0);
                }
            }
        } catch (Exception e) {
            log.warn("获取折扣费率失败", e);
        }
    }

    public void getAnnualFeeRate(LendRouteInput input, Map<String, Object> map, String uid, boolean dcpFlag) {
        try {
            String accountType = Optional.ofNullable(input.getAccount()).map(Account::getBusinessType).orElse(input.getBusinessType());
            if (dcpFlag) {
                String stringAnnualFeeRate = loanCorePricingProxyService.safetyFetchRiskPricing(uid,
                        input.getProduct(), input.getStage(), input.getLendSource());
                map.put("annualFeeRate", new BigDecimal(stringAnnualFeeRate));
            } else {
                BigDecimal annualFeeRate = lendengineFunctions.getAnnualFeeRate(uid, accountType, input.getStage());
                map.put("annualFeeRate", annualFeeRate);
            }
        } catch (Exception ex) {
            log.warn("获取费率失败, input is {}", JSON.toJSONString(input), ex);
        }
    }

}
