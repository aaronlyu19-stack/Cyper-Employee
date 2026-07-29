package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.*;

@Slf4j
@Service
@SupportBank(BankEnum.XMGJBANK)
public class XmgjBankRepayPrepareService extends AbstractRepayPrepareService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        //检查是否存在资方未入账期次号，未入账hold住
        List<StagePlan> preStagePlans = stagePlanService.selectPlansLessThanStageNo(repayTransBo.getRepayReq().getOrderNo(), Collections.min(repayTransBo.getStageNoList()));
        if (CollectionUtils.isNotEmpty(preStagePlans)) {
            boolean haveOverOrder = preStagePlans.stream().anyMatch(plan -> {
                if (StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus())) {
                    return true;
                }
                return false;
            });
            if (haveOverOrder) {
                return createPausedProcessResult("存在资方未入账期次，暂停");
            }
        }

        List<Integer> stageNoList = repayTransBo.getRepayReq().getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);

        Date now = new Date();
        //过滤出需要通知资方的期数
        List<StagePlan> unMarginPlans = stagePlans.stream().filter(stagePlan -> needNotify(stagePlan,now,repayTransBo.getBank())).collect(Collectors.toList());

        if (org.apache.commons.collections.CollectionUtils.isEmpty(unMarginPlans)) {
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg("还款校验不通过")
                    .build();
            repayTransBo.setRepayResult(result);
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
            if(now.after(DateUtils.addDay(stagePlan.getRepayDate(),1))){
                return createPausedProcessResult("存在宽限期内的分期，不可以提前结清");
            }

            //提前结清需要等之前期数清分
            List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(stageNos));
            if (!org.apache.commons.collections.CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
                return createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }

            //本次还款为结清
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
            repayTransBo.setStageNoList(stageNos);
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
        Map<String,Object> buybackMap = getBuyBackParam(bank);
        if(!buybackMap.isEmpty()){
            //代偿回购切换日，buyBackCutDate为"2024-04-16"，还款计划的创建时间<"2024-04-16"的都为代偿，宽限期为3天；还款计划的创建时间>="2024-04-16"的为回购，D+70回购
            Date buyBackCutDate = DateUtils.stringToDate(buybackMap.get("buyBackCutDate").toString(), DateStyle.YYYY_MM_DD);//代偿or回购切换日
            if(stagePlan.getCreatedAt().before(buyBackCutDate)){
                integer = 3;
            }

        }
        return !now.after(DateUtils.addDay(stagePlan.getRepayDate(), integer + 1));

    }

    public Map<String,Object> getBuyBackParam(String bank) {
        Map<String, Object> bankMap = configs.getBankProperties().get(bank);
        if(bankMap != null && bankMap.containsKey("buyBackDay") && bankMap.containsKey("buyBackCutDate")){
            return bankMap;
        }
        return new HashMap<>();
    }
}

