package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.enums.clearing.ClearType;

public interface ISparklingRepayPlanService {

    /**
     * 设置的当前结算类型
     * @return
     */
    ClearType getType();

    /**
     * 存储sparkling还款计划
     * @param dto
     */
    void saveRepayPlan(SparklingRepayPlanDto dto);

}
