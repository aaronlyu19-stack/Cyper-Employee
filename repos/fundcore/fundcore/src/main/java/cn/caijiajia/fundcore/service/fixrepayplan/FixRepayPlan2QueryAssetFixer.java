package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingPlanAmountItemContext;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.fix.ClearingUpdatePlanByFundPlanHandler;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @desc ：修复还款渠道
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRepayPlan2QueryAssetFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private ClearingUpdatePlanByFundPlanHandler clearingPlanAmountItemHandler;


    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        try {
            CommFixRepayPlanReq bizData = context.getBizData();
            ClearingPlanAmountItemContext itemContext = ClearingPlanAmountItemContext.builder()
                    .bank(bizData.getBank())
                    .orderNo(bizData.getStageOrderNo())
                    .stageNoList((!checkStageNo(bizData)) ? null : Lists.newArrayList(Integer.parseInt(bizData.getStageNo())))
                    .build();
            clearingPlanAmountItemHandler.handle(itemContext);
        } catch (Exception e) {
            log.warn("FixBenefitRepayPlanFixer异常,{}", JSONObject.toJSONString(context), e);
        }

    }

    private boolean checkStageNo(CommFixRepayPlanReq bizData) {
        try {
            boolean blank = StringUtils.isBlank(bizData.getStageNo());
            if (blank) {
                return false;
            }
            int stageNo = Integer.parseInt(bizData.getStageNo());
            return stageNo > 0;
        } catch (Exception e) {
            log.warn("未获取到期数,{}", JSONObject.toJSONString(bizData), e);

        }
        return false;

    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_PLAN_2_QUERY_ASSET.equals(context.getFixRepayPlanScene());
    }
}
