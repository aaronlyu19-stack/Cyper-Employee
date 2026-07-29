package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayCheckService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用资方还款校验Service
 *
 * @Author wangjingyuan
 * @Date 2019-06-06 11:12
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonRepayCheckService implements IRepayCheckService {

    /**
     * 多期还款
     */
    private static final String MULTI_STAGE = "MULTI_STAGE";

    /**
     * 多订单还款
     */
    private static final String MULTI_ORDER = "MULTI_ORDER";

    /**
     * 资方结清
     */
    private static final String FUND_PAYOFF = "FUND_PAYOFF";

    /**
     * 逾期与非逾期混合
     */
    private static final String OVERDUE_MIX = "OVERDUE_MIX";

    /**
     * 金额检查
     */
    private static final String AMOUNT_LIMIT = "AMOUNT_LIMIT";

    /**
     * 检查项列表
     */
    private static final String[] CHECK_ITEMS = {MULTI_STAGE, MULTI_ORDER, FUND_PAYOFF, OVERDUE_MIX, AMOUNT_LIMIT};

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StageService stageService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 还款前置检查
     *
     * @param bank
     * @param plans
     */
    @Override
    public void check(String bank, List<RepayReq.StagePlanBo> plans) {
        // 校验还款计划
        if (CollectionUtils.isEmpty(plans)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }

        // 订单检查
        String stageOrderNo = plans.get(0).getStageOrderNo();
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null) {
            // 订单不存在
            throw new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, ErrorResponse.NOT_FOUND_STAGE_ORDER_MSG);
        }

        // 放款日当天不可还款
        LocalDate lendData = LocalDateUtils.dateToLocalDate(stageOrder.getBizDate());
        if (LocalDate.now().isEqual(lendData)) {
            throw new CjjClientException(ErrorResponse.PAY_DATE_NOT_SUPPORT_REPAY_CODE,
                    ErrorResponse.PAY_DATE_NOT_SUPPORT_REPAY_MSG);
        }

        // 数据库记录的还款计划
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(plans);
        if (plans.size() != stagePlans.size()) {
            throw new CjjClientException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE,
                    ErrorResponse.STAGE_PLAN_NOT_FOUND_MASSAGE);
        }

        List<String> checkItems = repayConfigs.getPreRepayCheckConfig().get(bank);
        // 检查各项输入是否正确
        Optional<CjjException> exOpt = Arrays.stream(CHECK_ITEMS).parallel().filter(item -> needCheck(checkItems, item))
                .map(item -> checkItem(item, stagePlans, plans)).filter(ex -> ex != null).findAny();
        if (exOpt.isPresent()) {
            throw exOpt.get();
        }
    }

    /**
     * 执行检查项
     *
     * @param item
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkItem(String item, List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        CjjException ex = null;
        switch (item) {
            // 多期还款
            case MULTI_STAGE:
                ex = checkMultiStage(stagePlans, plans);
                break;
            // 多订单还款
            case MULTI_ORDER:
                ex = checkMultiOrder(stagePlans, plans);
                break;
            // 提前结清
            case FUND_PAYOFF:
                ex = checkFundPayoff(stagePlans, plans);
                break;
            // 逾期混合
            case OVERDUE_MIX:
                ex = checkOverDueMix(stagePlans, plans);
                break;
            // 还款金额
            case AMOUNT_LIMIT:
                ex = checkAmt(stagePlans, plans);
                break;
            default:
                log.warn("不存在的配置信息");
        }
        return ex;
    }

    /**
     * 多期还款
     *
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkMultiStage(List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        // 如果大于1期，则返回异常类型
        if (plans.size() > 1) {
            return new CjjClientException(ErrorResponse.REPAY_MULTIPLE_CODE,
                    ErrorResponse.REPAY_MULTIPLE_MSG);
        }
        return null;
    }

    /**
     * 多订单还款
     *
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkMultiOrder(List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        if (!CollectionUtils.isEmpty(plans) && plans.size() > 1) {
            Set<String> stageOrderSet = new HashSet<>();
            for (RepayReq.StagePlanBo stagePlanBo : plans) {
                stageOrderSet.add(stagePlanBo.getStageOrderNo());
            }
            // 如果订单多于1个则返回异常
            if (stageOrderSet.size() > 1) {
                return new CjjClientException(ErrorResponse.UNSUPPORT_MULIT_ORDER_REPAY_CODE,
                        ErrorResponse.UNSUPPORT_MULIT_ORDER_REPAY_MSG);
            }
        }
        return null;
    }

    /**
     * 资方提前结清
     *
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkFundPayoff(List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        // 资方已结清还款计划数量
        long fundPayOffCount = stagePlans.stream().map(StagePlan::getFundStatus)
                .filter(status -> StagePlanStatusEnum.PAY_OFF.toString().equals(status)).count();
        if (fundPayOffCount != 0 && fundPayOffCount != plans.size()) {
            //在资方结清的订单不能同未结清的一起
            return new CjjClientException(ErrorResponse.NOT_SUPPORT_MULTI_REPAY_STATUS_CODE,
                    ErrorResponse.NOT_SUPPORT_MULTI_REPAY_STATUS_MASSAGE);
        }
        return null;
    }

    /**
     * 逾期与非逾期混合还款校验
     *
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkOverDueMix(List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        long overdueCount = stagePlans.stream().map(StagePlan::getRepayDate)
                .map(repayDt -> LocalDateUtils.dateToLocalDate(repayDt))
                .filter(repayLocalDt -> LocalDate.now().isAfter(repayLocalDt))
                .count();
        if (overdueCount != 0 && overdueCount != plans.size()) {
            // 不支持逾期订单和正常订单打包还
            return new CjjClientException(ErrorResponse.COMPENSATED_STAGE_NOT_REPAY_CODE,
                    ErrorResponse.COMPENSATED_STAGE_NOT_REPAY_MASSAGE);
        }
        return null;
    }

    /**
     * 检查还款金额
     *
     * @param stagePlans
     * @param plans
     * @return
     */
    private CjjException checkAmt(List<StagePlan> stagePlans, List<RepayReq.StagePlanBo> plans) {
        int reqAmt = plans.stream().mapToInt(RepayReq.StagePlanBo::getTotalAmount).sum();
        int realAmt = stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum();
        if (reqAmt < realAmt) {
            return new CjjClientException(ErrorResponse.REPAY_ERR_CODE,
                    ErrorResponse.REPAY_ERR_MSG);
        }
        return null;
    }

    /**
     * 检查是否需要检查当前项
     *
     * @param checkItems
     * @param checkItem
     * @return
     */
    private boolean needCheck(List<String> checkItems, String checkItem) {
        return CollectionUtils.isEmpty(checkItems)
                || !checkItems.contains(checkItem);
    }


    @Override
    public boolean isSettleAdvance(RepayTransBo repayTransBo) {
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        int maxStage = repayTransBo.getStageNoList().stream().mapToInt(Integer::intValue).max().orElse(1);
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        int totalStage = stageOrder.getTotalStage();
        // 只有一期，且该期为最后一期，同时配置了：最后一期提前还款当做结清
        if (stageNoList.size() == 1 && Objects.equals(stageNoList.get(0), totalStage)) {
            List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, repayTransBo.getOrderNo());
            boolean isRepayAdvance = isRepayAdvance(stagePlans.get(0));
            if (!isRepayAdvance) {
                // 不是提前还款，就不是提前结清
                return false;
            }
            if (fundConfigService.checkLastStageRepayAdvance(repayTransBo) || getCheckItems(repayTransBo).contains(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.toString())) {
                return true;
            }
        }
        // 有多期，且最大期为最后一期
        return stageNoList.size() > 1 && Objects.equals(maxStage, totalStage);
    }

    public List<String> getCheckItems(RepayTransBo repayTransBo) {
        // 获取授信检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList = Optional.ofNullable(repayTransBo.getSparklingStrategyOutBo())
                .map(SparklingStrategyOutBo::getRepayCheckItems)
                .orElse(null);
        // 获取预还款的检查项
        return org.apache.commons.collections4.CollectionUtils.isEmpty(repayCheckItemList) ? new ArrayList<>() :
                repayCheckItemList.stream()
                        .filter(SparklingStrategyOutBo.RepayCheckItem::isEnableCheck)
                        .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                        .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                        .collect(Collectors.toList());
    }

    /**
     * 是否提前还款
     */
    public boolean isRepayAdvance(StagePlan stagePlan) {
        Date currentDate = DateUtils.getStartTimeOfDay(new Date());
        return DateTimeComparator.getInstance().compare(currentDate, stagePlan.getRepayDate()) < 0;
    }
}
