package cn.caijiajia.paymentengine.service.process;

import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.paymentengine.domain.context.Context;
import com.google.common.collect.Maps;
import lombok.Builder;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/24 15:06
 */
@Builder
public class BizFlowNewTask implements Runnable {

    /**
     * 流程key
     */
    private String bizKey;
    /**
     * 流程流水号
     */
    private String bizSerial;
    /**
     * 参数对象
     */
    private Context context;
    /**
     * 启动bean
     */
    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public void run() {
        bizSystemTriggerService.dealSystemPlanV2(SystemPlanExecBo.builder().bizKey(bizKey).bizSerial(bizSerial).facts(Maps.newHashMap()).build(),() -> {
            return context;
        });
    }
}
