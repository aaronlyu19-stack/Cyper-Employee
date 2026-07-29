package cn.caijiajia.fundcore.service.standard.repay.bank.spd;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.RepayExtParamConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 还款申请处理
 *
 * @author liuchenglong
 * @date 2021/12/29 下午5:00
 */
@Slf4j
@Service
public class FundStandardOutSpdRepayApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private CommonRepayService commonRepayService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult repayResult = null;
        try {
            repayResult = buildRepayApply(repayTransBo);
            repayTransBo.setRepayResult(repayResult);
            if (repayResult == null) {
                return createPausedProcessResult("报文网关异常");
            }
            // 根据结果设置fact
            if (!Objects.equals(repayResult.getStatus(), StatusEnum.SUCCESS)) {
                Map<String, Object> facts = processContext.getFacts();
                // 补数据时使用
                if (facts.containsKey("fundcore_spdbank_repay_retry")) {
                    processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                    generateApplyNo(repayTransBo);
                    facts.remove("fundcore_spdbank_repay_retry");
                    return createSuccessProcessResult();
                }
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, repayResult.getStatus());
            repayTransBo.setRepayResult(repayResult);
            Optional.ofNullable(repayResult).map(RepayResult::getRepayAmount).map(Long::intValue).ifPresent(repayTransBo::setAmount);
            Optional.ofNullable(repayResult.getRetMsg()).ifPresent(retMsg -> repayTransBo.getRepayResult().setRetMsg(retMsg));
            return createSuccessProcessResult();

        } catch (Exception e) {
            log.warn("还款申请，还款异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("Failed to check repayment result");

        }
    }

    private void generateApplyNo(RepayTransBo repayTransBo) {
        repayTransBo.setRepayApplyNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY));
        TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
        TransLog uploadLog = new TransLog();
        uploadLog.setTransSerial(transLog.getTransSerial());
        uploadLog.setSerialNo(repayTransBo.getRepayApplyNo());
        transLogService.updateByPrimaryKeySelective(uploadLog);

    }

    private RepayResult buildRepayApply(RepayTransBo repayTransBo) {

        commonRepayService.putStagePlansIfAbsent(repayTransBo);
        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }
        String reqStr = JSONObject.toJSONString(repayTransBo);
        Map<String, String> repayExtParam = repayTransBo.getRepayExtParam();

        // 正常还款
        TransCodeEnum transCodeEnum = TransCodeEnum.REPAY_APPLY;
        // 逾期还款
        if (TransCodeEnum.REPAY_TRIAL_V2.name().equals(repayExtParam.get(RepayExtParamConstant.SDP_TRIAL_FLAG))) {
            transCodeEnum = TransCodeEnum.REPAY;
        }
        // 提前结清
        if (TransCodeEnum.REPAY_TRIAL.name().equals(repayExtParam.get(RepayExtParamConstant.SDP_TRIAL_FLAG))) {
            transCodeEnum = TransCodeEnum.REPAY_ALL;
        }
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), transCodeEnum, reqStr, RepayResult.class);

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
