package cn.caijiajia.lendengine.lendapply.bizflow.temp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Random;


/**
 * 类的功能
 *
 * @author 刘豪
 * @date 2023/3/28 18:19
 */
@Service
@Slf4j
public class LeStopProcess extends BaseBizFlowProcess<Object> {


    @Override
    protected ProcessResult doProcess(ProcessContext<Object> processContext, Object o) {

        Random r = new Random();
        // 生成[0,10]区间的整数
        int i1 = r.nextInt(10);
        log.info("生成随机数{}", i1);
        if (i1 % 2 == 0) {
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
        FlowTraceContextThreadLocal.addUid("123");
        FlowTraceContextThreadLocal.addNo("321");
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
