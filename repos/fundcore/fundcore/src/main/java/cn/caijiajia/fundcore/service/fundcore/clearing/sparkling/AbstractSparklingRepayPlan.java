package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingLogService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author MJC
 * @create 2021/8/30 
 * @desc 抽象辅助类
 **/
public abstract class AbstractSparklingRepayPlan {

    @Autowired
    protected ClearingLogService clearingLogService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StageOrderService stageOrderService;


    protected List<RepayPlanItemBo> listRepayPlan(String stageOrderNo, String bank) {
        List<RepayPlanItemBo> repayPlanItemBoList = repayPlanService.listRepayPlan(stageOrderNo,bank);
        return repayPlanItemBoList;
    }

    protected StageOrder getStageOrder(String stageOrderNo) {
        return stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
    }
}
