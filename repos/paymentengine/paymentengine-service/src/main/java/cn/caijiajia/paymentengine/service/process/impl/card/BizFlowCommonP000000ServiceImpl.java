package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: test
 * @author: wuqingwu
 * @create: 2021/11/01 15:16
 */
@Slf4j
@Process(BizFlowConstants.COMMON_PROCESS_NODE_P000000)
public class BizFlowCommonP000000ServiceImpl extends AbstractBizFlowServiceImpl {

    @Override
    public String getName() {
        return BizFlowConstants.COMMON_PROCESS_NODE_P000000;
    }

    @Override
    public ProcessResult process(Context Context) {
        return createSuccessProcessResult();
    }


}
