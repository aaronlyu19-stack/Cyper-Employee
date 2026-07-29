package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.diversion;

import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base.BfLendApplyDataAssembleCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * 授信后轻资产分期上下限校验
 *
 * @author: 郭永康
 * @date 2024-05-17 18:26
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_HEAVY_TO_LIGHT_AFTER_STAGE_CHECK)
public class BfLendApplyHeavyToLightAfterStageCheckModule extends BfLendApplyDataAssembleCommonModule {

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LightLendFunctionService lightLendFunctionService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_STAGE_CHECK_SUCCESS);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.LIGHT_POLLING_RESULT);
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 分期上下限校验
        if (stageLimitCheck(lendApplyBo, context)) {
            // 校验未通过，继续轮询
            return createSuccessProcessResult();
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HEAVY_TO_LIGHT_STAGE_CHECK_SUCCESS, Boolean.TRUE);
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LIGHT_POLLING_RESULT, Boolean.TRUE);
        lendApplyBo.setHeavyToLightHeavy(Boolean.TRUE);// todo 重转轻和轻资产轮询能共用吗？
        return createSuccessProcessResult();
    }


    /**
     * 分期上下限校验
     *
     * @param lendApplyBo 贷款申请业务对象，包含贷款相关的信息，如轻资产路径、重资产实际年化费率等。
     * @return 校验不通过返回true；否则返回false
     */
    private boolean stageLimitCheck(LendApplyBo lendApplyBo, LendApplyCommitContext context) {
        String assetId = lendApplyBo.fetchBankRoute().getBankInfo().getAssetId();
        String bank = lendApplyBo.fetchBankRoute().getBankInfo().getBank();
        String uid = context.getInput().getUid();
        Integer stage = context.getInput().getStage();
        // 分期上下限校验
        return checkSupportStage(uid, bank, assetId, stage, lendApplyBo, context.getInput());
    }


    /**
     * 检查用户选择的分期是否支持，即检查用户在某个资方的可用额度是否满足该分期的最低金额要求。
     *
     * @param uid           用户唯一标识。
     * @param bank          资方
     * @param assetId       资金包
     * @param useStage      用户选择的分期阶段。
     * @param lendApplyBo   用户的贷款申请信息。
     * @return 如果检查通过返回false，如果可用额度不满足要求则返回true，并记录检查结果。
     */
    public boolean checkSupportStage(String uid, String bank, String assetId, Integer useStage, LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        try {
            int lendAmount = BizFlowFieldGetter.lendAmount(input, lendApplyBo);

            // 获取资方支持的分期上下限
            List<GetAvailableStagesResp> bgAvailableStages = bankGatewayProxyService.getAvailableStages(GetAvailableStagesReq.builder()
                    .uid(uid)
                    .bank(bank)
                    .assetId(assetId)
                    .build());

            // 根据资方支持的分期上下限构建分期金额映射
            Map<Integer, PeriodAmountMapping> periodAmountMappingMap = lightLendFunctionService.buildPeriodAmountMapping(bgAvailableStages, assetId);

            // 获取用户选择的分期对应的金额映射
            PeriodAmountMapping periodAmountMapping = periodAmountMappingMap.get(useStage);

            // 用户选择的分期不在资方支持的分期范围内
            if (null == periodAmountMapping) {
                LELog.info(log, () -> LogPayLoad.of("用户选择的分期不在资方支持的分期范围内", useStage));
                lendEngineLogSupport.saveForStageLimitCheck(lendApplyBo.getStageOrderNo(), null, null, lendAmount, assetId);
                return true;
            }

            // 检查借款金额是否在分期上下限范围内
            if (new BigDecimal(lendAmount).compareTo(periodAmountMapping.getMinAmt()) < 0
                    || new BigDecimal(lendAmount).compareTo(periodAmountMapping.getMaxAmt()) > 0) {
                // 如果不满足，记录检查结果
                LELog.info(log, () -> LogPayLoad.of("用户借款金额不在资方支持的分期范围内", lendAmount));
                lendEngineLogSupport.saveForStageLimitCheck(lendApplyBo.getStageOrderNo(), periodAmountMapping.getMinAmt(), periodAmountMapping.getMaxAmt(), lendAmount, assetId);
                return true;
            }
        } catch (Exception e) {
            // 记录异常信息
            LELog.warn(log, e, () -> LogPayLoad.of("资方分期校验失败", uid));
            return true;
        }
        return false;
    }
}