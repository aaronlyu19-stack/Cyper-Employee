package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import cn.caijiajia.lendengine.lendapply.service.applycenter.ApplyCenterProxyClient;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class FundAdInputV3Service extends BizFlowLendService {

    @Autowired
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Autowired
    private LESwitchConfig switchConfig;

    @Autowired
    private ApplyCenterProxyClient applyCenterProxyClient;

    @Override
    public String getBizNodeName() {
        return "准入输入项节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> inputs;
        Map<String, Object> map = LendRouteInputKeyV3Service.defaultFacts(context);
        processContext.addFacts(map);
        if (MapUtils.isNotEmpty(inputs = lendRouteInputKeyV3Service.getRouteInputKeys(context, lendRouteInputKeyV3Service.getAdmissionInput()))) {
            processContext.getFacts().putAll(inputs);
        }
        // 断直连输入项构建
        if (Boolean.TRUE.equals(switchConfig.getLendCutLineSwitch())) {
            String cutLineMode = applyCenterProxyClient.cutLineModeRouterRoute(context.getLendRouteBoV3().getUid()).getCutLineMode();
            context.getLendRouteV3Resp().setBusinessModel(cutLineMode);
            if (CutLineModeEnumUtil.isCutLineMode(cutLineMode)) {
                Optional.ofNullable(lendRouteInputKeyV3Service.getRouteInputKeys(context, lendRouteInputKeyV3Service.getAdmissionCutLineInput()))
                        .ifPresent(m -> processContext.getFacts().putAll(m));
            }
        }

        LendRouteV3Utils.assembleLeReqFacts(context.getLendRouteBoV3().getLeReqFacts(), processContext.getFacts());
        return createSuccessProcessResult();
    }


}
