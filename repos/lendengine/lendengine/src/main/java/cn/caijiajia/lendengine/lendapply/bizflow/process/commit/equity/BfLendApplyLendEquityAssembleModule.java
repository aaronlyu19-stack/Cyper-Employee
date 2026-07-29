package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static cn.caijiajia.lendengine.common.constant.BizTypeTagCode.USED_EQUITY;

/**
 * 权益创建执行节点
 *
 * @author 付晓飞
 * @date 2025/6/7 10:38
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_ASSEMBLE)
public class BfLendApplyLendEquityAssembleModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LoanCorePricingProxyService loanCorePricingProxyService;
    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;
    @Autowired
    private BfLendApplyLendEquityAssembleModule proxy;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 判断当前订单是否需要创建权益，如果不需要直接返回
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        if (!equityInfo.isHasUsedEquity() || !equityInfo.isEquityNotice()) {
            return createSuccessProcessResult();
        }
        // 2. 权益使用处理
        proxy.equityUsedProcess(context);
        // 3. 设置上下文为使用权益
        BizFlowContextUtils.addFact(processContext, BizDecisionDoLendElementEnum.HAS_USED_EQUITY, true);
        return createSuccessProcessResult();
    }

    /**
     * 权益创建后处理
     * 1. 更新订单信息
     * 2. 新增附加信息
     *
     * @param context 上下文
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void equityUsedProcess(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        // 1. 如果是接收的权益通知，需要更新订单信息
        if (equityInfo.isEquityNotice()) {
            LendApply lendApply = buildLendApply(context, lendApplyBo);
            facadeLendApplySpecialRepository.updateLendApplyUseEquity(lendApply);
            // 2. 新增附加信息
            LendApplyBo.Account account = context.getLendApplyBo().getAccount();
            Map<String, Object> extFieldMap = lendApplyBo.getExtField();
            if (lendApplyBo.fetchLendRecordDataBo().getUserAccType() == UserAccTypeCode.HEAVY_ASSET) {
                // 重资产写入风险定价
                extFieldMap.put(LendExtFieldEnum.RISK_PRICING.getKey(), loanCorePricingProxyService.safetyFetchRiskPricing(input.getUid(), account.getProductCd(),
                        BizFlowFieldGetter.stage(input, lendApplyBo), input.getLendSource()));
            }
            // 是否购买
            extFieldMap.put(LendExtFieldEnum.USED_EQUITY.getKey(), Boolean.TRUE);
            facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(lendApplyBo.getParentBizSerial(), extFieldMap);
            // 3. 置通知触发为false
            equityInfo.setEquityNotice(false);
        }
    }

    /**
     * 构建LendApply对象
     *
     * @param lendApplyBo 借款信息
     * @return LendApply  订单信息
     */
    private LendApply buildLendApply(LendApplyCommitContext context, LendApplyBo lendApplyBo) {
        // 重新计算权益利率和券后利率
        lendApplyBo.getLendRecordDataBo().setAnnualFeeRate(null);
        lendApplyBo.getLendRecordDataBo().setActualAnnualFeeRate(null);
        LendApplyCommitInput input = context.getInput();
        bfBizResolverFactory.resolve(lendApplyBo.fetchAccount().getBizType())
                .dataAssembleModuleForLendRecord(input, lendApplyBo, LoanServiceMapLeSceneEnum.HEAVY_DATA_ASSEMBLE.getCode());
        // 保存订单信息
        LendApply lendApply = new LendApply();
        lendApply.setLendApplyNo(lendApplyBo.getLendApplyNo());
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        lendApply.setCustomerIrr(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getAnnualFeeRate()));
        lendApply.setLendFeeRate(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()));
        if (EquitySystemRpcService.isFeePackageProduct(input.getExposeEquityProductClass())) {
            if (StringUtils.isBlank(input.getBizTypeTag())) {
                lendApply.setBizTypeTag(USED_EQUITY.getTag());
                input.setBizTypeTag(USED_EQUITY.getTag());
            } else if (!StringUtils.contains(input.getBizTypeTag(), USED_EQUITY.getTag())) {
                String bizTypeTag = input.getBizTypeTag() + "," + USED_EQUITY.getTag();
                lendApply.setBizTypeTag(bizTypeTag);
                input.setBizTypeTag(bizTypeTag);
            }
        }
        return lendApply;
    }

}
