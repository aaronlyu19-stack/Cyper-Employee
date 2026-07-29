package cn.caijiajia.payment.service.common.task;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawContext;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 代付业务流
 *
 * @date 2021-09-07 19:08
 */
@Slf4j
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawTask implements Runnable {

    private String bizSerial;

    private String bizKey;

    private WithdrawContext withdrawContext;

    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public void run() {
        runWithdrawBizFlow(bizKey, bizSerial, withdrawContext);
    }

    private void runWithdrawBizFlow(String bizKey, String bizSerial, WithdrawContext withdrawContext) {
        BizFlowReq<WithdrawContext> bizFlowReq = new BizFlowReq<>();
        bizFlowReq.setBizSerial(bizSerial);
        bizFlowReq.setBizKey(bizKey);
        Map<String, Object> facts = Maps.newHashMap();
        bizFlowReq.setFacts(facts);
        bizFlowReq.setRequestParam(withdrawContext);

        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizSerial(bizSerial)
                .bizKey(bizKey)
                .facts(facts)
                .build();
        bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> withdrawContext);
    }
}
