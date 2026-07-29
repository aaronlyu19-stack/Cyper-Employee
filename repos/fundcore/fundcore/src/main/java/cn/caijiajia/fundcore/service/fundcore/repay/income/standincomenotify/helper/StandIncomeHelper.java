package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.FundConfigs;
import cn.caijiajia.fundcore.constant.ConfigsConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.util.BuyBackCutUtil;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static cn.caijiajia.fundcore.util.DateUtils.date2LocalDateTime;

/**
 * @desc ：标准入账通用 辅助类
 * @auth ：majc
 * @date ：2023/9/18
 **/
@Slf4j
@Component
public class StandIncomeHelper {

    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private Configs configs;
    @Autowired
    private FundConfigs fundConfigs;

    /**
     * 哈银现订单(切量日 buyBackCutDate 之前放款)代偿截止天数(D+7)。固定值——标准配置(切扣天数 cutDeductIntervalDays /
     * 信息流截止天数 incomePushDeadlineIntervalDays)上线按回购规范改成 50，现订单不能跟随，否则代偿后仍向资方扣款/推实时信息流，
     * 与代偿后文件双推、账实不符。REQ-34927。
     */
    private static final int HRBBCF_COMPENSATE_GRACE_PERIOD_DAYS = 7;

    /**
     * 1. 检查资方状态是否结清
     * a. left = 资方已结清不推送， right = 资方是否债转
     * 2. 资方未结清
     * b. left = 资方是否代偿 ,right = 默认 true 依赖 left 是否为 true
     *
     * @param stagePlan
     * @param incomeRule
     * @return
     */
    public Pair<Boolean, Boolean> checkFundPayOff2DebtRepay(StagePlan stagePlan, StandIncomeNotifyContext.IncomeRule incomeRule) {
        Integer incomePushDeadlineIntervalDays = incomeRule.getIncomePushDeadlineIntervalDays();
        String incomePushDeadlineTime = incomeRule.getIncomePushDeadlineTime();

        boolean fundPayOff = StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus());
        if (fundPayOff) {
            return Pair.of(true, Boolean.TRUE.equals(stagePlan.getIsMargin()));
        }

        // =============== 满足代偿和回购的，不推送 ==================
        return Pair.of(checkGracePeriod(stagePlan, incomePushDeadlineIntervalDays, incomePushDeadlineTime), true);
    }


    /**
     * 资方结清
     *
     * @return
     */
    public boolean checkGracePeriod(StagePlan stagePlan, Integer gracePeriod, String gracePeriodTime) {

        // =============== 满足代偿和回购的，不推送 ==================
        Date repayDate = stagePlan.getRepayDate();
        Date currDate = new Date();
        // 切扣天数 判断
        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate, gracePeriodTime)) {
            log.info("还款入账,代偿不推送信息流{}", JSON.toJSONString(stagePlan));
            return true;
        }
        return false;
    }

    /**
     * 使用资金配置中心新的：切扣时间配置
     *
     * @return
     */
    public boolean checkCutDeductDaysByFundConfig(StagePlan stagePlan, FundConfigFundRepayRule fundConfigFundRepayRule) {
        String bank = stagePlan.getFund();

        Date repayDate = stagePlan.getRepayDate();
        Date currDate = new Date();
        // 切扣天数
        Integer gracePeriod = fundConfigService.getGracePeriodV2(fundConfigFundRepayRule, bank, stagePlan.getAssetId());
        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate)) {
            log.info("切扣时间外，无需推送资方扣款 {}", JSON.toJSONString(stagePlan));
            return true;
        }
        //HH:mm
        String gracePeriodTime = fundConfigService.getGracePeriodTimeV2(fundConfigFundRepayRule, bank, stagePlan.getAssetId());
        if (StringUtils.isNotBlank(gracePeriodTime) && checkGraceTime(currDate, stagePlan.getRepayDate(), gracePeriod, gracePeriodTime) > 0) {
            log.info("切扣时间外，无需推送资方扣款 {}", JSON.toJSONString(stagePlan));
            return true;
        }
        return false;
    }
//
//    /**
//     * 使用资金配置中心新的：信息流推送截止时间配置
//     *
//     * @return
//     */
//    public boolean checkGracePeriodByFundConfig(StagePlan stagePlan, FundConfigFundRepayRule fundConfigFundRepayRule) {
//        String bank = stagePlan.getFund();
//
//        // =============== 满足信息流推送截止时间的，不推送 ==================
//        Date repayDate = stagePlan.getRepayDate();
//        Date currDate = new Date();
//        // 切扣天数
//        Integer gracePeriod = fundConfigService.getIncomePushDeadlineIntervalDays(fundConfigFundRepayRule, bank, stagePlan.getAssetId());
//        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate)) {
//            log.info("该时间段不推送信息流 {}", JSON.toJSONString(stagePlan));
//            return true;
//        }
//        //HH:mm
//        String gracePeriodTime = fundConfigService.getIncomePushDeadlineTime(fundConfigFundRepayRule, bank, stagePlan.getAssetId());
//        if (StringUtils.isNotBlank(gracePeriodTime) && checkGraceTime(currDate,stagePlan.getRepayDate(), gracePeriod, gracePeriodTime) > 0) {
//            log.info("该时间段不推送信息流 {}", JSON.toJSONString(stagePlan));
//            return true;
//        }
//        return false;
//    }

    /**
     * 当前时间在信托类-信息流推送截止日期之后，就不推送资方
     *
     * @return
     */
    public boolean checkTrustPushIncomeDeadline(String fund, String assetId, FundConfigFundRepayRule fundConfigFundRepayRule) {
        if (fundConfigFundRepayRule == null) {
            fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(fund, assetId);
        }
        Date trustPushIncomeDeadline = DateUtils.stringToDate(fundConfigFundRepayRule.getFundIncomePushRuleModule().getTrustPushIncomeDeadline(), DateStyle.YYYY_MM_DD);
        return DateUtils.compareDate(new Date(), trustPushIncomeDeadline) >= 0;
    }

    /**
     * 判断资方是否回购
     * 根据截止推送日 加上截止推送时间
     *
     * @return
     */
    public boolean checkBuyback(RepayPlanItemBo repayPlan, Integer gracePeriod, String gracePeriodTime) {
        // =============== 满足回购的分期，不推送 ==================
        Date currDate = new Date();
        Date repayDate = repayPlan.getAgreedRepayDate();
        // 切扣天数
        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate, gracePeriodTime)) {
            log.info("还款入账,回购不推送信息流{}", JSON.toJSONString(repayPlan));
            return true;
        }
        return false;
    }

    /**
     * @desc ：校验是否回购 ，根据理赔天数判断
     * @auth ：majc
     * @date ：2024/5/30
     **/
    public boolean ifBuyback(StageOrder stageOrder, RepayRule repayRule) {
        String bank = stageOrder.getFund();
        // 回购不推信息流
        // 回购天数
        Integer claimDay = fundConfigService.getClaimDay(repayRule, bank, stageOrder.getAssetId());
        return Optional.ofNullable(claimDay).orElse(0) > 10 && Optional.ofNullable(repayRule.getRepo()).orElse(false);
    }

    public boolean ifBuybackV2(StageOrder stageOrder, FundConfigFundRepayRule repayRule) {
        String bank = stageOrder.getFund();
        // 回购不推信息流
        // 回购天数
        Integer claimDay = fundConfigService.getClaimDayV2(repayRule, bank, stageOrder.getAssetId());
        return Optional.ofNullable(claimDay).orElse(0) > 10 && Optional.ofNullable(repayRule.getCompensatoryRepurchaseRuleModule()).map(CompensatoryRepurchaseRuleModule::getSupportRepurchase).orElse(false);
    }

    /**
     * 检测是否到期日还款，且是否是切扣时间以前
     *
     * @param stagePlan
     * @param incomeRule
     * @return
     */
//    public boolean checkIfDueDate(StagePlan stagePlan, String gracePeriodTime) {
//        return checkRepayDate(stagePlan, gracePeriodTime) == 0;
//    }
    public boolean checkIfDueDate(StagePlan stagePlan, StandIncomeNotifyContext.IncomeRule incomeRule) {
        return checkRepayDate(stagePlan, incomeRule) == 0;
    }


    /**
     * 判断该笔分期 属于那种场景
     * 返回 0 到期日还款
     * 返回 1 逾期还款
     * 返回 -1 提前还款
     *
     * @param stagePlan
     * @param incomeRule
     * @return
     */
//    private Integer checkRepayDate(StagePlan stagePlan, String gracePeriodTime) {
//        Date repayTime = new Date();
//
//        //HH:mm
//        int day = 0;
//        if (checkGraceTime(repayTime, repayTime, 0, gracePeriodTime) > 0) {
//            log.info("入账标准化，还款日还款{}={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
//            day = 1;
//        }
//        return DateUtils.compareDate(DateUtils.addDay(repayTime, day), stagePlan.getRepayDate());
//    }
    private Integer checkRepayDate(StagePlan stagePlan, StandIncomeNotifyContext.IncomeRule incomeRule) {
        Date repayTime = new Date();

        //HH:mm
        int day = 0;
        if (incomeRule.isIfDarkness()) {
            log.info("入账标准化，黑暗期入账{}={}", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
            day = 1;
        }
        return DateUtils.compareDate(DateUtils.addDay(repayTime, day), stagePlan.getRepayDate());
    }

    /**
     * 检查 是否超过框线起时间
     * repayDateTime = rightDate的时分秒设定为gracePeriodTime，并且加上gracePeriod天数
     * leftDate 大于 repayDateTime为1 小于为-1 相等为0
     *
     * @param leftDate
     * @param rightDate
     * @param gracePeriod     宽限期
     * @param gracePeriodTime 23:50 时分
     * @return
     */
    public static int checkGraceTime(Date leftDate, Date rightDate, int gracePeriod, String gracePeriodTime) {
        // 应还款日
        LocalDateTime repayDateTime = date2LocalDateTime(rightDate);
        // 加上切扣时间
        String[] h2m = gracePeriodTime == null ? null : gracePeriodTime.split(":");
        int hour = gracePeriodTime == null ? 0 : Integer.parseInt(h2m[0]);
        int minute = gracePeriodTime == null ? 0 : Integer.parseInt(h2m[1]);
        int second = 0;
        if (hour == 0 && minute == 0) {
            hour = 23;
            minute = 59;
            second = 59;
        }
        repayDateTime = repayDateTime.plusDays(gracePeriod)
                .withHour(hour)
                .withMinute(minute)
                .withSecond(second);

        // 1.还款时间+切扣天数，切扣当天过后，开始切换为数禾扣款
        // 2.还款时间+回购天数，回购当天过后，开始回购

        // 代偿或回购，无需通知资方
        //这里的时间从当前时间now -> 改为取RE通知资金用户的还款时间
        return LocalDateUtils.dateToLocalDateTime(leftDate).compareTo(repayDateTime);
    }

    /**
     * 检查是否提前还款
     *
     * @param stagePlan
     * @param incomeRule
     * @return
     */
//    public boolean checkAdvanceByNow(StagePlan stagePlan, String gracePeriodTime) {
//        return checkRepayDate(stagePlan, gracePeriodTime) < 0;
//    }
    public boolean checkAdvanceByNow(StagePlan stagePlan, StandIncomeNotifyContext.IncomeRule incomeRule) {
        return checkRepayDate(stagePlan, incomeRule) < 0;
    }

    /**
     * 检查是否是逾期还款，宽限期内
     *
     * @param stagePlan
     * @param incomeRule
     * @return
     */
//    public boolean checkOverDueInGrace(StagePlan stagePlan, Integer gracePeriod, String gracePeriodTime) {
//        return checkRepayDate(stagePlan, gracePeriodTime) > 0
//                && !checkGracePeriod(stagePlan, gracePeriod, gracePeriodTime);
//    }
    public boolean checkOverDueInGrace(StagePlan stagePlan, StandIncomeNotifyContext.IncomeRule incomeRule) {
        return checkRepayDate(stagePlan, incomeRule) > 0
                && !checkGracePeriod(stagePlan, incomeRule.getIncomePushDeadlineIntervalDays(), incomeRule.getIncomePushDeadlineTime());
    }


    /**
     * 使用资金配置中心新的：切扣时间配置
     *
     * @return
     */
    public boolean checkCutDeductDaysByFundConfig(StageOrder order, StagePlan stagePlan, FundConfigFundRepayRule fundConfigFundRepayRule) {
        String bank = stagePlan.getFund();

        Date repayDate = stagePlan.getRepayDate();
        Date currDate = new Date();
        Integer gracePeriodByBizDate = gracePeriodByBizDate(order);
        // 切扣天数
        Integer gracePeriod = Optional.ofNullable(gracePeriodByBizDate).orElse(fundConfigService.getGracePeriodV2(fundConfigFundRepayRule, bank, stagePlan.getAssetId()));

        if (Objects.nonNull(gracePeriod) && fundConfigService.isMargin(repayDate, gracePeriod, currDate)) {
            log.info("切扣天数外，无需推送资方扣款 {}", JSON.toJSONString(stagePlan));
            return true;
        }
        // HH:mm
        String gracePeriodTime = fundConfigService.getGracePeriodTimeV2(fundConfigFundRepayRule, bank, stagePlan.getAssetId());
        if (StringUtils.isNotBlank(gracePeriodTime) && checkGraceTime(currDate, stagePlan.getRepayDate(), gracePeriod, gracePeriodTime) > 0) {
            log.info("切扣时间外，无需推送资方扣款 {}", JSON.toJSONString(stagePlan));
            return true;
        }
        return false;
    }


    /**
     * 需要根据业务日期 来切换切扣天数
     *
     * @param stageOrder
     * @return
     */
    public Integer gracePeriodByBizDate(StageOrder stageOrder) {
        try {
            Date bizDate = stageOrder.getBizDate();
            String fund = stageOrder.getFund();
            Map<String, Map<String, Object>> bankProperties = configs.getBankProperties();
            if (bankProperties.containsKey(fund) && bankProperties.get(fund).containsKey(ConfigsConstant.CONFIG_GRACE_PERIOD)) {
                Map<String, Object> stringObjectMap = bankProperties.get(fund);
                String rule = stringObjectMap.get(ConfigsConstant.CONFIG_GRACE_PERIOD).toString();
                String[] split = rule.split(":");
                if (DateUtils.compareDate(bizDate, DateUtils.stringToDate(split[0], DateStyle.YYYYMMDD)) < 0) {
                    return Integer.parseInt(split[1]);
                }
            }
            // REQ-34927 哈银：切量日(buyBackCutDate)之前的现订单(代偿D+7)固定 7，不能跟随会被改成 50 的标准配置
            // (切扣天数 cutDeductIntervalDays / 信息流截止天数 incomePushDeadlineIntervalDays)，否则代偿后仍向资方扣款/推实时信息流，
            // 与代偿后文件双推、账实不符；切量日起的回购订单返回 null → 落标准配置(50)，扣款/信息流推到 D+50。
            // 老订单已在上面按 gracePeriodCut 返回 D+3。本分支同时作用于切扣校验与信息流截止两条线（共用 gracePeriodByBizDate）。
            if (BankEnum.HRBBCF.name().equals(fund) && !BuyBackCutUtil.isBuyBackOrder(configs, stageOrder)) {
                return HRBBCF_COMPENSATE_GRACE_PERIOD_DAYS;
            }
        } catch (Exception e) {
            log.warn("切扣天数切换异常,{}", JSONObject.toJSONString(stageOrder), e);
        }
        return null;
    }

    /**
     * 校验 还款多黑暗期中， 存储在时间的配置，校验当前是否属于黑暗期内
     *
     * @param bank
     * @param assetId
     * @return
     */
    public boolean ifDarknessByFundConfig(String bank, String assetId) {
        try {
            LendRule lendRule = getLendRule(getConfigKey(bank, assetId));
            List<LendRule.MultiFundDarkPeriod> darknesses = lendRule.getMultiRepayFundDarkPeriod();
            log.info("资方多黑暗期配置,{},{},{}", bank, assetId, JSONObject.toJSONString(darknesses));
            if (null != darknesses) {
                // 计算黑暗期中 是否存在空闲时间可当日推送
                boolean existFreeTime = darknesses.stream()
                        .filter(v -> v.getDarkPeriod())
                        .filter(v -> StringUtils.isBlank(v.getDarkStartDate()) && StringUtils.isBlank(v.getDarkEndDate()))
                        .filter(v -> StringUtils.isNotBlank(v.getDarkStartTime()) && StringUtils.isNotBlank(v.getDarkEndTime()))
                        .allMatch(x -> {
                            try {
                                // 匹配开始时间和结束时间是否存在空闲时间可以当天处理入账
                                return timeInRange(LocalTime.parse(x.getDarkStartTime(), DateUtils.LOCAL_TIME_FORMATTER),
                                        LocalTime.parse(x.getDarkEndTime(), DateUtils.LOCAL_TIME_FORMATTER));
                            } catch (Exception e) {
                                log.warn("特殊黑暗期异常,bank:{},assetId:{},bizType:{}", bank, assetId, e);
                                return false;
                            }
                        });
                return !existFreeTime;
            }
            return false;
        } catch (Exception e) {
            log.warn("StandIncomeHelper入账黑暗期判断异常,bank:{},assetId:{},bizType:{}", bank, assetId, e);
            return false;
        }
    }

    public static boolean timeInRange(LocalTime start, LocalTime end) {
        // 额外延长分钟， 用于防止在入账过程中的处理时间内 黑暗期到了
        int EXTEND_MINUTE = 2;
        LocalDate nowDate = LocalDate.now();
        LocalDateTime startDateTime = LocalDateTime.of(nowDate, start);
        // 结束时间，防止结束时间不够处理 延长EXTEND_MINUTE分钟
        LocalDateTime endDateTime = LocalDateTime.of(nowDate, end).plusMinutes(EXTEND_MINUTE);
        // 当前时间，防止当前时间不够处理 延长EXTEND_MINUTE分钟
        LocalDateTime nowDateTime = LocalDateTime.now().plusMinutes(EXTEND_MINUTE);
        // 如果开始时间小于结束时间 20:00  23:00
        if (start.isBefore(end)) {
            // 日期以当前日期为准，时间为 23:59 当天最大的时间
            LocalDateTime currMaxDateTime = LocalDateTime.of(nowDate,LocalTime.MIN).withHour(23).withMinute(59);
            // 判断当前时间是否在开始时间的之前  在为 true 存在空闲时间
            // 或者 当天最大的时间是否在结束时间的后面
            return nowDateTime.isBefore(startDateTime) || currMaxDateTime.isAfter(endDateTime);
        }
        // 如果开始时间大于结束时间 则认定为黑暗期跨天，20:00  03:00，跨天只判定开始时间即可，认定有时间推送入账流程
        return nowDateTime.isBefore(startDateTime);
    }

    private LendRule getLendRule(String key) {
        try {
            return this.fundConfigs.getLendRule().get(key);
        } catch (Exception e) {
            log.warn("查询资金配置中心异常,{}", key, e);
            return null;
        }
    }

    public static String getConfigKey(String bank, String assetId) {
        if (StringUtils.isBlank(bank)) {
            log.warn("获取配置缺失bank字段");
            return null;
        }
        return new StringBuilder(bank).append("-").append(Optional.ofNullable(assetId).orElse(bank)).toString();
    }


}
