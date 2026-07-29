package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.impl;

import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.methord.BizFlowEarlySettleTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author zhangxin
 * @date 2020-12-07 16:50
 */
@Service
public class BizFlowEarlySettleTrialByFullImpl implements BizFlowEarlySettleTrialService {

    @Override
    public void earlySettleTrial(boolean isBill, Date repayDate, OrderInfoBo orderBo) {
        BankEarlySettleInfo bankEarlySettleInfo = orderBo.getRepayTrialOrderConfigs().getBankEarlySettleInfo();
        if(bankEarlySettleInfo != null) {
            //资方收取的利息
            int bankChargeFee = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);
            distributeFeeNotReduce(bankChargeFee, orderBo.getRepayStagePlanList());
        }
    }
}
