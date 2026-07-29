package cn.caijiajia.hbloandeal.service.resignentry;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.common.resp.ResignHandleContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 重新签约入口处理 - 还呗签约入口process
 *
 * @author hh～～
 * @date 2022/7/1 1:43 PM
 */
@Service
@Slf4j
public class ResignEntryHbSignProcess extends BaseBizFlowProcess<ResignHandleContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<ResignHandleContext> processContext, ResignHandleContext resignHandleContext) {
        log.info("h5-resignentry-bizFlow{}:resignEntryHbSignProcess:{}", processContext.getBizKey(), JSON.toJSONString(processContext));
        processContext.getFacts().put(HbLoandealConstants.HAD_HB_SIGN_JUDGE, true);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
