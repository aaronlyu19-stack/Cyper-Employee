package cn.caijiajia.lendengine.lendapply.bizflow.process.commit;

import cn.caijiajia.applycenter.common.resp.CutLineModeResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.service.applycenter.ApplyCenterProxyClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 断直连模式获取
 * 灰度内用户获取断直连模式
 *
 * @author 付晓飞
 * @date 2022/11/18 4:25 下午
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_CUT_LINE_MODE)
public class BfLendApplyCutLineModeModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LESwitchConfig switchConfig;

    @Autowired
    private Configs configs;

    @Autowired
    private ApplyCenterProxyClient applyCenterProxyClient;

    @Autowired
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 1. 判断用户断直连灰度，灰度外直接返回
        if (Boolean.FALSE.equals(switchConfig.getLendCutLineSwitch())) {
            return createSuccessProcessResult();
        }
        // 2. 灰度内用户获取断直连模式，根据模式构建断直连模式输入项
        CutLineModeResp cutLineModeResp = applyCenterProxyClient.cutLineModeRouterLend(context.getInput().getUid());
        String cutLineMode = cutLineModeResp.getCutLineMode();
        context.getLendApplyBo().setCutLineMode(cutLineMode);
        // 更新断直连模式
        lendApplyProxyRepository.updateCutLineMode(context.getLendApplyBo());
        if (!CutLineModeEnumUtil.isCutLineMode(cutLineMode)) {
            return createSuccessProcessResult();
        }
        // 使用applycenter返回的资方
        LendApplyBo.CutLineInfo cutLineInfo = context.getLendApplyBo().fetchCutLineInfo();
        cutLineInfo.setCutLineBank(cutLineModeResp.getBankCode());
        cutLineInfo.setCutLineAssetId(cutLineModeResp.getAssetId());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.CUT_LINE_MODE_AUDIT_INPUT_KEY, Boolean.TRUE);
        return createSuccessProcessResult();
    }
}
