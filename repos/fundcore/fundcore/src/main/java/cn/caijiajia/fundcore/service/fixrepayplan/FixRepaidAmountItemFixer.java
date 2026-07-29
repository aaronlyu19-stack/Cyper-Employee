package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingSparklingRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingSparklingRepayPlanHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.Optional;

/**
 * @desc ：还款还款计划
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRepaidAmountItemFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ClearingSparklingRepayPlanHandler clearingSparklingRepayPlanHandler;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {

        CommFixRepayPlanReq bizData = context.getBizData();
        String stageOrderNo = bizData.getStageOrderNo();
        int stageNo = Integer.parseInt(bizData.getStageNo());
        String lockKey = ClearingCommonHelper.lockKey(bizData.getBank(), stageOrderNo);
        try {
            distributedLock.lock(lockKey);
            RepayPlanItemBo itemBo = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
            if (itemBo == null) {
                log.warn("FixRestoreRepayPlanFixer,查询失败，bizData:{}", JSONObject.toJSONString(bizData));
                return;
            }
            changeRepaidAmount(itemBo);
        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        } finally {
            distributedLock.unlock(lockKey);
        }

    }


    private void changeRepaidAmount(RepayPlanItemBo fixRepayPlanBo) {
        SparklingRepayPlanDto repayPlanDto = new SparklingRepayPlanDto();
        repayPlanDto.setBank(fixRepayPlanBo.getFund());
        repayPlanDto.setAssetId(fixRepayPlanBo.getAssetId());
        repayPlanDto.setDueLabel(Optional.ofNullable(fixRepayPlanBo.getActualLabel()).orElse(ClearingRepayLabelEnum.BENEFIT.getCode()));
        repayPlanDto.setStageOrderNo(fixRepayPlanBo.getStageOrderNo());
        SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo amountItemBo = new SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo();
        amountItemBo.setStageNo(fixRepayPlanBo.getStageNo());
        amountItemBo.setPrincipal(fixRepayPlanBo.getActualRepaidPrincipal());
        amountItemBo.setInterest(fixRepayPlanBo.getActualRepaidInterest());
        amountItemBo.setPenalty(fixRepayPlanBo.getActualRepaidPenalty());
        amountItemBo.setBreachOverdue(fixRepayPlanBo.getActualRepaidBreachOverdue());
        amountItemBo.setBreachEarlySettle(fixRepayPlanBo.getActualRepaidBreachEarlySettle());
        amountItemBo.setFee(fixRepayPlanBo.getActualRepaidFee());
        amountItemBo.setCharge(fixRepayPlanBo.getActualRepaidCharge());
        amountItemBo.setRepaidDate(Optional.ofNullable(fixRepayPlanBo.getLastActualRepaidDate()).orElse(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD)));
        repayPlanDto.setAmountItemBos(Arrays.asList(amountItemBo));
        clearingSparklingRepayPlanHandler.handle(ClearingSparklingRepayPlanContext.builder().repayPlanDto(repayPlanDto).build());
    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_REPAID_AMOUNT_ITEM.equals(context.getFixRepayPlanScene());
    }
}
