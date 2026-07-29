package cn.caijiajia.fundcore.service.reconv2.backrecon;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.RepayReconConfig;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.ReconFileType;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @desc ：还款回退对账 处理器
 * @auth ：majc
 * @date ：2023/4/6
 **/
@Slf4j
@Service
public class RepayBackReconProcessor {


    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;
    @Autowired
    protected RepayReconConfig repayReconConfig;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;
    @Autowired
    private RepayPlanService repayPlanService;

    public void assembleBackBizData(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        if (shrinkStagePlan(context, reconBo)) {
            handShrinkStagePlan(context, reconBo);
            return;
        }
        handBizData(context, reconBo);
    }

    private void handShrinkStagePlan(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        // 缩期的首期
        int stageNo = reconBo.getStageNo();
        StageOrder stageOrder = context.getStageOrder();
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
        context.setOrigRepayPlanMap(repayPlanItemBoMap);
        Integer sumAmt = repayPlanItemBoList.stream().filter(v -> v.getStageNo() >= stageNo).map(RepayPlanItemBo::getActualRepaidTotalAmount).reduce(Integer::sum).orElse(0);
        if (reconBo.getActualRepaidPrincipal() < sumAmt) {
            log.warn("标准化还款对账，缩期的还款对账,不符和提前结清场景,总未还本金和{},本次缩期实还本金{}", sumAmt, reconBo.getActualRepaidPrincipal());
            throw new RuntimeException("标准化还款对账，缩期的还款对账,不符和提前结清场景");
        }

        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBoList) {
            // 小于首期的期数 不处理
            if (repayPlanItemBo.getStageNo() < stageNo) {
                continue;
            }
            // 首期处理
            // 本金为当期本金，其他成分取对账文件成分
            if (stageNo == repayPlanItemBo.getStageNo()) {
                reconBo.setSettleStatus("S");
                reconBo.setTransTotalAmount(IntegerMathUtil.minus(reconBo.getTransTotalAmount(), (IntegerMathUtil.minus(reconBo.getActualRepaidPrincipal(), repayPlanItemBo.getDuePrincipal()))));
                reconBo.setActualRepaidPrincipal(repayPlanItemBo.getDuePrincipal());
                handBizData(context, reconBo);
                continue;
            }

            // 首期之后的订单，近存在本金
            RepayReconBo fillReconInfo = RepayReconBo.builder()
                    .bankRepayNo(reconBo.getBankRepayNo())
                    .bankTransNo(reconBo.getBankTransNo())
                    .stageNo(repayPlanItemBo.getStageNo())
                    .transStatus(reconBo.getTransStatus())
                    .settleStatus(reconBo.getSettleStatus())
                    .transDate(reconBo.getTransDate())
                    .repayType(reconBo.getRepayType())
                    .repayMode(reconBo.getRepayMode())
                    .actualType(reconBo.getActualType())
                    .transTotalAmount(repayPlanItemBo.getDuePrincipal())
                    .actualRepaidPrincipal(repayPlanItemBo.getDuePrincipal())
                    .build();

            handBizData(context, fillReconInfo);
        }
    }

    private boolean shrinkStagePlan(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        if (ReconFileType.COMPENSATORY.equals(context.getReconType())) {
            return false;
        }
        Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = context.getOrigRepayPlanMap();
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBoMap.get(reconBo.getStageNo());
        return reconBo.getActualRepaidPrincipal().intValue() > repayPlanItemBo.getDuePrincipal();
    }

    private void handBizData(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        RepayPlanItemBo origRepayPlan = context.getOrigRepayPlanMap().get(reconBo.getStageNo());
        RepayPlanItemBo repayPlanItemBo = assembleRepayPlanItemBo(origRepayPlan, context, reconBo);
        Optional.ofNullable(repayPlanItemBo).ifPresent(bo -> context.getChangeRepayPlanList().add(bo));
    }

    protected RepayPlanItemBo assembleRepayPlanItemBo(RepayPlanItemBo origRepayPlan, FundCoreRepayReconContext context, RepayReconBo reconBo) {
        List<RepayPlanSnapshotBo> repayPlanSnapshotBos = repayPlanSnapshotService.listByOrderNo(origRepayPlan.getStageOrderNo(), origRepayPlan.getStageNo(), origRepayPlan.getFund());

        List<RepayPlanSnapshotBo> collect = repayPlanSnapshotBos.stream().filter(v -> {
            boolean eqScene = ClearingChangeSceneEnum.SETTLEMENT.name().equals(v.getScene());
            boolean eqActualDate = DateUtils.dateToString(reconBo.getTransDate(), DateStyle.YYYY_MM_DD).equals(v.getLastActualRepaidDate());
            return eqScene && eqActualDate;
        }).sorted(Comparator.comparing(RepayPlanSnapshotBo::getVersion)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(collect)) {
            return null;
        }
        RepayPlanSnapshotBo firstSettlePlanSnapshotBo = collect.get(0);
        if (firstSettlePlanSnapshotBo == null || checkPlanSnapshotBack(firstSettlePlanSnapshotBo, origRepayPlan)) {
            log.warn("标准化对账回退,该订单不符合回退逻辑(1.当日未发生结算,2.已经发生过回退),{}", origRepayPlan.getStagePlanNo());
            return null;
        }

        RepayPlanSnapshotBo backPlanSnapshotBo = repayPlanSnapshotBos.stream().filter(v -> v.getVersion().equals(firstSettlePlanSnapshotBo.getVersion() - 1)).findFirst().orElse(null);
        if (backPlanSnapshotBo == null) {
            backPlanSnapshotBo = repayPlanSnapshotBos.stream().filter(v -> v.getVersion() < firstSettlePlanSnapshotBo.getVersion()).sorted(Comparator.comparing(RepayPlanSnapshotBo::getVersion, Comparator.reverseOrder())).findFirst().orElse(null);
        }
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, repayPlanItemBo);
        repayPlanItemBo.setLastReconDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setFundStatus(backPlanSnapshotBo.getFundStatus());
        repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(backPlanSnapshotBo.getFundRepaidTime()).orElse(firstSettlePlanSnapshotBo.getFundRepaidTime()));
        repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setActualLabel(Optional.ofNullable(backPlanSnapshotBo.getActualLabel()).orElse(ClearingRepayLabelEnum.BENEFIT.getCode()));
        repayPlanItemBo.setReconState(backPlanSnapshotBo.getReconState());
        repayPlanItemBo.setExtraComponent(JSON.toJSONString(buildExtraComponent(backPlanSnapshotBo)));
        buildAmountItem(repayPlanItemBo, backPlanSnapshotBo);

        return repayPlanItemBo;

    }

    private boolean checkPlanSnapshotBack(RepayPlanSnapshotBo firstSettlePlanSnapshotBo, RepayPlanItemBo lastSettlePlanSnapshotBo) {
        Integer preActualTotalAmt = Optional.ofNullable(firstSettlePlanSnapshotBo.getPreActualRepaidTotalAmount()).orElse(0);
        Integer actualTotalAmt = Optional.ofNullable(lastSettlePlanSnapshotBo.getActualRepaidTotalAmount()).orElse(0);
        return preActualTotalAmt == actualTotalAmt;

    }

    protected ClearingExtraComponentBo buildExtraComponent(RepayPlanSnapshotBo backPlanSnapshotBo) {
        ClearingExtraComponentBo clearingExtraComponentBo = getExtraComponent(backPlanSnapshotBo);
        if (StringUtils.isNotBlank(clearingExtraComponentBo.getDeductChannel())) {
            return clearingExtraComponentBo;
        }
        clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        return clearingExtraComponentBo;
    }

    protected ClearingExtraComponentBo getExtraComponent(RepayPlanSnapshotBo backPlanSnapshotBo) {
        return ClearingCommonHelper.getClearingExtraComponentBo(backPlanSnapshotBo.getExtraComponent());
    }

    protected void buildAmountItem(RepayPlanItemBo repayPlanItemBo, RepayPlanSnapshotBo backPlanSnapshotBo) {
        // 实结
        buildActualAmount(repayPlanItemBo, backPlanSnapshotBo);

        // 覆盖应还
        buildDueAmount(repayPlanItemBo, backPlanSnapshotBo);

        // 更新对应未还信息
        buildUnpaidAmount(repayPlanItemBo);


    }

    protected void buildUnpaidAmount(RepayPlanItemBo repayPlanItemBo) {
        repayPlanItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getActualRepaidPrincipal()));
        repayPlanItemBo.setUnpaidInterest(IntegerMathUtil.minus(repayPlanItemBo.getDueInterest(), repayPlanItemBo.getActualRepaidInterest()));
        repayPlanItemBo.setUnpaidCharge(IntegerMathUtil.minus(repayPlanItemBo.getDueCharge(), repayPlanItemBo.getActualRepaidCharge()));
        repayPlanItemBo.setUnpaidPenalty(IntegerMathUtil.minus(repayPlanItemBo.getDuePenalty(), repayPlanItemBo.getActualRepaidPenalty()));
        repayPlanItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getActualRepaidBreachOverdue()));
        repayPlanItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getActualRepaidBreachEarlySettle()));
        repayPlanItemBo.setUnpaidFee(IntegerMathUtil.minus(repayPlanItemBo.getDueFee(), repayPlanItemBo.getActualRepaidFee()));
        repayPlanItemBo.setUnpaidReduAmount(repayPlanItemBo.getDueReduAmount());
        repayPlanItemBo.setUnpaidTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(repayPlanItemBo.getUnpaidPrincipal(), repayPlanItemBo.getUnpaidInterest(), repayPlanItemBo.getUnpaidCharge(),
                        repayPlanItemBo.getUnpaidPenalty(), repayPlanItemBo.getUnpaidBreachEarlySettle(), repayPlanItemBo.getUnpaidBreachOverdue(), repayPlanItemBo.getUnpaidFee())
                , repayPlanItemBo.getUnpaidReduAmount()));
    }

    protected void buildDueAmount(RepayPlanItemBo repayPlanItemBo, RepayPlanSnapshotBo backPlanSnapshotBo) {
        repayPlanItemBo.setDuePrincipal(backPlanSnapshotBo.getDuePrincipal());
        repayPlanItemBo.setDueInterest(backPlanSnapshotBo.getDueInterest());
        repayPlanItemBo.setDuePenalty(backPlanSnapshotBo.getDuePenalty());
        repayPlanItemBo.setDueBreachOverdue(backPlanSnapshotBo.getDueBreachOverdue());
        repayPlanItemBo.setDueBreachEarlySettle(backPlanSnapshotBo.getDueBreachEarlySettle());
        repayPlanItemBo.setDueFee(backPlanSnapshotBo.getDueFee());
        repayPlanItemBo.setDueCharge(backPlanSnapshotBo.getDueCharge());
        int dueTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getDueInterest(), repayPlanItemBo.getDuePenalty(),
                repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getDueFee(), repayPlanItemBo.getDueCharge());

        repayPlanItemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建实结金额
     *
     * @param repayPlanItemBo
     * @param backPlanSnapshotBo
     */
    protected void buildActualAmount(RepayPlanItemBo repayPlanItemBo, RepayPlanSnapshotBo backPlanSnapshotBo) {
        repayPlanItemBo.setActualRepaidPrincipal(check2SetDefault(backPlanSnapshotBo.getActualRepaidPrincipal()));
        repayPlanItemBo.setActualRepaidInterest(check2SetDefault(backPlanSnapshotBo.getActualRepaidInterest()));
        repayPlanItemBo.setActualRepaidCharge(check2SetDefault(backPlanSnapshotBo.getActualRepaidCharge()));
        repayPlanItemBo.setActualRepaidPenalty(check2SetDefault(backPlanSnapshotBo.getActualRepaidPenalty()));
        repayPlanItemBo.setActualRepaidBreachOverdue(check2SetDefault(backPlanSnapshotBo.getActualRepaidBreachOverdue()));
        repayPlanItemBo.setActualRepaidBreachEarlySettle(check2SetDefault(backPlanSnapshotBo.getActualRepaidBreachEarlySettle()));
        repayPlanItemBo.setActualRepaidFee(check2SetDefault(backPlanSnapshotBo.getActualRepaidFee()));
        int actualTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getActualRepaidPrincipal(), repayPlanItemBo.getActualRepaidPenalty(), repayPlanItemBo.getActualRepaidInterest(), repayPlanItemBo.getActualRepaidBreachOverdue(),
                repayPlanItemBo.getActualRepaidBreachEarlySettle(), repayPlanItemBo.getActualRepaidFee(), repayPlanItemBo.getActualRepaidCharge());
        repayPlanItemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }

    public void changeBackBizData(FundCoreRepayReconContext context) {
        for (RepayPlanItemBo repayPlanItemBo : context.getChangeRepayPlanList()) {
            Map<Integer, RepayPlanItemBo> origRepayPlanMap = context.getOrigRepayPlanMap();
            updateRepayPlan(repayPlanItemBo, origRepayPlanMap.get(repayPlanItemBo.getStageNo()));
            updateStagePlan(repayPlanItemBo);

        }

    }


    private void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByRecon(currentRepayPlan, origRepayPlan);
    }

    protected int check2SetDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }


    private void updateStagePlan(RepayPlanItemBo repayPlanItemBo) {
        stagePlanService.updateBackRepayRecon(repayPlanItemBo);
    }


}
