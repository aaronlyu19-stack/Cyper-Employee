package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import org.springframework.stereotype.Service;

/**
 * 策略后置节点：可下线
 *
 * @author 付晓飞
 * @date 2025/10/30 15:30
 */
@Service
public class PostFundStV3Service extends BizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "策略后置节点";
    }


    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        return createSuccessProcessResult();
    }


}
