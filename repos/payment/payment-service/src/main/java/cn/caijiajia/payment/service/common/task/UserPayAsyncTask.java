package cn.caijiajia.payment.service.common.task;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * 代扣业务流
 *
 * @date 2021-09-07 19:08
 */
@Slf4j
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserPayAsyncTask implements Runnable {

    private String bizSerial;

    private String bizKey;

    private UserPayAsyncTaskContext userPayAsyncTaskContext;

    private BizFlowClient bizFlowClient;

    private BizSystemTriggerService bizSystemTriggerService;

    /**
     * 使用 bizflow 1.5 版本
     */
    private boolean bizFlowV15Flag;

    @Override
    public void run() {
        runUserPayAsyncTaskBizFlow(bizKey, bizSerial, userPayAsyncTaskContext);
    }

    private void runUserPayAsyncTaskBizFlow(String bizKey, String bizSerial, UserPayAsyncTaskContext userPayAsyncTaskContext) {
        BizFlowReq<UserPayAsyncTaskContext> bizFlowReq = new BizFlowReq<>();
        bizFlowReq.setBizSerial(bizSerial);
        bizFlowReq.setBizKey(bizKey);
        Map<String, Object> facts = Maps.newHashMap();
        bizFlowReq.setFacts(facts);
        bizFlowReq.setRequestParam(userPayAsyncTaskContext);

        // todo-gzz: bizflow1.5 done
        if (bizFlowV15Flag) {
            // bizflow 1.5
            SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                    .bizSerial(bizSerial)
                    .bizKey(bizKey)
                    .facts(facts)
                    .build();
            bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> userPayAsyncTaskContext);
        } else {
            bizFlowClient.runBizFlow(bizFlowReq);
        }
    }
}
