package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.MaxLendAmountConfig;
import cn.caijiajia.lendengine.configuration.StageConfig;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeBankGatewayProxyService;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.StagePredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.impl.lend.resolver.AbstractCommonLendResolver;
import cn.caijiajia.lendengine.service.impl.stage.StageServiceImpl;
import cn.caijiajia.lendengine.service.stage.StageDom;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 分期校验
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class StageDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<StagePredicateInput> {

    @Autowired
    protected Configs configs;

    @Autowired
    private FacadeBankGatewayProxyService facadeBankGatewayProxyService;

    @Override
    public StagePredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        StagePredicateInput input = new StagePredicateInput();
        assembleCommonForInput(context, input);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = context.getLendApplyBo().fetchLendRecordDataBo();
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();

        StageDom stageDom = calcStageDom(lendRecordDataBo, commonInput);
        input.setStageDom(stageDom);
        input.setUserAccTypeCode(lendRecordDataBo.getUserAccType());
        return input;
    }

    /**
     * 基于 {@link AbstractCommonLendResolver#checkStageAndLimit} 进行裁剪
     */
    @Override
    @SuppressWarnings({"java:S2259", "JavadocReference"})
    public SimpleLendApplyPredicateOutput verify(StagePredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        String accountType = commonInput.getAccountType();
        StageDom currStageDom = input.getStageDom();
        Integer seqNo = calcSeqNo(input.getLendStepEnum());
        int principle = commonInput.getLendAmount();
        Integer stage = commonInput.getStage();
        UserAccTypeCode userAccType = input.getUserAccTypeCode();

        if (currStageDom == null) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.REQUEST_ERROR, seqNo, "当前分期不支持，当前分期为:" + stage);
        }
        if (LEUtils.nvl(currStageDom.getMin(), 0) > principle || principle > LEUtils.nvl(currStageDom.getMax(), 0)) {
            LELog.warn(log, null, () -> String.format("借款金额超出分期限制: 借款本金: %s, %s期借款限制:min:%s, max:%s", principle, stage, currStageDom.getMin(), currStageDom.getMax()));
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.OVER_SINGLE_LOAN_LIMIT, seqNo);
        }

        checkMaxLendAmount(accountType, seqNo, principle, userAccType);
        return buildPredicateOutputForPass();
    }

    private void checkMaxLendAmount(String accountType, Integer seqNo, int principle, UserAccTypeCode userAccType) {
        if (userAccType == UserAccTypeCode.HEAVY_ASSET) {
            Integer maxAmount = 3000000;
            String overTips = ErrorRspCode.OVER_SINGLE_LOAN_LIMIT.getMsg();
            MaxLendAmountConfig maxLendAmountConfig = configs.getMaxLendAmountConfig();
            if (maxLendAmountConfig != null) {
                maxAmount = LEUtils.nvl(maxLendAmountConfig.getMaxLendAmount(accountType), maxAmount);
                overTips = LEUtils.nvl(maxLendAmountConfig.getOverTips(accountType), overTips);
            }
            if (principle > maxAmount) {
                MonitorV2ExceptionUtils.throwException(ErrorRspCode.OVER_SINGLE_LOAN_LIMIT.getCode(), overTips, seqNo);
            }
        }
    }

    private StageDom calcStageDom(LendApplyBo.LendRecordDataBo lendRecordDataBo, CommonLendApplyPredicateInput commonInput) {
        List<StageDom> stageDomList;
        if (lendRecordDataBo.getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            stageDomList = getStageListByBg(commonInput.getUid(), lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
        } else {
            stageDomList = getStageList(commonInput.getLendAmount(), commonInput.getBank(),
                    commonInput.getAssetId(), commonInput.getAccountType());
        }
        return stageDomList.stream().filter(item -> Objects.equals(commonInput.getStage(), item.getStage())).findFirst().orElse(null);
    }

    private Integer calcSeqNo(LendStepEnum lendStepEnum) {
        Integer seqNo = null;
        if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_END_STAGE_AMOUNT_LIMIT;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_THREE_STAGE_AMOUNT_LIMIT;
        }
        return seqNo;
    }


    /**
     * 完全基于方法 {@linkplain StageServiceImpl#getStageListByRoute} 进行的裁剪，无逻辑变更
     */
    private List<StageDom> getStageList(Integer amount, String bank, String assetId, String businessType) {
        List<StageDom> stageList = Lists.newLinkedList();
        StageConfig stageConfig = configs.getStageConfigNew();
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assetId);

        for (StageConfig.StageUnit stageUnit : stageConfig.getStageList(businessType)) {
            StageDom stageDom = new StageDom();
            stageDom.setText(stageUnit.getText());
            stageDom.setStage(stageUnit.getStage());
            PeriodAmountMapping periodAmountMapping = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().filter(m -> checkStageValid(m, stageUnit.getStage(), amount)).findFirst().orElse(null);
            if (periodAmountMapping == null) {
                continue;
            }
            stageDom.setMin(periodAmountMapping.getMinAmt().multiply(new BigDecimal(100)).intValue());
            stageDom.setMax(periodAmountMapping.getMaxAmt().multiply(new BigDecimal(100)).intValue());
            stageList.add(stageDom);
        }
        return stageList;
    }

    private boolean checkStageValid(PeriodAmountMapping periodAmountMapping, Integer stage, Integer amount) {
        if (periodAmountMapping.getPeriod().equals(stage)) {
            return amount <= periodAmountMapping.getMaxAmt().multiply(new BigDecimal(100)).intValue() &&
                    amount >= periodAmountMapping.getMinAmt().multiply(new BigDecimal(100)).intValue();
        }
        return false;
    }

    private List<StageDom> getStageListByBg(String uid, String bank, String assetId) {
        List<StageDom> stageInfoBos = Lists.newArrayList();
        GetAvailableStagesReq getAvailableStagesReq = GetAvailableStagesReq.builder()
                .uid(uid)
                .bank(bank)
                .assetId(assetId)
                .build();
        List<GetAvailableStagesResp> list = facadeBankGatewayProxyService.getAvailableStages(getAvailableStagesReq);
        for (GetAvailableStagesResp availableStagesResp : list) {
            StageDom stageDom = new StageDom();
            stageDom.setStage(Integer.valueOf(availableStagesResp.getKey()));
            stageDom.setText(availableStagesResp.getText());
            stageDom.setMin(availableStagesResp.getMin());
            stageDom.setMax(availableStagesResp.getMax());
            stageInfoBos.add(stageDom);
        }
        return stageInfoBos;
    }
}
