package cn.caijiajia.fundcore.service.reconv2.repay.assembler;

import cn.caijiajia.framework.exceptions.RepayReconBizException;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.reconv2.checker.ReconChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2022/7/27
 * @desc 累加流水对账
 **/
@Slf4j
@Service
public class CumSumRepayPlanAssembler extends BaseRepayPlanAssembler {

    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Override
    public int orderBy() {
        return Level.LOW_LEVEL.getLevel();
    }

    @Override
    public void assemble(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        RepayPlanItemBo origRepayPlan = context.getOrigRepayPlanMap().get(reconBo.getStageNo());
        if (ReconChecker.checkPlanEnd(origRepayPlan)) {
            log.info("标准化还款对账,分期已结束,{}", reconBo.getBankRepayNo());
            throw new RepayReconBizException("标准化还款对账,分期已结束");
        }
        if (origRepayPlan.getFundRepaidTime() != null &&
                LocalDateUtils.dateToLocalDate(reconBo.getTransDate()).compareTo(LocalDateUtils.dateToLocalDate(origRepayPlan.getFundRepaidTime())) < 0
                && origRepayPlan.getLastActualRepaidDate() != null && StringUtils.isNotBlank(origRepayPlan.getActualLabel())) {
            List<RepayPlanItemBo> backRepayPlanItemBo = buildBackRepayItem(origRepayPlan, reconBo);
            RepayPlanItemBo accumRepayItemBo = buildAccumPlanItem(buildAccumReconBo(reconBo, origRepayPlan), origRepayPlan);
            context.setBack2Accum(Pair.of(backRepayPlanItemBo, accumRepayItemBo));
            log.info("标准化还款对账，资方文件时间回退，上下文内容：{}", JSON.toJSONString(context));
        } else {
            RepayReconBo accumItemBo = buildAccumReconBo(reconBo, origRepayPlan);
            RepayPlanItemBo accumRepayItemBo = assembleRepayPlanItemBo(origRepayPlan, context, accumItemBo);
            context.getChangeRepayPlanList().add(accumRepayItemBo);
            log.info("标准化还款对账，累加流水对账，上下文内容：{}", JSON.toJSONString(context));
        }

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

        // 应还 减免金额
        repayPlanItemBo.setDueReduAmount(Optional.ofNullable(reconBo.getReduAmount()).orElse(repayPlanItemBo.getDueReduAmount()));
        repayPlanItemBo.setDueTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getDueInterest(), repayPlanItemBo.getDueCharge(),
                repayPlanItemBo.getDuePenalty(), repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getDueFee())
                , repayPlanItemBo.getDueReduAmount()));

        // 更新对应未还信息
        buildUnpaidAmount(repayPlanItemBo);

        repayPlanItemBo.setFundStatus(setFundStatus(repayPlanItemBo, reconBo));

    }

    private List<RepayPlanItemBo> buildBackRepayItem(RepayPlanItemBo origRepayPlan, RepayReconBo reconBo) {
        List<RepayPlanSnapshotBo> repayPlanSnapshotBos = repayPlanSnapshotService.listByOrderNo(origRepayPlan.getStageOrderNo(), origRepayPlan.getStageNo(), origRepayPlan.getFund());
        if (CollectionUtils.isEmpty(repayPlanSnapshotBos)) {
            return Arrays.asList(origRepayPlan);
        }

        List<RepayPlanItemBo> repayPlanItemBoList = new ArrayList<>();
        RepayPlanSnapshotBo preBo = null;
        List<RepayPlanSnapshotBo> sortList = repayPlanSnapshotBos.stream().sorted(Comparator.comparingInt(RepayPlanSnapshotBo::getVersion)).collect(Collectors.toList());
        for (RepayPlanSnapshotBo repayPlanSnapshotBo : sortList) {
            if (!ClearingChangeSceneEnum.SETTLEMENT.name().equals(repayPlanSnapshotBo.getScene()) || repayPlanSnapshotBo.getLastActualRepaidDate() == null ||
                    reconBo.getTransDate().after(DateUtils.stringToDate(repayPlanSnapshotBo.getLastActualRepaidDate(), DateStyle.YYYY_MM_DD))) {
                preBo = repayPlanSnapshotBo;
                continue;
            }
            repayPlanItemBoList.add(buildActualRepaidAmount(origRepayPlan, preBo, reconBo));
            preBo = repayPlanSnapshotBo;
        }
        repayPlanItemBoList.add(buildActualRepaidAmount(origRepayPlan, preBo, reconBo));
        return repayPlanItemBoList;
    }

    private RepayPlanItemBo buildActualRepaidAmount(RepayPlanItemBo origRepayPlan, RepayPlanSnapshotBo preBo, RepayReconBo reconBo) {
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, repayPlanItemBo);
        repayPlanItemBo.setFundRepaidTime(reconBo.getTransDate());
        repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(reconBo.getTransDate(), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setActualRepaidPrincipal(IntegerMathUtil.add(preBo.getActualRepaidPrincipal(), reconBo.getActualRepaidPrincipal()));
        repayPlanItemBo.setActualRepaidInterest(IntegerMathUtil.add(preBo.getActualRepaidInterest(), reconBo.getActualRepaidInterest()));
        repayPlanItemBo.setActualRepaidPenalty(IntegerMathUtil.add(preBo.getActualRepaidPenalty(), reconBo.getActualRepaidPenalty()));
        repayPlanItemBo.setActualRepaidFee(IntegerMathUtil.add(preBo.getRepaidFee(), reconBo.getActualRepaidFee()));
        repayPlanItemBo.setActualRepaidBreachOverdue(IntegerMathUtil.add(preBo.getActualRepaidBreachOverdue(), reconBo.getActualRepaidBreachOverdue()));
        repayPlanItemBo.setActualRepaidBreachEarlySettle(IntegerMathUtil.add(preBo.getActualRepaidBreachEarlySettle(), reconBo.getActualRepaidBreachEarlySettle()));
        repayPlanItemBo.setActualRepaidCharge(IntegerMathUtil.add(preBo.getActualRepaidCharge(), reconBo.getActualRepaidCharge()));
        int actualTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getActualRepaidPrincipal(), repayPlanItemBo.getActualRepaidPenalty(),
                repayPlanItemBo.getActualRepaidInterest(), repayPlanItemBo.getActualRepaidBreachOverdue(),
                repayPlanItemBo.getActualRepaidBreachEarlySettle(), repayPlanItemBo.getActualRepaidFee(), repayPlanItemBo.getActualRepaidCharge());
        repayPlanItemBo.setActualRepaidTotalAmount(actualTotalAmount);

        buildUnpaidAmount(repayPlanItemBo);
        return repayPlanItemBo;
    }

    private RepayPlanItemBo buildAccumPlanItem(RepayReconBo accumReconBo, RepayPlanItemBo origRepayPlan) {
        RepayPlanItemBo accumPlanItem = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, accumPlanItem);
        buildAmountItem(accumPlanItem, accumReconBo);
        return accumPlanItem;
    }

    private RepayReconBo buildAccumReconBo(RepayReconBo reconBo, RepayPlanItemBo origRepayPlan) {
        RepayReconBo accumReconBo = new RepayReconBo();
        BeanUtils.copyProperties(reconBo, accumReconBo);
        accumReconBo.setActualRepaidPrincipal(IntegerMathUtil.add(origRepayPlan.getActualRepaidPrincipal(), reconBo.getActualRepaidPrincipal()));
        accumReconBo.setActualRepaidInterest(IntegerMathUtil.add(origRepayPlan.getActualRepaidInterest(), reconBo.getActualRepaidInterest()));
        accumReconBo.setActualRepaidPenalty(IntegerMathUtil.add(origRepayPlan.getActualRepaidPenalty(), reconBo.getActualRepaidPenalty()));
        accumReconBo.setActualRepaidFee(IntegerMathUtil.add(origRepayPlan.getRepaidFee(), reconBo.getActualRepaidFee()));
        accumReconBo.setActualRepaidBreachOverdue(IntegerMathUtil.add(origRepayPlan.getActualRepaidBreachOverdue(), reconBo.getActualRepaidBreachOverdue()));
        accumReconBo.setActualRepaidBreachEarlySettle(IntegerMathUtil.add(origRepayPlan.getActualRepaidBreachEarlySettle(), reconBo.getActualRepaidBreachEarlySettle()));
        accumReconBo.setActualRepaidCharge(IntegerMathUtil.add(origRepayPlan.getActualRepaidCharge(), reconBo.getActualRepaidCharge()));
        int actualTotalAmount = IntegerMathUtil.add(accumReconBo.getActualRepaidPrincipal(), accumReconBo.getActualRepaidPenalty(),
                accumReconBo.getActualRepaidInterest(), accumReconBo.getActualRepaidBreachOverdue(),
                accumReconBo.getActualRepaidBreachEarlySettle(), accumReconBo.getActualRepaidFee(), accumReconBo.getActualRepaidCharge());
        accumReconBo.setTransTotalAmount(actualTotalAmount);
        return accumReconBo;
    }

    @Override
    public boolean support(FundCoreRepayReconContext context, RepayReconBo reconBo) {
        RepayPlanItemBo repayPlanItemBo = context.getOrigRepayPlanMap().get(reconBo.getStageNo());
        return  reconChecker.needAccum(repayPlanItemBo.getAssetId(), repayPlanItemBo.getFund());
    }
}
