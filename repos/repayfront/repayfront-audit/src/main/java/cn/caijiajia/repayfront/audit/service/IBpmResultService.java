package cn.caijiajia.repayfront.audit.service;

import cn.caijiajia.repayfront.audit.dto.bpm.input.BpmResultMsgInput;
import cn.caijiajia.repayfront.audit.dto.bpm.output.BpmResultMsgOutput;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
public interface IBpmResultService {

    BpmResultMsgOutput bpmAuditPolicyUpdateResult(BpmResultMsgInput input);

    BpmResultMsgOutput bpmRepayAuditSubmitResult(BpmResultMsgInput input);

}
