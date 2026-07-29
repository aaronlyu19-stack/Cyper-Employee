package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;

/**
 *  @desc  ：还款计划修复器
 *  @auth  ：majc 
 *  @date  ：2023/4/17
 **/
public interface IRepayPlanFixer<T> {

    /**
     * 对对账数据进行拼接
     *
     * @return
     */
    void fix(FixRepayPlanContext<T> context);

    /**
     * 获取对应 修复场景类
     *
     * @return
     */
    boolean support(FixRepayPlanContext context);


}
