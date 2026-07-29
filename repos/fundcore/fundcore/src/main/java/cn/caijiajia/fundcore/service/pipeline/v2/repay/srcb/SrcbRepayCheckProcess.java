package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SrcbRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    protected TransLogMapper transLogMapper;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (!bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), 3)) {
                return createPausedProcessResult("等待一会在执行");
            }
            distributedLock.lock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), repayTransBo.getRepayReq().getStagePlans().get(0).getStage());
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }

            //已成功推送或推送中不再推送
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getRepayReq().getOrderNo())
//                    .andBeginStageEqualTo(repayTransBo.getRepayReq().getStagePlans().get(0).getStage())
                    .andResultIn(Lists.newArrayList(TransResultStatus.SUCCESS.name(), TransResultStatus.UNKNOWN.name()));
            List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
            List<Integer> beginStageList = transLogList.stream().map(transLog -> transLog.getBeginStage()).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(transLogList) && beginStageList.contains(repayTransBo.getRepayReq().getStagePlans().get(0).getStage())) {
                log.info("上海农商还款，{}已推送", stagePlan.getStagePlanNo());
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }

            //检查是否是提前结清，提前结清推一次
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            boolean earlyRepay = checkEarlyRepay(stageOrder, stagePlan);

            if (earlyRepay && !stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                log.info("上海农商还款，{}为提前结清", stagePlan.getStagePlanNo());
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            if (!earlyRepay
                    && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) > 0
                    && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(DateTime.now().toDate())) > 0) {
                log.info("上海农商还款，{}未到应还款日暂停", stagePlan.getStagePlanNo());
                return createPausedProcessResult("暂未到应还款日");
            }

            Integer stageNo = stagePlan.getStageNo();
            if (earlyRepay) {
                List<Integer> stageNoList = getStageNoList(stagePlan, stageOrder);
                if (!CollectionUtils.isEmpty(stageNoList)) {
                    stageNo = Collections.min(stageNoList);
                }
            }

            //检查之前期数是否已还
            if (checkPreStageNoIsPush(stageOrder, stageNo) || beginStageList.contains(stageNo)) {
                log.info("上海农商还款，{}上一期未还，等待中", stagePlan.getStagePlanNo());
                return createPausedProcessResult("上一期未还，等待中");
            }
            //线下当期提前还款暂不通知,后续到还款日job通知
            List<String> checkItems = Optional.ofNullable(repayConfigs.getPreRepayCheckConfig().get(repayTransBo.getBank())).orElseGet(ArrayList::new);
            if (checkItems == null || !checkItems.contains(RepayCheckEnum.REPAY_ADVANCE.toString())) {
                if (!checkEarlyRepay(stageOrder, stagePlan) && stagePlanService.isRepayAdvance(stagePlan, BankEnum.SRCBANK.name())) {
                    log.info("上海农商还款，{}当期未到还款日", stagePlan.getStagePlanNo());
                    StagePlanExample planExample = new StagePlanExample();
                    planExample.createCriteria().andIdEqualTo(stagePlan.getId())
                            .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                    StagePlan planInfo = new StagePlan();
                    planInfo.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());
                    stagePlanService.updateByExampleSelective(planInfo, planExample);
                    processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                    return createSuccessProcessResult();
                }
            }
            processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        } finally {
            distributedLock.unlock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
        }
    }

    private boolean checkPreStageNoIsPush(StageOrder stageOrder,Integer stageNo) {
        if (!checkPreStageNoIsPayOff(stageOrder.getStageOrderNo(), stageNo)) {
            return true;
        }
        return false;
    }

    public List<Integer> getStageNoList(StagePlan sp, StageOrder stageOrder) {
        return stagePlanService.getStageNoList(sp.getStageNo(),stageOrder);

    }

    public boolean checkPreStageNoIsPayOff(String orderNo, Integer stageNo) {
        if (stageNo == 1) {
            return true;
        }
        Integer preStageNo = stageNo - 1;
        StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, preStageNo);
        if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
            return false;
        }
        return true;
    }

    public boolean checkEarlyRepay(StageOrder stageOrder, StagePlan stagePlan) {
        return StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                && stagePlan.getHbRepaidTime() != null
                && stageOrder.getSettleUpAt() != null
                && DateUtils.compareDateByMonth(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt())
                && stagePlan.getRepayDate().compareTo(DateUtils.getStartTimeOfDay(stagePlan.getHbRepaidTime())) >= 0;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
