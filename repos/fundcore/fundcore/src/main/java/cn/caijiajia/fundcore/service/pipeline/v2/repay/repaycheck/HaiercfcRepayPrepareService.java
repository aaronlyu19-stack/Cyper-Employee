package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl.HaiercfcRepayTrialServiceImpl;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

/**
 * Created by huangshimin on 2021-07-28.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.HAIERCFC, supportBanks = {BankEnum.HAIERCASH})
public class HaiercfcRepayPrepareService extends AbstractRepayPrepareService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private HaiercfcRepayTrialServiceImpl haiercfcRepayTrialService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {


        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(order.getStageOrderNo(), repayTransBo.getStageNoList());

        if (BankEnum.HAIERCASH.name().equals(repayTransBo.getBank()) && !Objects.equals(1, Collections.min(repayTransBo.getStageNoList()))) {
            StagePlan previousPlan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(), Collections.min(repayTransBo.getStageNoList()) - 1);
            if (StagePlanStatusEnum.LENDING.name().equals(previousPlan.getFundStatus())) {
                return createPausedProcessResult("等待上一笔入账");
            }
        }

        String repayType = haiercfcRepayTrialService.opinionRepayType(order, stagePlans, repayTransBo.getRepayReq().getRepayTotal());

        repayTransBo.getDataJson().put("repayType", repayType);
        repayTransBo.getDataJson().put("repayStageList", repayTransBo.getStageNoList());

        if(repayTransBo.getDataJson().containsKey(DecisionInputConstant.FACT_REPAY_CHECK) && repayTransBo.getDataJson().get(DecisionInputConstant.FACT_REPAY_CHECK).equals(TransType.DEBT_REPAY.toString())) {
        	context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, TransType.DEBT_REPAY.toString());
        }else {
        	 context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, repayType);
        }
        JSONObject ext = repayTransBo.getRepayReq().getExt();
        if (MapUtils.isNotEmpty(ext) && Objects.equals(ext.get("channel"),repayTransBo.getBank())){
            context.addFact(DecisionInputConstant.FACT_REPAY_CHECK, "SUCCESS");
        }
        return createSuccessProcessResult();
    }
}
