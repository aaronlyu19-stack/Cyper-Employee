package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 重资产路由HEngine排序策略空跑(空节点)
 *
 * @author 付晓飞
 * @date 2024/2/18 11:17 上午
 */
@Slf4j
@Service
@Deprecated
public class LendRouteHERouterDryRunService extends BizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "HEngine排序策略空跑";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 lendRouteContextV3) {
        return createSuccessProcessResult();
    }

}
