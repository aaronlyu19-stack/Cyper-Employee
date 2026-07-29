package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 修复还款计划
 */
@Slf4j
@Service
public class FixRepayPlanService {


    @Autowired
    private RepayPlanFixerFactory repayPlanFixerFactory;

    /**
     * 通用还款计划修复
     * @param commFixRepayPlanReq
     */
    public void commonFixRepayPlan(CommFixRepayPlanReq commFixRepayPlanReq) {

        FixRepayPlanContext context = new FixRepayPlanContext();
        BeanUtils.copyProperties(commFixRepayPlanReq, context);
        context.setBizData(commFixRepayPlanReq);
        context.setFixRepayPlanScene(FixRepayPlanScene.valueOf(commFixRepayPlanReq.getScene()));
        repayPlanFixerFactory.findFixer(context).fix(context);

    }
}
