package cn.caijiajia.fundcore.service.pipeline.v2.repay.htbank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description: 华通还款检查
 * @Author: zhanghua
 * @CreateDate: 2019/11/21 10:02 上午
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/11/21 10:02 上午
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class HtbankRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private FundConfigService fundConfigService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (!bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), getName(), processContext.getFacts(), 3)) {
                return createPausedProcessResult("等待一会在执行");
            }
            distributedLock.lock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), repayTransBo.getRepayReq().getStagePlans().stream().max(Comparator.comparing(RepayReq.StagePlanBo::getStage)).get().getStage());
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            //检查是否是提前结清，提前结清推一次
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getRepayReq().getOrderNo());
            if (checkEarlyRepay(stageOrder, stagePlan) && !stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            //线下当期提前还款暂不通知,后续到还款日job通知
            List<String> checkItems = Optional.ofNullable(repayConfigs.getPreRepayCheckConfig().get(repayTransBo.getBank())).orElseGet(ArrayList::new);
            if (!checkItems.contains(RepayCheckEnum.REPAY_ADVANCE.toString())) {
                if (!checkEarlyRepay(stageOrder, stagePlan) && stagePlanService.isRepayAdvance(stagePlan, BankEnum.HTBANK.name())) {
                    StagePlanExample planExample = new StagePlanExample();
                    planExample.createCriteria().andIdEqualTo(stagePlan.getId())
                            .andFundEqualTo(stageOrder.getFund());
                    StagePlan planInfo = new StagePlan();
                    planInfo.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());
                    stagePlanService.updateByExampleSelective(planInfo, planExample);
                    processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                    return createSuccessProcessResult();
                }
            }


            List<Integer> integerList = getStageNoList(repayTransBo, stageOrder);
            if (org.springframework.util.CollectionUtils.isEmpty(integerList)) {
                integerList = repayTransBo.getStageNoList();
            }
            if (org.springframework.util.CollectionUtils.isEmpty(integerList)) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            if (!checkEarlyRepay(stageOrder, stagePlan) && checkCompensation(stagePlan, stageOrder)) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            repayTransBo.setStageNoList(integerList);
            processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("execute {} error:{}", getName(), e);
            return createPausedProcessResult(e.getMessage());
        } finally {
            distributedLock.unlock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
        }
    }

    private boolean checkCompensation(StagePlan stagePlan, StageOrder stageOrder) {
        try {
            Integer compensationDay = fundConfigService.getCompensationDay(stageOrder.getFund(), stageOrder.getAssetId());
            if(compensationDay == null){
                return false;
            }
            Date date = DateUtils.addDay(stagePlan.getRepayDate(), compensationDay);
            if (DateUtils.compareDate(stagePlan.getHbRepaidTime(), date) > 0) {
                return true;
            }
            return false;
        } catch (Exception e) {
            log.warn("还款还款检查异常");
            return false;
        }
    }

    //修改提前结清的判断逻辑，判断当前还款时间是否是同一天
    public boolean checkEarlyRepay(StageOrder stageOrder, StagePlan stagePlan) {
        return StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                && stagePlan.getHbRepaidTime() != null
                && stageOrder.getSettleUpAt() != null
                && DateUtils.compareDate(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt()) == 0
                && DateUtils.compareDate(stagePlan.getRepayDate(), stagePlan.getHbRepaidTime()) >= 0;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public List<Integer> getStageNoList(RepayTransBo repayTransBo, StageOrder stageOrder) {
        List<Integer> integerList = null;
        // 如果是提前结清
        if (Collections.max(repayTransBo.getStageNoList()).equals(stageOrder.getTotalStage()) && stageOrder.getSettleUpAt() != null) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            integerList = stagePlanList.stream().filter(stagePlan -> stagePlan.getHbRepaidTime() != null
                            && StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())
                            &&( DateUtils.compareDate(stagePlan.getHbRepaidTime(), stageOrder.getSettleUpAt()) == 0
                                || RepayCheckEnum.REPAY_ADVANCE.name().equals(stagePlan.getHbPreStatus()))
                            && stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())
                    )
                    .map(StagePlan::getStageNo).collect(Collectors.toList());
        }
        return integerList;
    }
}
