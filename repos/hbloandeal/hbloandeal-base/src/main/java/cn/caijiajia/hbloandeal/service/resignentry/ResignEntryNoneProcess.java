package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/7/1 1:53 PM
 */
@Service
@Slf4j
public class ResignEntryNoneProcess extends BaseBizFlowProcess<ResignHandleContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<ResignHandleContext> processContext, ResignHandleContext resignHandleContext) {
        log.info("h5-resignentry-bizFlow{}:resignEntryNoneProcess:{}", processContext.getBizKey(), JSON.toJSONString(processContext));
        // 策略路由到NONE do nothing
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
