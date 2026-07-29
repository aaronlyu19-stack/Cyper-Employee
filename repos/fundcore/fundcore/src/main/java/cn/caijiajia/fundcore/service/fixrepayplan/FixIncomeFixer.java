package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.dockingmigration.service.MigrationFixIncomeService;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @desc ：修复还款渠道
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixIncomeFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private MigrationFixIncomeService migrationFixIncomeService;


    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        try {
            CommFixRepayPlanReq bizData = context.getBizData();
            String stageOrderNo = bizData.getStageOrderNo();
            String stageNo = bizData.getStageNo();
            migrationFixIncomeService.income(stageOrderNo, Arrays.asList(stageNo),false);
        } catch (Exception e) {
            log.warn("FixBenefitRepayPlanFixer异常,{}", JSONObject.toJSONString(context), e);
        }

    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_INCOME.equals(context.getFixRepayPlanScene());
    }
}
