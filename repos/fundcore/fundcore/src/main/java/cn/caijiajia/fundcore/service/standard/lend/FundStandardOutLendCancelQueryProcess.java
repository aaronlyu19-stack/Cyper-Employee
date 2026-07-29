package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.LendCancelResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/***
 * 放款撤销结果查询
 */
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_AFTER_PERSONALIZATION)
public class FundStandardOutLendCancelQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        String bankSupport = lendForm.getBank();
        LendCancelResult result;
        try {
            // 网关调用
            result = fundGatewayAdaptor.sendMsg(bankSupport, TransCodeEnum.LEND_CANCEL_QUERY,
                    JSONObject.toJSONString(lendTransBo), LendCancelResult.class);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                processContext.addFact(DecisionInputConstant.FACT_LEND_CANCEL_STATUS, StatusEnum.SUCCESS);
                return createSuccessProcessResult();
            }

        } catch (Exception e) {
            log.error("用户放款撤销申请查询异常，状态未明,uid={},orderNo={}", uid, orderNo, e);
        }

        processContext.addFact(DecisionInputConstant.FACT_LEND_CANCEL_STATUS, StatusEnum.PROCESS);
        return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
