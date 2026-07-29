package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/12/23
 * @desc 哈银还款成功处理类
 **/
@Slf4j
@Service
public class SettlementRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return supportInterfaceSettlement(stageOrder);
    }

    @Override
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {

        RepayPlanItemBo repayPlanItemBo = super.buildItem(assetPlan, buildItemBo);
        boolean haveActualAmount = Optional.ofNullable(repayPlanItemBo.getActualRepaidTotalAmount()).orElse(0) > 0;
        repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(assetPlan.getRepaySuccessDate()));
        if (haveActualAmount && repayPlanItemBo.getFundRepaidTime() != null) {
            repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
            repayPlanItemBo.setActualLabel(Optional.ofNullable(repayPlanItemBo.getActualLabel()).orElse(ClearingRepayLabelEnum.BENEFIT.getCode()));
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
            if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
                clearingExtraComponentBo.setDeductChannel(repayPlanItemBo.getFund());
                repayPlanItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
            }
        }
        return repayPlanItemBo;
    }

    @Override
    protected void buildRepayUpdate(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {

        super.buildRepayUpdate(itemBo, assetPlan, buildItemBo);
        if (!CollectionUtils.isEmpty(assetPlan.getRealComponents()) && itemBo.getFundRepaidTime() == null) {
            Integer actualAmount = assetPlan.getRealComponents().stream().map(v -> checkOrDefault(v.getAmount())).reduce(Integer::sum).orElse(0);
            if (actualAmount > 0) {
                itemBo.setFundRepaidTime(Optional.ofNullable(assetPlan.getRepaySuccessDate()).orElse(new Date()));
            }
        }
    }

    /**
     * 检查还款计划并根据某些条件重置对应的指标
     *
     * @param repayPlanItemBo
     * @param buildItemBo
     * @param origRepayPlanItemBo
     */
    @Override
    protected void checkAndResetItemBo(RepayPlanItemBo repayPlanItemBo, RepayPlanItemBo origRepayPlanItemBo, BuildItemBo buildItemBo) {
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        RepayResult repayResult = repayTransBo == null ? new RepayResult() : Optional.ofNullable(repayTransBo.getRepayResult()).orElse(new RepayResult());
        if (checkOrDefault(origRepayPlanItemBo.getActualRepaidTotalAmount()) < checkOrDefault(repayPlanItemBo.getActualRepaidTotalAmount()) && repayResult.getRepayTime() == null) {
            repayPlanItemBo.setFundRepaidTime(new Date());
        }
        repayPlanItemBo.setFundStatus(setFundStatus(repayPlanItemBo));
        repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
    }

    private static Byte setFundStatus(RepayPlanItemBo itemBo) {
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == itemBo.getFundStatus()) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        if (itemBo.getUnpaidTotalAmount().equals(itemBo.getDueTotalAmount()) || itemBo.getFundRepaidTime() == null) {
            return ClearingRepayPlanStatusEnum.NOT_REPAY.getCode();
        }
        if (itemBo.getUnpaidTotalAmount().intValue() == 0) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
        }
        return ClearingRepayPlanStatusEnum.PART_REPAY.getCode();
    }

}
