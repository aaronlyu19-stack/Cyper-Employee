package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 信托处理二清还款成功构建者
 **/
@Slf4j
@Service
public class ZrTrustRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return Arrays.asList(BankEnum.ZRTRUST.name()).contains(stageOrder.getFund());
    }

    @Override
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        Map<Integer, RepayPlanItemBo> currRepayMap = buildItemBo.getOriRepayPlanItemMap();
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(currRepayMap.get(assetPlan.getStageNo()), itemBo);

        // 构建还款成功引起的数据变更
        buildRepayUpdate(itemBo, assetPlan, buildItemBo);

        // 构建金额项（应还、未还、实还等）
        RepayPlanItemBo repayPlanItemBo = currRepayMap.get(assetPlan.getStageNo());
        buildDueAmount(itemBo, assetPlan);
        buildUnpaidAmount(itemBo, repayPlanItemBo);
        return itemBo;
    }

    /**
     * 构建应还成分
     *
     * @param itemBo
     * @param assetPlan
     */
    @Override
    protected void buildDueAmount(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        // 应还违约金（提前结清）
        itemBo.setDueBreachEarlySettle(Optional.ofNullable(assetPlan.getBreachEarlySettle()).orElse(0));
        // 总费用
        int dueTotalAmount = IntegerMathUtil.minus(
                IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(), itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest())
                , itemBo.getDueReduAmount());
        itemBo.setDueTotalAmount(dueTotalAmount);
    }

    @Override
    protected void setShuheAmount(ClearingExtraComponentBo clearingExtraComponentBo, RepayTransBo repayTransBo, RepayPlanItemBo itemBo) {

    }
}
