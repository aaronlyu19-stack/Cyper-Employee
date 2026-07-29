package cn.caijiajia.fundcore.service.fundcore.repay.message.hrbbcf;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.aliyun.openservices.shade.com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
@SupportBank(BankEnum.HRBBCF)
public class HrbbcfRepaySuccessMqService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private Configs configs;

    /**
     * if status of order is PAY_OFF, it will check and decide if it
     * should be create a flow task
     * @param repaySuccessInfo
     * @param order
     */
    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());
        List<StagePlan> filterStagePlan = stagePlans.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(filterStagePlan)) {
            filterStagePlan.sort(Comparator.comparingInt(StagePlan::getStageNo));
            handleSettleAdvance(repaySuccessInfo, filterStagePlan, null);
        }
    }

    public void handleSettleAdvance(RepaySuccessInfo repaySuccessInfo, List<StagePlan> stagePlans, StageOrder stageOrder) {
        StagePlan firstPlan = stagePlans.get(0);
        // if the day after the repayment date is after now, think it's settle advance（提前结清）, or treat as a single repay
        if (DateTimeComparator.getInstance().compare(firstPlan.getRepayDate(), DateTime.now().withTimeAtStartOfDay().toDate()) > 0) {
            Map<String, Integer> resultMap = Maps.newHashMap();
            resultMap.putIfAbsent(TransType.SYNC_REPAY.name(), 1);
            resultMap.putIfAbsent(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
            createAndRunRepayBizFlowTask(repaySuccessInfo, stageOrder, stagePlans, resultMap, TransType.SYNC_REPAY.name());
        } else {
            handleSingleRepay(repaySuccessInfo, firstPlan, stageOrder);
        }
    }

    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repayInfo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayInfo.getOrderNo(), repayInfo.getStageList());
        // the info of repayment is received stage by stage, in this case, we just take the first one
        StagePlan stagePlan = stagePlans.get(0);
        handleSingleRepay(repayInfo, stagePlan, null);
    }

    public void handleSingleRepay(RepaySuccessInfo repayInfo, StagePlan stagePlan, StageOrder stageOrder) {
        // the map is used to record the type of repayment
        Map<String, Integer> resultMap = Maps.newHashMap();
        if (StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())) {
            resultMap.putIfAbsent(TransType.SYNC_REPAY.name(), 1);
            Integer graceDay = configs.getFundcoreRepayGracePeriod().getOrDefault(repayInfo.getBank().name(), 0);
            Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(repayInfo.getBank().name());
            //  the payment is within the specified date range
            if (inLimitDate(stagePlan, buyBackDay)) {
                if (!lastStageIsRepayBeforeThisStageRepayDate(stagePlan)) {
                    graceDay = 0;
                }
                final boolean exceedGraceDate = new DateTime(stagePlan.getRepayDate()).plusDays(graceDay + 1).isBeforeNow();
                if (exceedGraceDate) {
                    resultMap.put(RepayCheckEnum.OVERDUE.name(), 1);
                }
                createAndRunRepayBizFlowTask(repayInfo, stageOrder, Lists.newArrayList(stagePlan), resultMap, TransType.SYNC_REPAY.name());
            }
        }
    }

    /**
     * 比如客户第一期逾期是存在3天宽限期的，如果到第二期账单日仍然没还，那么在第二期的时候就不存在3天宽限期了，在第二期的账单日第二期就会转逾期；
     * 如果在第二期账单日前客户结清第一期，那么第二期仍然有3天宽限期
     * @param stagePlan
     * @return
     */
    private boolean lastStageIsRepayBeforeThisStageRepayDate(StagePlan stagePlan) {
        StagePlan lastStagePlan = this.stagePlanService.getLastStagePlan(stagePlan);
        if (null == lastStagePlan) {
            return true;
        }
        if (null != lastStagePlan.getFundRepaidTime() && DateUtils.compareDate(lastStagePlan.getFundRepaidTime(), stagePlan.getRepayDate()) <= 0) {
            return true;
        }
        return false;
    }

    public boolean inLimitDate(StagePlan stagePlan, Integer buyBackDay) {
        StagePlan lastStagePlan = stagePlanService.getLastStagePlan(stagePlan);
        final Boolean lastPayOff = Optional.ofNullable(lastStagePlan).map(plan -> StagePlanStatusEnum.PAY_OFF.toString().equals(plan.getFundStatus())).orElse(true);
        final Boolean afterRepayDate = DateTimeComparator.getInstance().compare(stagePlan.getRepayDate(), new Date()) < 0;
        final Boolean beforeBuyBackDate = new DateTime(stagePlan.getRepayDate()).plusDays(buyBackDay + 1).isAfterNow();
        return lastPayOff && afterRepayDate && beforeBuyBackDate;
    }

    public void createAndRunRepayBizFlowTask(RepaySuccessInfo repayInfo, StageOrder stageOrder, List<StagePlan> stagePlans, Map<String, Integer> resultMap, String transType) {
        String bizSerial = UUID.randomUUID().toString();
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());
        }
        boolean lock = false;
        try {
            lock = distributedLock.tryLock("sync_repay:" + repayInfo.getOrderNo());
            if (lock) {
                if (!transLogService.existSyncRepayPlan(repayInfo.getOrderNo(), TransType.SYNC_REPAY.name())
                        && !transLogService.existSyncRepayPlan(repayInfo.getOrderNo(), TransType.BUY_BACK.name())) {
                    createTransLogAndBizFlowTask(repayInfo, stageOrder, stagePlans, bizSerial, null, null, resultMap,  transType);
                }
            }
        } catch (Exception ex) {
            log.warn("创建同步资方还款业务流异常", ex);
        } finally {
            if (lock) {
                distributedLock.unlock("sync_repay:" + repayInfo.getOrderNo());
            }
        }
    }

    public RepaySuccessInfo buildRepaySuccessInfo(StagePlan stagePlan) {
        RepaySuccessInfo repayInfo = new RepaySuccessInfo();
        repayInfo.setBank(BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
        repayInfo.setOrderNo(stagePlan.getStageOrderNo());
        repayInfo.setRepayTime(stagePlan.getHbRepaidTime());
        return repayInfo;
    }
}
