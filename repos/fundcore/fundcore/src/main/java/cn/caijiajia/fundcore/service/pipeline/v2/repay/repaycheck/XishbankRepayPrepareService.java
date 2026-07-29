package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;


/**
 * Created by hubiao
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XISHBANK,supportBanks = {BankEnum.QINNOBANK})
public class XishbankRepayPrepareService extends AbstractRepayPrepareService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);

        //秦农逾期还款通知
        if (repayTransBo.getBank().equals(BankEnum.QINNOBANK.name()) && repayTransBo.isOverDue()){
            repayTransBo.setSettle(false);
            repayTransBo.setStagePlans(stagePlans);
            repayTransBo.setStageNoList(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()));

            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria()
                    .andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                    .andTransTypeEqualTo("REPAY")
                    .andSubTransTypeEqualTo("NOTIFY_FUND_MARGIN");
            transLogExample.setOrderByClause("id desc limit 1");
            List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
            if (CollectionUtils.isEmpty(transLogs)){
                return AbstractBizFlowProcess.createPausedProcessResult("秦农逾期还款通知无对应translog记录");
            }
            repayTransBo.setAmount(transLogs.get(0).getAmount());

            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }

        Date now = new Date();
        //过滤出需要通知资方的期数
        List<StagePlan> unMarginPlans = stagePlans.stream().filter(stagePlan -> needNotify(stagePlan,now,repayTransBo.getBank())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(unMarginPlans)) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        StagePlan stagePlan = unMarginPlans.get(0);
        //是否提前结清
        boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
        List<Integer> stageNos = unMarginPlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        repayTransBo.setStagePlans(unMarginPlans);
        if (settle) {
            repayTransBo.setSettle(true);
            //宽限期内的分期不能提前结清
            if (now.after(stagePlan.getRepayDate())) {
                return AbstractBizFlowProcess.createPausedProcessResult("存在宽限期内的分期，不可以提前结清");
            }

            //提前结清需要等之前期数清分
            List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(stageNos));
            if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
                return AbstractBizFlowProcess.createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }

            //提前结清试算
            Integer amount = repayTrialCustomFactory.execute(repayTransBo.getOrderNo(), repayTransBo.getBank());
            if (amount == null) {
                return AbstractBizFlowProcess.createPausedProcessResult("还款试算失败，重新试算");
            }
            //保存结清总本金
            repayTransBo.setPrincipal(unMarginPlans.stream().mapToInt(StagePlan::getPrincipal).sum());
            //本次还款为结清
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            repayTransBo.setStageNoList(stageNos);
            repayTransBo.setAmount(amount);
            return createSuccessProcessResult();
        }


        if (now.after(stagePlan.getRepayDate())) {
            repayTransBo.setSettle(false);
            repayTransBo.setStageNoList(Collections.singletonList(stagePlan.getStageNo()));
            repayTransBo.setAmount(stagePlan.getTotalAmount());
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }


        //提前还款不通知资方
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        return createSuccessProcessResult();

    }

    private boolean needNotify(StagePlan stagePlan, Date now, String bank) {
        if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
            return false;
        }
        //宽限期
        Integer integer = Optional.ofNullable(configs.getFundcoreRepayGracePeriod().get(bank)).orElse(0);
        return !now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1));

    }


}

