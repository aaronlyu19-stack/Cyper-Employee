package cn.caijiajia.lendengine.lendapply.service.loancore.loancore;

import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.loan.*;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.util.BeanCopyUtil;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
@Service
@SuppressWarnings({"DuplicatedCode"})
public class LoanCoreStageOrderConfirmService {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private LEDataAnalysisProxyService leDataAnalysisProxyService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private BizFlowBizPojoGetter bizFlowBizPojoGetter;

    @Autowired
    private LoanCoreTrialBfService loanCoreTrialBfService;

    /**
     * 放款入账公共入参准备
     */
    public NewConfirmOrderReq buildNewConfirmOrderReq(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        Optional<Coupon> coupon = bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo);
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = lendApplyBo.fetchLendRecordDataBo().fetchDockingResult();

        NewConfirmOrderReq newConfirmCreateOrderReq = new NewConfirmOrderReq();
        coupon.ifPresent(item -> {
            newConfirmCreateOrderReq.setCoupon(buildCouponForLoanCord(item));
            newConfirmCreateOrderReq.setCouponInput(item);
        });
        newConfirmCreateOrderReq.setOrderNo(lendApplyBo.getStageOrderNo());
        newConfirmCreateOrderReq.setBank(lendRecordDataBo.getBank());
        newConfirmCreateOrderReq.setAssetId(lendRecordDataBo.getAssetId());
        newConfirmCreateOrderReq.setCreationSerial(input.getBizSerial());

        newConfirmCreateOrderReq.setLendCardId(lendRecordDataBo.getLendCardId());
        newConfirmCreateOrderReq.setLendFundCode(dockingResult.getLendFundCode());
        newConfirmCreateOrderReq.setBankOrderInfoBo(dockingResult.getBankStageOrderBo());
        newConfirmCreateOrderReq.setLendDate(BizFlowFieldGetter.dockingLendDate(input, lendApplyBo));
        newConfirmCreateOrderReq.setOuterRiskCode(lendApplyBo.fetchLoanAudit().getApiRejectHlOwner());
        return newConfirmCreateOrderReq;
    }

    public cn.caijiajia.loan.common.Coupon buildCouponForLoanCord(Coupon coupon) {
        return cn.caijiajia.loan.common.Coupon.builder()
                .couponId(coupon.getCouponId())
                .couponTypeEnum(cn.caijiajia.loan.common.constants.CouponTypeEnum.valueOf(coupon.getCouponType().name()))
                .useConditions(coupon.getUseConditions())
                .value(coupon.getValue())
                .build();
    }

    /**
     * 根据以下方法改造而来
     * {@link LoanService#lendTrailNew(cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq, cn.caijiajia.lendengine.service.loan.OrderInfoLCBo, cn.caijiajia.lendengine.bo.PayBo)}
     */
    @SuppressWarnings("JavadocReference")
    public void lendTrailNewV2AndDoConfirm(NewConfirmOrderReq newCreateOrderReq, OrderInfoLCBo stageOrderInfo, LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.ObsoleteField obsoleteField = lendApplyBo.fetchObsoleteField();
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();

        stageOrderInfo.setAnnualFeeRate(new BigDecimal(lendRecordDataBo.getAnnualFeeRate()));
        stageOrderInfo.setRiskIntRate(LEUtils.divide100WithHalfUp(new BigDecimal(lendRecordDataBo.getAnnualFeeRate())));
        // 构造试算request
        LeLoanTrialResp loanTrialResp = loanCoreTrialBfService.trial(lendApplyBo, input, newCreateOrderReq.getCouponInput(), null);
        obsoleteField.setTotalWarrantyFee(String.valueOf(LEUtils.toYuanV2(loanTrialResp.getTotalWarrantyFee() == null ? 0 : loanTrialResp.getTotalWarrantyFee())));
        obsoleteField.setWarrantyStage(loanTrialResp.getTotalStage());
        stageOrderInfo.setInterestRate(LEUtils.convertWithHalfUp(loanTrialResp.getActualAnnualFeeRate()));
        BigDecimal fundCostIntRate = loanTrialResp.getCapitalIRR();
        // 如果是浮动利率，取transStatus返回
        if (Objects.nonNull(lendRecordDataBo.getDockingResult()) && BooleanUtils.isTrue(lendRecordDataBo.getDockingResult().getIsVariableInterestRate())) {
            fundCostIntRate = lendRecordDataBo.getDockingResult().getFundInterestRate();
        }
        stageOrderInfo.setFundCostIntRate(LEUtils.convertWithHalfUp(fundCostIntRate));
        stageOrderInfo.setLoanConfigs(loanTrialResp.getLoanConfigs());

        Map<Integer, TrialStagePlanForTrialResp> loanTrialRespMap = createLendTrialRespMap(loanTrialResp);
        List<StagePlanNewBo> stagePlanList = initStagePlans(stageOrderInfo, loanTrialRespMap);
        stageOrderInfo.setAnnualFeeRate(NumberArithmeticUtils.safeMultiply(LEUtils.convertWithHalfUp(loanTrialResp.getActualAnnualFeeRate()), NumberArithmeticUtils.ONE_HUNDRED));
        //借款试算，及本金和订单金额校验
        stageOrderInfo.setStagePlanNewBos(stagePlanList);
        //收口试算返回值 非满减券 送回试算返回的值
        if (LendUtils.isTradeFullMinusCoupon(bizFlowBizPojoGetter.coupon(input, lendApplyBo).map(Coupon::getCouponType).orElse(null))) {
            newCreateOrderReq.setApplyPrincipal(amount.getApplyPrincipal());
            newCreateOrderReq.setReducePrincipal(amount.getReducePrincipal());
        } else {
            newCreateOrderReq.setApplyPrincipal(amount.getApplyPrincipal() != null ? amount.getApplyPrincipal() : loanTrialResp.getApplyPrincipal());
            newCreateOrderReq.setReducePrincipal(loanTrialResp.getReducePrincipal());
            newCreateOrderReq.setLendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        }
        //5. 支付回调
        loanCoreService.confirmOrderV2(newCreateOrderReq, stageOrderInfo);
        //发送消息
        try {
            lendengineProducer.sendNewLendSuccessMsg(leDataAnalysisProxyService.toLoanSuccessMsgV2(stageOrderInfo, stagePlanList));
        } catch (Exception e) {
            LELog.warn(log, e, () -> "loan confirm send dataanalysis.exchange.loanSuccess error.");
        }
    }

    public Map<Integer, TrialStagePlanForTrialResp> createLendTrialRespMap(LeLoanTrialResp loanTrialResp) {
        return loanTrialResp.getTrialStagePlanForTrialRespList().stream()
                .collect(Collectors.toMap(TrialStagePlanForTrialResp::getStageNo, trialStagePlan -> trialStagePlan, (key1, key2) -> key2));
    }

    private List<StagePlanNewBo> initStagePlans(final OrderInfoLCBo order, Map<Integer, TrialStagePlanForTrialResp> loanTrialRespMap) {
        final List<StagePlanNewBo> stagePlanList = Lists.newArrayList();
        for (int step = 0; step < order.getStage(); step++) {
            StagePlanNewBo stagePlan = new StagePlanNewBo();
            stagePlan.setStagePlanNo(generateStagePlanNo(order.getOrderNo(), order.getStage(), step));
            int stageNo = step + 1;
            stagePlan.setStageNo(stageNo);
            stagePlan.setOrderNo(order.getOrderNo());
            stagePlan.setUid(order.getUid());
            stagePlan.setStageTotal(order.getStage());
            stagePlan.setStatus(StagePlanStatus.LENDING.toString());
            stagePlan.setExceedStatus(ExceedStatus.M0.toString());
            TrialStagePlanForTrialResp trialResp = loanTrialRespMap.get(stagePlan.getStageNo());
            stagePlan.setRepaymentDate(trialResp.getRepaymentDate());
            BeanCopyUtil.copy(trialResp, stagePlan);
            stagePlanList.add(stagePlan);
        }
        return stagePlanList;
    }

    /**
     * @return 分期订单号 + 2位分期总期数 + 2位期数
     */
    private String generateStagePlanNo(String orderNo, int stage, int i) {
        return orderNo + leftPadWithZero(stage) + leftPadWithZero(i);
    }

    private String leftPadWithZero(Integer value) {
        return StringUtils.leftPad(String.valueOf(value), 2, '0');
    }
}
