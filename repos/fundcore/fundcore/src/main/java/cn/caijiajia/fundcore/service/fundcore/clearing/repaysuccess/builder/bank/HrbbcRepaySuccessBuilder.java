package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.*;

/**
 * @author MJC
 * @create 2021/12/23
 * @desc 哈银还款成功处理类
 **/
@Slf4j
@Service
public class HrbbcRepaySuccessBuilder extends CommonRepaySuccessBuilder {


    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.HRBBCF.name().equals(stageOrder.getFund());
    }

    @Override
    protected void buildRepayUpdate(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        StageOrder stageOrder = buildItemBo.getStageOrder();
        boolean isOnline = buildItemBo.isOnline();
        List<Integer> stageList = buildItemBo.getRStageList();
        Map<Integer, StagePlan> stagePlanMap = buildItemBo.getStagePlanMap();
        StagePlan stagePlan = stagePlanMap.get(assetPlan.getStageNo());
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        RepayResult repayResult = repayTransBo == null ? new RepayResult() : repayTransBo.getRepayResult();

        boolean buyback = repayTransBo.getResultMap().containsKey(RepayCheckEnum.BUY_BACK.name());

        itemBo.setOrderId(stageOrder.getId().longValue());
        itemBo.setStageOrderNo(stageOrder.getStageOrderNo());
        itemBo.setStagePlanNo(stagePlan.getStagePlanNo());
        itemBo.setHbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        itemBo.setFundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        itemBo.setHbRepaidTime(stagePlan.getHbRepaidTime());
        itemBo.setFundRepaidTime(repayResult.getRepayTime());
        itemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        itemBo.setReconState(stagePlan.getReconState());

        if (!CollectionUtils.isEmpty(stageList) && stageList.contains(assetPlan.getStageNo())) {
            Integer lastStage = Optional.ofNullable(buildItemBo.getRStageList() == null ? null : Collections.max(buildItemBo.getRStageList())).orElse(itemBo.getStageNo());
            itemBo.setRepayMode(Optional.ofNullable(itemBo.getRepayMode()).orElse(isOnline ? RepayModeEnum.ONLINE.name() : RepayModeEnum.OFFLINE.name()));
            itemBo.setAheadStatus(checkEarlyRepay(stageOrder, stagePlanMap.get(lastStage), itemBo));
            String extraComponent = buildExtraComponent(itemBo, stagePlan, buildItemBo);
            ClearingExtraComponentBo clearingExtraComponentBo = JSON.toJavaObject(JSONObject.parseObject(extraComponent), ClearingExtraComponentBo.class);
            clearingExtraComponentBo.setPreActualLabel(buyback ? ClearingRepayLabelEnum.BUYBACK.getCode() : null);
            itemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
        }
    }

}
