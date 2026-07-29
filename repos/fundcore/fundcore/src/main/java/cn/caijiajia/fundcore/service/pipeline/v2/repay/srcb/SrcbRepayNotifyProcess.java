package cn.caijiajia.fundcore.service.pipeline.v2.repay.srcb;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.SrcbRepayLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SrcbRepayNotifyProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private SrcbRepayLogService srcbRepayLogService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {
        try {
            String bizSerial=null;
            if(repayTransBo.getRepayReq()!=null&&repayTransBo.getRepayReq().getBizSerial()!=null){
                bizSerial = repayTransBo.getRepayReq().getBizSerial();
            }

            if(bizSerial!=null) {
                if (!bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), 10)) {
                    return createPausedProcessResult("Please wait a moment");
                }
            }
            if(repayTransBo.getRepayResult()!=null) {
                if(repayTransBo.getRepayResult().getStatus()!=null&&repayTransBo.getRepayResult().getStatus().equals(StatusEnum.FAIL)){
                    String repayApplyNo=sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
                    repayTransBo.setRepayApplyNo(repayApplyNo);
                }
            }
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_NOTIFY, JSONObject.toJSONString(repayTransBo), RepayResult.class);
            if (repayResult == null) {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("还款通知返回空");
            }
            repayTransBo.setRepayResult(repayResult);
            if (repayResult.getStatus().equals(StatusEnum.SUCCESS)) {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            } else if (repayResult.getStatus().equals(StatusEnum.FAIL)) {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
                srcbRepayLogService.updateStagePlanFundStatus(repayResult,repayTransBo);
                return createPausedProcessResult("还款通知失败",true);
            } else {
                context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
                return createPausedProcessResult("还款通知处理中",true);
            }
        } catch (Exception e) {
            log.warn(String.format("还款申请%s还款异常", repayTransBo.getRepayApplyNo()), e);
            context.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.PROCESS);
        }
        return createPausedProcessResult("还款通知异常");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
