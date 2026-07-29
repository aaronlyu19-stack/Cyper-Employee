package cn.caijiajia.customercenter.common.bizflow;

import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * bizflow启动类
 *
 * @author 付晓飞
 * @date 2025/4/1 14:06
 */
@Component
public class BizFlowRunner {

    @Resource
    private PlanBizSystemTriggerService planBizSystemTriggerService;

    /**
     * 运行无状态bizflow
     *
     * @param bizFlowReq    bizflow请求
     * @param <T>           参数泛型
     * @return      bizflow运行结果
     */
    public <T extends IExceptionContext> BizflowResp<T> runStatelessBizFlow(BizFlowReq<T> bizFlowReq) {
        // 1. 构建执行计划请求的facts
        Map<String, Object> facts = bizFlowReq.getFacts();
        if (facts == null) {
            facts = new HashMap<>();
            bizFlowReq.setFacts(facts);
        }
        // 2. 构建执行计划请求
        SystemPlanExecBo systemPlanExecBo = getSystemPlanExecBo(bizFlowReq);
        // 3. 执行bizflow
        BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, bizFlowReq::getRequestParam);
        // 4. 返回bizflow运行结果
        return bizSystemBo.getBizflowResp();
    }

    /**
     * 构建执行计划请求
     *
     * @param bizFlowReq    bizflow请求
     * @param <T>           参数泛型
     * @return      执行计划请求
     */
    private static <T> SystemPlanExecBo getSystemPlanExecBo(BizFlowReq<T> bizFlowReq) {
        return SystemPlanExecBo.builder().bizSerial(bizFlowReq.getBizSerial())
                .facts(bizFlowReq.getFacts())
                .bizVersion(bizFlowReq.getVersionNo())
                .bizKey(bizFlowReq.getBizKey()).build();
    }
}
