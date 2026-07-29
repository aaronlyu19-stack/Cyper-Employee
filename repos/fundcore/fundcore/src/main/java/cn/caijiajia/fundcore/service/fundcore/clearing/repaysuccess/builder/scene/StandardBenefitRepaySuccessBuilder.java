package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.scene;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/12/23
 * @desc 哈银还款成功处理类
 **/
@Slf4j
@Service
public class StandardBenefitRepaySuccessBuilder extends CommonRepaySuccessBuilder {


    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return clearingCheckHelper.ifStandardBenefitBanks(stageOrder.getFund());
    }

    public String buildExtraComponent(RepayPlanItemBo itemBo, StagePlan stagePlan, BuildItemBo buildItemBo) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        clearingExtraComponentBo.setActualAmount(stagePlan.getActualAmount());
        clearingExtraComponentBo.setHbPreStatus(Optional.ofNullable(clearingExtraComponentBo.getHbPreStatus()).orElse(stagePlan.getHbPreStatus()));
        clearingExtraComponentBo.setDeductChannel(itemBo.getFund());
        Optional.ofNullable(buildItemBo.getRepayTransBo()).ifPresent(v -> {
            RepayReq repayReq = v.getRepayReq();
            clearingExtraComponentBo.setBizSerial(repayReq == null ? null : repayReq.getRepayLiftToken());
        });

        return JSON.toJSONString(clearingExtraComponentBo);
    }

    @Override
    protected void buildRepayUpdate(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        super.buildRepayUpdate(itemBo, assetPlan, buildItemBo);
        itemBo.setFundRepaidTime(Optional.ofNullable(itemBo.getFundRepaidTime()).orElse(assetPlan.getRepaySuccessDate()));
        itemBo.setFundStatus(BankPlanStatusEnum.PAY_OFF.equals(assetPlan.getCurrentStatus())
                ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : itemBo.getFundStatus());
    }


}
