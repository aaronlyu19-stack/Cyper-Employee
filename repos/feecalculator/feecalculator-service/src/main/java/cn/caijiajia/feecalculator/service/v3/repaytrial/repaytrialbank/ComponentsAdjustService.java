package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 余额调整计算
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
public interface ComponentsAdjustService {

    OrderBo doComponentsAdjust(OrderBo orderBo, int repayAmount, Date repayDate, boolean isBill, List<String> earlySettleOrderNo);

    String getRepayTrialType();

}
