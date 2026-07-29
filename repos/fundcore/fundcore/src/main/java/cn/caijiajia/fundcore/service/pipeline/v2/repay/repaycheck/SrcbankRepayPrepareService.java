package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.ValidationLogStatus;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.CardBindStatus;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Created by hubiao
 */
@Slf4j
@Service
@SupportBank(BankEnum.SRCBANK)
public class SrcbankRepayPrepareService extends AbstractRepayPrepareService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> stageNoList = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

        ValidationLog validationLog = validationLogService.queryValidationLog(repayTransBo.getUid(), repayReq.getCardNo());
        if (validationLog == null || !ValidationLogStatus.SUCCESS.toString().equals(validationLog.getStatus())) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg("本地校验:还款卡未绑定资方").build());
            return AbstractBizFlowProcess.createSuccessProcessResult();
        }
        repayTransBo.setStageNoList(stageNoList);
        repayTransBo.getDataJson().put("transSerial", order.getTransSerial());
        repayTransBo.getDataJson().put("reyType", "02");
        repayTransBo.getDataJson().put("validationLog", validationLog);
        repayTransBo.setAssetId(order.getAssetId());
        repayTransBo.setFundDeduction(true);
        repayTransBo.setAmount(repayReq.getRepayTotal());

        repayTransBo.setRepayApplyNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY));
        //是否提前结清
        boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
        int amount = stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum();
        if (settle) {
            //提前结清需要等之前期数清分
            List<StagePlan> stagePlanLessStageNo = stagePlanService.getStagePlanLessStageNo(repayTransBo.getOrderNo(), Collections.min(stageNoList));
            if (!CollectionUtils.isEmpty(stagePlanLessStageNo) && stagePlanLessStageNo.stream().anyMatch(plan -> !StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus()))) {
                return AbstractBizFlowProcess.createPausedProcessResult("存在结清之前没有清分的期数，先hold住");
            }

            //试算
            repayTransBo.getDataJson().put("reyType", "01");
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL_V2, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);

            if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
                return AbstractBizFlowProcess.createPausedProcessResult("还款试算失败，重新试算");
            }
            amount = repayTrialResp.getTrialAmount().intValue();
        }

        if (repayReq.getRepayTotal() < amount) {
            log.info("扣款金额无法覆盖资方本息");
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
            repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL).retMsg("本地校验:扣款金额无法覆盖资方本息").build());
        }
        return AbstractBizFlowProcess.createSuccessProcessResult();

    }


}
