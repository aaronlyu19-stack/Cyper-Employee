package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;

/**
 * <pre>
 * 构建试算单
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
public interface TrialDeductsService {

    int orderTotalLeftAmount(OrderBo orderBo);

    String getRepayTrialType();

}
