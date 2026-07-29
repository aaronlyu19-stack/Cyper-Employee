package cn.caijiajia.feecalculator.service.v3.methord.impl;

import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author zhangxin
 * @date 2020-12-07 16:50
 */
@Service
public class EarlySettleTrialByFullImpl implements EarlySettleTrialService {

    @Override
    public void earlySettleTrial(boolean isBill, Date repayDate, OrderBo orderBo) {
        BankEarlySettleInfo bankEarlySettleInfo = orderBo.getRepayTrialOrderConfigs().getBankEarlySettleInfo();
        if(bankEarlySettleInfo != null) {
            //资方收取的利息
            int bankChargeFee = ObjectUtils.defaultIfNull(bankEarlySettleInfo.getBankAdjustedComponents().get(ComponentsEnum.FEE), 0);
            distributeFeeNotReduce(bankChargeFee, orderBo.getRepayStagePlanList());
        }
    }
}
