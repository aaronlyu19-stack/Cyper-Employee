package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayReconConfig;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.reconv2.FundCoreReconConst;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilder;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import cn.caijiajia.fundrecon.enums.RepayActualType;
import cn.caijiajia.fundrecon.enums.RepayReconSettleStatus;
import cn.caijiajia.fundrecon.service.reconv2.helper.ReconForceSceneChecker;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class BaseRepayPlanAssembler implements IRepayPlanAssembler {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected RepayReconConfig repayReconConfig;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected ReconChecker reconChecker;
    @Autowired
    protected Configs configs;


    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        RepayPlanItemBo origRepayPlan = context.getOrigRepayPlanMap().get(reconBo.getStageNo());

        RepayPlanItemBo repayPlanItemBo = assembleRepayPlanItemBo(origRepayPlan, context, reconBo);
        Optional.ofNullable(repayPlanItemBo).ifPresent(bo -> context.getChangeRepayPlanList().add(bo));
    }

    protected RepayPlanItemBo assembleRepayPlanItemBo(RepayPlanItemBo origRepayPlan,FundCoreRepayReconContext context, RepayReconBo reconBo) {
        if (ReconChecker.checkPlanEnd(origRepayPlan) && !ReconForceSceneChecker.canCoverPlan(context.getForceScene())) {
            log.info("标准化还款对账,分期已结束,{}", reconBo.getBankRepayNo());
            throw new RepayReconBizException("标准化还款对账,分期已结束");
        }
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, repayPlanItemBo);
        repayPlanItemBo.setLastReconDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setFundStatus(setFundStatus(repayPlanItemBo, reconBo));
        repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(reconBo.getTransDate()).orElse(repayPlanItemBo.getFundRepaidTime()));
        repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));

        if (StringUtils.isEmpty(repayPlanItemBo.getActualLabel()) || ClearingRepayLabelEnum.BENEFIT.getCode().equals(repayPlanItemBo.getActualLabel())) {
            ClearingExtraComponentBo extraComponent = getExtraComponent(repayPlanItemBo);
            ClearingRepayLabelEnum actualLabel = Optional.ofNullable(ClearingRepayLabelEnum.code2Enum(extraComponent.getPreActualLabel()))
                    .orElse(ClearingRepayLabelEnum.actualType2Enum(reconBo.getActualType()));
            repayPlanItemBo.setActualLabel(actualLabel.getCode());
            reconBo.setActualType(actualLabel.name());
        }

        buildAmountItem(repayPlanItemBo, reconBo);

        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus()) {
            repayPlanItemBo.setReconState(repayPlanItemBo.getUnpaidTotalAmount() == 0 ? ReconResultStatus.SUCCESS.name() : ReconResultStatus.FAIL.name());
        }

        repayPlanItemBo.setExtraComponent(JSON.toJSONString(buildExtraComponent(context, repayPlanItemBo)));

        return repayPlanItemBo;

    }

    /**
     * 构建金额相关项
     *
     * @param repayPlanItemBo
     * @param reconBo
     */
    protected void buildAmountItem(RepayPlanItemBo repayPlanItemBo, RepayReconBo reconBo) {
        // 实结
        buildActualAmount(repayPlanItemBo, reconBo);

        // 用实结项替换应还
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus() && checkIfFillDue(repayPlanItemBo)) {
            // 覆盖应还
            buildDueAmount(repayPlanItemBo);
        } else {
            // 应还 减免金额
            repayPlanItemBo.setDueReduAmount(Optional.ofNullable(reconBo.getReduAmount()).orElse(repayPlanItemBo.getDueReduAmount()));
            repayPlanItemBo.setDueTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getDueInterest(), repayPlanItemBo.getDueCharge(),
                    repayPlanItemBo.getDuePenalty(), repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getDueFee())
                    , repayPlanItemBo.getDueReduAmount()));
        }

        // 更新对应未还信息
        buildUnpaidAmount(repayPlanItemBo);

        repayPlanItemBo.setFundStatus(setFundStatus(repayPlanItemBo, reconBo));

    }

    protected boolean checkIfFillDue(RepayPlanItemBo repayPlanItemBo) {
        if (clearingConfigs.getReconNotFillDueBanks().contains(repayPlanItemBo.getFund())) {
            return false;
        }
        if (reconChecker.needAccum(repayPlanItemBo.getAssetId(),repayPlanItemBo.getFund())) {
            return false;
        }
        return true;
    }


    protected Byte setFundStatus(RepayPlanItemBo repayPlanItemBo, RepayReconBo reconBo) {
        byte fundStatus = RepayReconSettleStatus.S.name().equals(reconBo.getSettleStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : repayPlanItemBo.getFundStatus();
        if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == fundStatus && Optional.ofNullable(repayPlanItemBo.getActualRepaidTotalAmount()).orElse(0) > 0) {
            return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
        }
        return fundStatus;
    }


    protected ClearingExtraComponentBo buildExtraComponent(FundCoreRepayReconContext context, RepayPlanItemBo repayPlanItemBo) {
        TransLog transLog = context.getTransLog();

        ClearingExtraComponentBo clearingExtraComponentBo = getExtraComponent(repayPlanItemBo);
        if (StringUtils.isBlank(clearingExtraComponentBo.getDeductChannel())) {
            if (transLog != null && StringUtils.isNotBlank(transLog.getDeductChannel()) && transLog.getDeductChannel().equals(repayPlanItemBo.getFund())) {
                clearingExtraComponentBo.setDeductChannel(repayPlanItemBo.getFund());
            } else {
                clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            }
        }
        //众安服务费结算提前结清期次判断首期才落，资金包配置化
        if (BankEnum.ZHONGANBX.name().equals(repayPlanItemBo.getFund()) &&
                RepayActualType.BENEFIT.name().equals(context.getReconBo().getActualType()) &&
                (("S".equals(context.getReconBo().getRepayType()) &&
                        Objects.equals(repayPlanItemBo.getStageNo(), context.getReconBo().getStageNo())) ||
                        "N".equals(context.getReconBo().getRepayType())) && configs.getBankAssetidList().containsKey(CommonConstant.FUND_SERVICE_FEE_SAVE)
                && configs.getBankAssetidList().get(CommonConstant.FUND_SERVICE_FEE_SAVE).contains(repayPlanItemBo.getAssetId())) {
            clearingExtraComponentBo.setFundServiceFee(
                    new BigDecimal(context.getReconBo().getOriginData().split(",")[14])
                            .multiply(new BigDecimal("100"))
                            .intValue()
            );
        }
        //众安代偿也要落服务费,资金包配置化
        if (BankEnum.ZHONGANBX.name().equals(repayPlanItemBo.getFund()) &&
                RepayActualType.COMPENSATORY.name().equals(context.getReconBo().getActualType()) && configs.getBankAssetidList().containsKey(CommonConstant.FUND_SERVICE_FEE_SAVE)
                && configs.getBankAssetidList().get(CommonConstant.FUND_SERVICE_FEE_SAVE).contains(repayPlanItemBo.getAssetId())) {
            clearingExtraComponentBo.setFundServiceFee(
                    new BigDecimal(context.getReconBo().getOriginData().split(",")[7])
                            .multiply(new BigDecimal("100"))
                            .intValue()
            );
        }

        return clearingExtraComponentBo;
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

    protected void buildDueAmount(RepayPlanItemBo repayPlanItemBo) {
        repayPlanItemBo.setDuePrincipal(repayPlanItemBo.getActualRepaidPrincipal());
        repayPlanItemBo.setDueInterest(repayPlanItemBo.getActualRepaidInterest());
        repayPlanItemBo.setDuePenalty(repayPlanItemBo.getActualRepaidPenalty());
        repayPlanItemBo.setDueBreachOverdue(repayPlanItemBo.getActualRepaidBreachOverdue());
        repayPlanItemBo.setDueBreachEarlySettle(repayPlanItemBo.getActualRepaidBreachEarlySettle());
        repayPlanItemBo.setDueFee(repayPlanItemBo.getActualRepaidFee());
        repayPlanItemBo.setDueCharge(repayPlanItemBo.getActualRepaidCharge());
        int dueTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getDueInterest(), repayPlanItemBo.getDuePenalty(),
                repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getDueFee(), repayPlanItemBo.getDueCharge());

        repayPlanItemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建实结金额
     *
     * @param repayPlanItemBo
     * @param reconBo
     */
    protected void buildActualAmount(RepayPlanItemBo repayPlanItemBo, RepayReconBo reconBo) {
        repayPlanItemBo.setActualRepaidPrincipal(check2SetDefault(reconBo.getActualRepaidPrincipal()));
        repayPlanItemBo.setActualRepaidInterest(check2SetDefault(reconBo.getActualRepaidInterest()));
        repayPlanItemBo.setActualRepaidCharge(check2SetDefault(reconBo.getActualRepaidCharge()));
        repayPlanItemBo.setActualRepaidPenalty(check2SetDefault(reconBo.getActualRepaidPenalty()));
        repayPlanItemBo.setActualRepaidBreachOverdue(check2SetDefault(reconBo.getActualRepaidBreachOverdue()));
        repayPlanItemBo.setActualRepaidBreachEarlySettle(check2SetDefault(reconBo.getActualRepaidBreachEarlySettle()));
        repayPlanItemBo.setActualRepaidFee(check2SetDefault(reconBo.getActualRepaidFee()));
        int actualTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getActualRepaidPrincipal(), repayPlanItemBo.getActualRepaidPenalty(), repayPlanItemBo.getActualRepaidInterest(), repayPlanItemBo.getActualRepaidBreachOverdue(),
                repayPlanItemBo.getActualRepaidBreachEarlySettle(), repayPlanItemBo.getActualRepaidFee(), repayPlanItemBo.getActualRepaidCharge());
        repayPlanItemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }

    protected ClearingExtraComponentBo getExtraComponent(RepayPlanItemBo itemBo) {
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
        return true;
    }

    @Override
    public int orderBy() {
        return Level.BASIC_LEVEL.getLevel();
    }
}
