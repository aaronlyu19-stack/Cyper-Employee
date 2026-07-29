package cn.caijiajia.repayengine.service.repaymentbill.util;

import cn.caijiajia.feecalculator.common.constant.RechargeTypeEnum;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/10 16:03
 */
public class RepaymentIncomeBillUtils {

    private RepaymentIncomeBillUtils(){

    }

    public static IncomeBillStatusEnum getIncomeStatus(List<String> rechargeTypeList){
        if(rechargeTypeList.stream().anyMatch(rechargeType -> RechargeTypeEnum.ALL_RECHARGE.name().equals(rechargeType)
                || RechargeTypeEnum.PF_RECHARGE.name().equals(rechargeType))){
            return IncomeBillStatusEnum.INIT;
        }
        return IncomeBillStatusEnum.INCOME_SUCCESS;
    }
}
