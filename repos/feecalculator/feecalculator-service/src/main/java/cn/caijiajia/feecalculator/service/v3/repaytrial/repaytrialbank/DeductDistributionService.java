package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;

import java.util.List;

/**
 * <pre>
 * 余额成分分配
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
public interface DeductDistributionService {

    IncomeOrderTrialFeign getIncomeAdjustAmountInfoMap(OrderBo orderBo, TrialDeductBo trialDeductBo, List<ComponentsEnum> repayComponents, List<ComponentsEnum> notRepayComponents);

    String getRepayTrialType();

}
