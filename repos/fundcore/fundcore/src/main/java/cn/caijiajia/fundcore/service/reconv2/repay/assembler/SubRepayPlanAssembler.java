package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.jointloan.SubRepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.SubLoanReceipt;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilder;
import cn.caijiajia.fundcore.service.fundcore.jointloan.SubRepayPlanService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.RepayReconSettleStatus;
import cn.caijiajia.fundrecon.service.reconv2.helper.ReconForceSceneChecker;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SubRepayPlanAssembler implements IRepayPlanAssembler {

    @Autowired
    protected ClearingConfigs clearingConfigs;

    @Autowired
    protected SubRepayPlanService subRepayPlanService;

    @Autowired
    protected ReconChecker reconChecker;

    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        // 子借据原始分期计划
        SubRepayPlanItemBo origSubRepayPlan = context.getOrigSubRepayPlanMap().get(reconBo.getStageNo());
        if (reconBo.getActualRepaidPrincipal() > origSubRepayPlan.getDuePrincipal()) {
            log.info("标准化还款对账,实结金额大于计划金额,{}", reconBo.getBankRepayNo());

            // 缩期的首期
            int stageNo = reconBo.getStageNo();
            SubLoanReceipt subLoanReceipt = context.getSubLoanReceipt();

            List<SubRepayPlanItemBo> repayPlanItemBoList = subRepayPlanService.querySubRepayPlanBySubLoanNoAndSubFund(subLoanReceipt.getSubLoanReceiptNo(), subLoanReceipt.getSubFund());
            Map<Integer, SubRepayPlanItemBo> repayPlanItemBoMap = repayPlanItemBoList.stream().collect(Collectors.toMap(SubRepayPlanItemBo::getStageNo, Function.identity()));
            context.setOrigSubRepayPlanMap(repayPlanItemBoMap);
            Integer unpaidPrincipalSum = repayPlanItemBoList.stream().filter(v -> v.getStageNo() >= stageNo).map(SubRepayPlanItemBo::getUnpaidPrincipal).reduce(Integer::sum).orElse(0);
            if (reconChecker.overToleranceDif(unpaidPrincipalSum, reconBo.getActualRepaidPrincipal())) {
                log.warn("标准化还款对账，缩期的还款对账,不符和提前结清场景,总未还本金和{},本次缩期实还本金{}", unpaidPrincipalSum, reconBo.getActualRepaidPrincipal());
                throw new RuntimeException("标准化还款对账，缩期的还款对账,不符和提前结清场景");
            }
            SubRepayPlanItemBo minRepayPlan = repayPlanItemBoMap.get(reconBo.getStageNo());

            int remainPrincipal = reconBo.getActualRepaidPrincipal() - (unpaidPrincipalSum - minRepayPlan.getDuePrincipal());
            // 首期优先处理处理
            // 本金为缩期本金和 - 缩期首期之后的剩余本金和 作为首期本金
            reconBo.setSettleStatus("S");
            reconBo.setTransTotalAmount(IntegerMathUtil.minus(reconBo.getTransTotalAmount(), (IntegerMathUtil.minus(reconBo.getActualRepaidPrincipal(), remainPrincipal))));
            reconBo.setActualRepaidPrincipal(remainPrincipal);
            buildChangeItemBo(context, reconBo);

            for (SubRepayPlanItemBo repayPlanItemBo : repayPlanItemBoList) {
                // 小于首期的期数 不处理
                if (repayPlanItemBo.getStageNo() <= stageNo) {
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

                buildChangeItemBo(context, fillReconInfo);
            }
        } else {
            buildChangeItemBo(context, reconBo);
        }

    }

    private void buildChangeItemBo(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        // 根据对账文件数据更新subRepayPlan实结成份
        SubRepayPlanItemBo subRepayPlanItemBo = assembleRepayPlanItemBo(context, reconBo);

        // 添加到需要变更的还款计划中
        Optional.of(subRepayPlanItemBo).ifPresent(bo -> context.getChangeSubRepayPlanList().add(bo));
    }

    private SubRepayPlanItemBo assembleRepayPlanItemBo(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        SubRepayPlanItemBo origSubRepayPlan = context.getOrigSubRepayPlanMap().get(reconBo.getStageNo());

        if (ReconChecker.checkPlanEnd(origSubRepayPlan) && !ReconForceSceneChecker.canCoverPlan(context.getForceScene())) {
            log.info("标准化还款对账,分期已结束,{}", reconBo.getBankRepayNo());
            throw new RepayReconBizException("标准化还款对账,分期已结束");
        }

        SubRepayPlanItemBo subRepayPlanItemBo = new SubRepayPlanItemBo();
        // 拷贝原始计划 到新的对象中，现在数据是一致，后续修改新的还款计划对象
        BeanUtils.copyProperties(origSubRepayPlan, subRepayPlanItemBo);

        // 最后对账时间
        subRepayPlanItemBo.setLastReconDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        // 对资状态 如果对资文件是结清 或 对资文件不是结清但信息流是成功，则状态为结清；如果实结金额大于0，则部分还款
        subRepayPlanItemBo.setFundStatus(setFundStatus(subRepayPlanItemBo, reconBo));

        // 对资还款时间 取对账文件时间，如果没有则使用信息流推送时间
        subRepayPlanItemBo.setFundRepaidTime(Optional.ofNullable(reconBo.getTransDate()).orElse(subRepayPlanItemBo.getFundRepaidTime()));

        // 最后实结时间，取对账文件时间，如果没有则使用信息流推送时间
        subRepayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(subRepayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));

        // 设置实标
        if (StringUtils.isEmpty(subRepayPlanItemBo.getActualLabel()) || ClearingRepayLabelEnum.BENEFIT.getCode().equals(subRepayPlanItemBo.getActualLabel())) {
            ClearingExtraComponentBo extraComponent = getExtraComponent(subRepayPlanItemBo);
            ClearingRepayLabelEnum actualLabel = Optional.ofNullable(ClearingRepayLabelEnum.code2Enum(extraComponent.getPreActualLabel()))
                    .orElse(ClearingRepayLabelEnum.actualType2Enum(reconBo.getActualType()));
            subRepayPlanItemBo.setActualLabel(actualLabel.getCode());
            reconBo.setActualType(actualLabel.name());
        }

        // 构造各成份金额
        buildAmountItem(subRepayPlanItemBo, reconBo);

        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == subRepayPlanItemBo.getFundStatus()) {
            subRepayPlanItemBo.setReconState(subRepayPlanItemBo.getUnpaidTotalAmount() == 0 ? ReconResultStatus.SUCCESS.name() : ReconResultStatus.FAIL.name());
        }

        return subRepayPlanItemBo;

    }

    /**
     * 构建金额相关项
     *
     * @param subRepayPlanItemBo
     * @param reconBo
     */
    private void buildAmountItem(SubRepayPlanItemBo subRepayPlanItemBo, RepayReconBo reconBo) {
        // 实结
        buildActualAmount(subRepayPlanItemBo, reconBo);

        // 用实结项替换应还
        buildDueAmount(subRepayPlanItemBo);

        // 更新对应未还信息
        buildUnpaidAmount(subRepayPlanItemBo);

    }


    /**
     * 分期对资状态设置
     *   如果对资状态为未还（对资文件不是成功 或 分期状态不是结清），但实际还款金额大于0 则为【部分还款】
     *   对资文件是成功，则为【全部还款】
     * @param subRepayPlanItemBo
     * @param reconBo
     * @return
     */
    protected Byte setFundStatus(SubRepayPlanItemBo subRepayPlanItemBo, RepayReconBo reconBo) {
        byte fundStatus = RepayReconSettleStatus.S.name().equals(reconBo.getSettleStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : subRepayPlanItemBo.getFundStatus();
        if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == fundStatus && Optional.ofNullable(subRepayPlanItemBo.getActualRepaidTotalAmount()).orElse(0) > 0) {
            return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
        }
        return fundStatus;
    }


    protected void buildUnpaidAmount(SubRepayPlanItemBo subRepayPlanItemBo) {
        subRepayPlanItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(subRepayPlanItemBo.getDuePrincipal(), subRepayPlanItemBo.getActualRepaidPrincipal()));
        subRepayPlanItemBo.setUnpaidInterest(IntegerMathUtil.minus(subRepayPlanItemBo.getDueInterest(), subRepayPlanItemBo.getActualRepaidInterest()));
        subRepayPlanItemBo.setUnpaidCharge(IntegerMathUtil.minus(subRepayPlanItemBo.getDueCharge(), subRepayPlanItemBo.getActualRepaidCharge()));
        subRepayPlanItemBo.setUnpaidPenalty(IntegerMathUtil.minus(subRepayPlanItemBo.getDuePenalty(), subRepayPlanItemBo.getActualRepaidPenalty()));
        subRepayPlanItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(subRepayPlanItemBo.getDueBreachOverdue(), subRepayPlanItemBo.getActualRepaidBreachOverdue()));
        subRepayPlanItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(subRepayPlanItemBo.getDueBreachEarlySettle(), subRepayPlanItemBo.getActualRepaidBreachEarlySettle()));
        subRepayPlanItemBo.setUnpaidFee(IntegerMathUtil.minus(subRepayPlanItemBo.getDueFee(), subRepayPlanItemBo.getActualRepaidFee()));
        subRepayPlanItemBo.setUnpaidReduAmount(subRepayPlanItemBo.getDueReduAmount());
        subRepayPlanItemBo.setUnpaidTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(subRepayPlanItemBo.getUnpaidPrincipal(), subRepayPlanItemBo.getUnpaidInterest(), subRepayPlanItemBo.getUnpaidCharge(),
                        subRepayPlanItemBo.getUnpaidPenalty(), subRepayPlanItemBo.getUnpaidBreachEarlySettle(), subRepayPlanItemBo.getUnpaidBreachOverdue(), subRepayPlanItemBo.getUnpaidFee())
                , subRepayPlanItemBo.getUnpaidReduAmount()));
    }

    protected void buildDueAmount(SubRepayPlanItemBo subRepayPlanItemBo) {
        subRepayPlanItemBo.setDuePrincipal(subRepayPlanItemBo.getActualRepaidPrincipal());
        subRepayPlanItemBo.setDueInterest(subRepayPlanItemBo.getActualRepaidInterest());
        subRepayPlanItemBo.setDuePenalty(subRepayPlanItemBo.getActualRepaidPenalty());
        subRepayPlanItemBo.setDueBreachOverdue(subRepayPlanItemBo.getActualRepaidBreachOverdue());
        subRepayPlanItemBo.setDueBreachEarlySettle(subRepayPlanItemBo.getActualRepaidBreachEarlySettle());
        subRepayPlanItemBo.setDueFee(subRepayPlanItemBo.getActualRepaidFee());
        subRepayPlanItemBo.setDueCharge(subRepayPlanItemBo.getActualRepaidCharge());
        int dueTotalAmount = IntegerMathUtil.add(subRepayPlanItemBo.getDuePrincipal(), subRepayPlanItemBo.getDueInterest(), subRepayPlanItemBo.getDuePenalty(),
                subRepayPlanItemBo.getDueBreachOverdue(), subRepayPlanItemBo.getDueBreachEarlySettle(), subRepayPlanItemBo.getDueFee(), subRepayPlanItemBo.getDueCharge());

        subRepayPlanItemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建实结金额
     *
     * @param subRepayPlanItemBo
     * @param reconBo
     */
    protected void buildActualAmount(SubRepayPlanItemBo subRepayPlanItemBo, RepayReconBo reconBo) {
        subRepayPlanItemBo.setActualRepaidPrincipal(check2SetDefault(reconBo.getActualRepaidPrincipal()));
        subRepayPlanItemBo.setActualRepaidInterest(check2SetDefault(reconBo.getActualRepaidInterest()));
        subRepayPlanItemBo.setActualRepaidCharge(check2SetDefault(reconBo.getActualRepaidCharge()));
        subRepayPlanItemBo.setActualRepaidPenalty(check2SetDefault(reconBo.getActualRepaidPenalty()));
        subRepayPlanItemBo.setActualRepaidBreachOverdue(check2SetDefault(reconBo.getActualRepaidBreachOverdue()));
        subRepayPlanItemBo.setActualRepaidBreachEarlySettle(check2SetDefault(reconBo.getActualRepaidBreachEarlySettle()));
        subRepayPlanItemBo.setActualRepaidFee(check2SetDefault(reconBo.getActualRepaidFee()));
        int actualTotalAmount = IntegerMathUtil.add(subRepayPlanItemBo.getActualRepaidPrincipal(), subRepayPlanItemBo.getActualRepaidPenalty(), subRepayPlanItemBo.getActualRepaidInterest(), subRepayPlanItemBo.getActualRepaidBreachOverdue(),
                subRepayPlanItemBo.getActualRepaidBreachEarlySettle(), subRepayPlanItemBo.getActualRepaidFee(), subRepayPlanItemBo.getActualRepaidCharge());
        subRepayPlanItemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }


    protected ClearingExtraComponentBo getExtraComponent(SubRepayPlanItemBo itemBo) {
        return ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
    }

    protected Byte setFundStatus(ClearingRepayReconBo clearingRepayReconBo, ClearingRepayReconBuilder.BuildItemBo buildItemBo) {
        if (clearingRepayReconBo.getFundStatus() != null) {
            return clearingRepayReconBo.getFundStatus().getCode();
        }
        return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
    }

    protected int check2SetDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    @Override
    public boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        return context.getSubLoanReceipt() != null;
    }

    @Override
    public int orderBy() {
        return Level.HIGH_LEVEL.getLevel();
    }
}
