package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dohevaytoLight;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionDoLendPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.dto.DecisonHeavyToLightResult;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.output.BizDecisionDoLendOutputHeavyToLightResolver;
import cn.caijiajia.lendengine.util.IDUtils;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @author handian
 * @Date 2022/4/26 17:57
 * @Description:
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PROCEED)
public class BfLendApplyDecisionDoLendHeavyToLightProceedModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private BizDecisionDoLendPerformer bizDecisionDoLendPerformer;

    @Autowired
    private BizDecisionDoLendOutputHeavyToLightResolver outputHeavyToLightResolver;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        Map<String, Object> factsOutput = bizDecisionDoLendPerformer.separateFactsForOutput(processContext, Lists.newArrayList(
                BizDecisionDoLendElementEnum.DOCKING_DO_LEND,
                BizDecisionDoLendElementEnum.OUT_ASSET_BANK,
                BizDecisionDoLendElementEnum.OUT_ASSET_ID
        ));

        if (!EnvUtil.isProd()) {
            log.info("重导轻策略输出结果{}", JSONObject.toJSONString(factsOutput, SerializerFeature.DisableCircularReferenceDetect));
        }

        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS);

        DecisonHeavyToLightResult result = outputHeavyToLightResolver.resolve(factsOutput);
        if (result == null || StringUtils.isAnyBlank(result.getAssetid(), result.getAssetbank())) {
            return createSuccessProcessResult();
        }
        buildRebuildBanKInfo(context, result);
        if (BizFlowFieldGetter.loanAuditRejected(context.getLendApplyBo())) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_REJECT, Boolean.TRUE);
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.TRUE);
        return createSuccessProcessResult();
    }

    private void buildRebuildBanKInfo(LendApplyCommitContext context, DecisonHeavyToLightResult result) {
        LendApplyBo.BankRoute.RouteBankInfo routeBankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        routeBankInfo.setValid(Boolean.TRUE);
        routeBankInfo.setBizSerial(IDUtils.genId());
        routeBankInfo.setAssetId(result.getAssetid());
        routeBankInfo.setBank(result.getAssetbank());
        context.getLendApplyBo().fetchBankRoute().setBankInfo(routeBankInfo);
    }


}
