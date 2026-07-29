package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PreRetryV3Service extends BizFlowLendService {

    @Autowired
    LendRouteV3FunctionService functionService;

    @Override
    public String getBizNodeName() {
        return "重试前置";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        preRetryLogic(processContext, context);
        return createSuccessProcessResult();
    }


    private void preRetryLogic(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        context.getFundInfoV3().setAssetId(null);
        context.getFundInfoV3().setBank(null);
    }
}
