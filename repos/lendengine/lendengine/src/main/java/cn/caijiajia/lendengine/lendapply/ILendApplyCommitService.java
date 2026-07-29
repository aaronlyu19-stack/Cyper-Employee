package cn.caijiajia.lendengine.lendapply;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.lendengine.consumer.LoanAuditMsg;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyResumeInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyTerminateInput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyCommitOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyResumeOutput;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.output.LendApplyTerminateOutput;
import com.alibaba.fastjson.JSONObject;

import java.util.Map;

/**
 * @author liMingLiang
 */
public interface ILendApplyCommitService {

    /**
     * 借款申请提交
     */
    LendApplyCommitOutput commit(LendApplyCommitInput input);

    /**
     * 接收风控审核结果后续处理
     *
     * @param loanAuditMsg 风控审核结果消息
     */
    void receiveLoanAuditResultProceed(LoanAuditMsg loanAuditMsg);

    /**
     * 接收资方放款结果后续处理
     */
    void receiveDockingNotifyResultProceed(String lendRecordBizSerial, JSONObject receivedMessage, Map<String, Object> extInfo);

    /**
     * 接收百信交易回调
     */
    void receiveBxCallback(String lendRecordBizSerial, String status, Map<String, Object> extInfo);

    /**
     * 借款申请继续处理
     */
    LendApplyResumeOutput resume(LendApplyResumeInput input);

    /**
     * 借款申请终止
     */
    LendApplyTerminateOutput terminate(LendApplyTerminateInput input);

    /**
     * 重资产bizflow 重新启动
     *
     * @param leFlowBizSerial
     * @return
     */
    BizflowResp<?> resumeRunHeavyBizFlow(String leFlowBizSerial);
}
