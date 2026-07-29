package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.fundconfig.common.constant.AccountingProcessConst;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * date 2020/1/6
 * time 下午3:27
 *
 * @author lilongsheng
 */
@Slf4j
public class GrayRoute {
    public final static String GRAY_ROUTE_ASSET_BANK = "assetBank";
    public final static String GRAY_ROUTE_REPAY_TYPE = "repayType";
    public final static String GRAY_ROUTE_REPAY_WAY = "repayWay";
    private final static String GRAY_ROUTE_PRE_FIX = "[GrayRoute]";

    /**
     * 公共路由方法
     *
     * @param configs
     * @param uid
     * @param repayWay
     * @param repayType
     * @param OrderInfos
     * @return
     */
    public static Boolean repayUseBizFlow(Configs configs, String uid, String repayWay, String repayType, List<GrayRouteOrderInfo> OrderInfos) {
        if (configs.getGrayRoutePrintFundingConf()) {
            Map<String, Object> paramsMap = new HashMap<>();
            if (configs == null) {
                paramsMap.put("configs", null);
            } else {
                paramsMap.put("grayRouteMap", configs.getGrayRouteMap());
                paramsMap.put("grayRouteUseBizFlow", configs.getGrayRouteUseBizFlow());
                paramsMap.put("accountingProcess", configs.getAccountingProcess());
                paramsMap.put("fundsPartnerConfig", configs.getFundsPartnerConfig());
            }
            paramsMap.put("uid", uid);
            paramsMap.put("repayWay", repayWay);
            paramsMap.put("repayType", repayType);
            paramsMap.put("OrderInfos", OrderInfos);
            log("灰度路由入参:" + JSON.toJSONString(paramsMap), uid);
        }
        if (configs == null) {
            log("configs为空", uid, true);
            return false;
        }

        // 全部走老的
        if (oneSide(configs, Constants.GRAY_ROUTE_OLD_ALL)) {
            return false;
        }
        // 全部走新的
        if (oneSide(configs, Constants.GRAY_ROUTE_NEW_ALL)) {
            return true;
        }

        // 灰度路由规则配置
        Map<String, Object> ruleMap = configs.getGrayRouteUseBizFlow();
        if (ruleMap == null || ruleMap.isEmpty()) {
            return false;
        }

        // 资方->uid
        Map<String, List<String>> assetList = (Map<String, List<String>>) ruleMap.get(GRAY_ROUTE_ASSET_BANK);//资方
        if (assetList == null || assetList.isEmpty()) {
            log("confPlus资方配置为空", uid, true);
            return false;
        }
        List<String> bankList = new ArrayList<>(assetList.keySet());//资方编号列表
        List<String> repayTypeList = (List<String>) ruleMap.get(GRAY_ROUTE_REPAY_TYPE);//分期
        List<String> repayWayList = (List<String>) ruleMap.get(GRAY_ROUTE_REPAY_WAY);//主动

//        /**
//         * 1. repayWay判断
//         */
//        boolean repayWayUseBizFlow = false;
//        if (StringUtils.isEmpty(repayWay) || CollectionUtils.isEmpty(repayWayList)) {
//            log("repayWay或repayWay列表为空", uid);
//            return false;
//        }
//        for (String repayWayTemp : repayWayList) {
//            if (repayWayTemp.equals(repayWay)) {
//                repayWayUseBizFlow = true;
//                break;
//            }
//        }

        /**
         * 2. repayType判断
         */
        boolean repayTypeUseBizFlow = false;
        if (StringUtils.isEmpty(repayType) || CollectionUtils.isEmpty(repayTypeList)) {
            log("repayType或repayType列表为空", uid);
            return false;
        }
        for (String repayTypeTemp : repayTypeList) {
            if (repayTypeTemp.equals(repayType)) {
                repayTypeUseBizFlow = true;
                break;
            }
        }

        /**
         * 3. 多订单，有1个满足就是true
         */
        boolean repayOrderBizFlow = false;
        for (GrayRouteOrderInfo orderInfo : OrderInfos) {
            repayOrderBizFlow = checkOrder(configs, orderInfo, bankList, uid, assetList);
            // 有1个订单满足就跳出
            if (repayOrderBizFlow) {
                break;
            }
        }

        if (configs.getGrayRoutePrintFundingConf()) {
            Map<String, Object> resultMap = new HashMap<>();
//            resultMap.put("repayWayUseBizFlow", repayWayUseBizFlow);
            resultMap.put("repayTypeUseBizFlow", repayTypeUseBizFlow);
            resultMap.put("repayOrderBizFlow", repayOrderBizFlow);
            log("灰度路由返回结果:" + JSON.toJSONString(resultMap), uid);
        }
        return repayTypeUseBizFlow && repayOrderBizFlow;
    }

    private static boolean checkOrder(Configs configs, GrayRouteOrderInfo orderInfo, List<String> bankList, String uid, Map<String, List<String>> assetList) {
        List<String> repaymentBankList = orderInfo.getRepaymentBankList();
        List<String> bankAssertIdList = orderInfo.getBankAssertIdList();
        Date firstInterestDate = orderInfo.getFirstInterestDate();

        boolean bankUseBizFlow = false;
        boolean uidPreFixUseBizFlow = false;
        // 资方空判断
        if (CollectionUtils.isEmpty(bankList) || CollectionUtils.isEmpty(repaymentBankList)) {
            log("bankList或repaymentBankList列表为空", uid);
            return false;
        }
        /**
         * 3.1 判断资方是否全部符合，全部符合才走新流程
         */
        if (bankList.containsAll(repaymentBankList)) {
            bankUseBizFlow = true;

            //对不同资方分别判断uid前缀是否符合，全部符合才行
            int count = 0;
            for (String repaymentBank : repaymentBankList) {
                // 每个资方配置的uid前缀
                List<String> uidPreFixList = assetList.get(repaymentBank);
                // 特殊逻辑，如果某个资方未配置uid前缀，认为这个资方对所有请求都为true
                if (CollectionUtils.isEmpty(uidPreFixList)) {
                    log(repaymentBank + "uid前缀列表为空", uid);
                    count++;//此处不能break
                }
                if (StringUtils.isEmpty(uid)) {
                    log("uid为空", uid);
                    return false;
                }
                for (String uidPreFix : uidPreFixList) {
                    if (uid.startsWith(uidPreFix)) {
                        count++;
                        break;
                    }
                }
            }
            if (count == repaymentBankList.size()) {
                uidPreFixUseBizFlow = true;
            }
        }

        // 轻资产不判断资金配置中心规则
        if (isSeamless(configs, bankAssertIdList)) {
            log("轻资产", uid);
            return bankUseBizFlow && uidPreFixUseBizFlow;
        }

        /**
         * 3.2 满足资金配置中心的规则
         */
        boolean accountingRule = false;
        Map<String, AccountingProcess> accountingProcessMap = configs.getAccountingProcess();
        if (accountingProcessMap == null || accountingProcessMap.isEmpty()) {
            log("资金配置中心规则accountingProcessMap为空", uid);
            return false;
        }

        int accountCount = 0;
        for (String bankAssertId : bankAssertIdList) {
            // 提前结清收费配置
            AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig = accountingProcessMap.get(bankAssertId) == null ?
                    null : accountingProcessMap.get(bankAssertId).getEarlySettleFeeConfig();
            if (earlySettleFeeConfig == null) {
                log("资金配置中心规则(提前结清收费配置)" + bankAssertId + "为空", uid);
                return false;
            }

            if (earlySettleFeeConfig.getFeeRuleEffectiveTimes() == null) {
                // 某个资方没有配费用规则时间段，用默认规则判断
                if (earlySettleFeeConfig.getDefaultFeeRule() != null && checkRule(earlySettleFeeConfig.getDefaultFeeRule())) {
                    accountCount++;
                }
            } else {
                List<AccountingProcess.FeeRuleEffectiveTime> feeRuleEffectiveTimeList = earlySettleFeeConfig.getFeeRuleEffectiveTimes();
                // 核心判断
                for (AccountingProcess.FeeRuleEffectiveTime effectiveTime : feeRuleEffectiveTimeList) {
                    // 起息日期在配置有效期内
                    if (DateUtil.compareDate(firstInterestDate, DateUtil.convert2Date(effectiveTime.getEffectiveStartTime(), "yyyy-MM-dd")) >= 0
                            && DateUtil.compareDate(DateUtil.convert2Date(effectiveTime.getEffectiveEndTime(), "yyyy-MM-dd"), firstInterestDate) >= 0) {
                        if (checkRule(effectiveTime.getFeeRule())) {
                            accountCount++;
                            break;
                        }
                    } else {
                        // 起息日期不在配置有效期内，用默认配置规则
                        if (checkRule(earlySettleFeeConfig.getDefaultFeeRule())) {
                            accountCount++;
                            break;
                        }
                    }
                }
            }
        }
        if (accountCount == bankAssertIdList.size()) {
            accountingRule = true;
        }
        return uidPreFixUseBizFlow && bankUseBizFlow && accountingRule;
    }

    /**
     * 是否是轻资产
     *
     * @param configs
     * @param bankAssertIdList
     * @return
     */
    private static boolean isSeamless(Configs configs, List<String> bankAssertIdList) {
        for (String key : bankAssertIdList) {
            if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(key)) {
                return Constants.LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(key).getAssetsAttribute());
            }
        }

        return false;
    }

    /**
     * 判断规则是否按日计息和IRR36
     * <p>
     * EARLY_SETTLE_BY_FULL全收也进灰度，佳琪要求2020-01-02
     *
     * @param rule
     * @return
     */
    private static boolean checkRule(String rule) {
        return AccountingProcessConst.EARLY_SETTLE_BY_DAY.equals(rule) || AccountingProcessConst.EARLY_SETTLE_BY_HIGHEST_IRR.equals(rule)
                || AccountingProcessConst.EARLY_SETTLE_BY_FULL.equals(rule);
    }

    private static boolean oneSide(Configs configs, String side) {
        return (configs.getGrayRouteMap().get(side) != null && configs.getGrayRouteMap().get(side) == 1);
    }

    /**
     * log简单包装
     *
     * @param context
     * @param uid
     * @param warn
     */
    private static void log(String context, String uid, boolean warn) {
        if (warn) {
            log.warn(GRAY_ROUTE_PRE_FIX + context + ", uid:" + uid);
        } else {
            log.info(GRAY_ROUTE_PRE_FIX + context + ", uid:" + uid);
        }
    }

    private static void log(String context, String uid) {
        log(context, uid, false);
    }
}
