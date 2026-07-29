package cn.caijiajia.repayengine.service.route.decisionroute.repaychannel;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REUtils;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Map;

import static cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils.*;

/**
 * 本地扣款决策路由
 *
 * @author liMingLiang
 * @date 2021/1/5
 */
public class LocalRepayChannelRoute {

    private LocalRepayChannelRoute() {
    }

    public static RepayChannelStrategyResp route(Map<String, Object> routeFacts, RepayEngineLocalRepayChannelDecisionConfig repayEngineLocalRepayChannelDecisionConfig) {
        BankEnum assetBank = BankEnum.valueOf(toStr(parseFact(routeFacts.get(RouteFactConstants.ASSET_BANK))));
        String assetId = toStr(parseFact(routeFacts.get(RouteFactConstants.ASSET_ID)));
        PayType payType = PayType.valueOf(toStr(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE))));
        Boolean planAllPayOff = toBoolean(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY)));
        Boolean downAmountForStagePlan = toBoolean(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS)));
        Boolean anyBgStagePlanListPayOff = toBoolean(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF)));
        Boolean overdueLimit = toBoolean(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS)));
        Boolean inDarkTime = toBoolean(parseFact(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME)));

        if (!RepayEngineLocalRepayChannelDecisionConfig.useLocalRoute(assetBank, assetId, repayEngineLocalRepayChannelDecisionConfig)) {
            return null;
        }
        if (payType != PayType.DEBIT_CARD && payType != PayType.ALIPAY_SDK && payType != PayType.ALIPAY_API) {
            return repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp();
        }
        if(assetId.endsWith("FDB")){//反担保资金包特殊逻辑，时间问题，目前只有FOCUS_LOAN_ZHX_FDB会进到此逻辑，后续如新增需关注此处。
            //资方已结清，全部SHUHE_BK兜底扣
            if(BooleanUtils.isTrue(anyBgStagePlanListPayOff)){
                return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp(), CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK);//shuhez兜底
            }
            //资方未结清，原逻辑，三方分账OR兜底方_BK扣款
            if (BooleanUtils.isTrue(planAllPayOff) &&
                    BooleanUtils.isNotTrue(downAmountForStagePlan) &&
                    BooleanUtils.isNotTrue(overdueLimit) &&
                    BooleanUtils.isNotTrue(inDarkTime)) {
                /****************小店帮捉急需要，需要小贷+担保支持支付宝，兼容逻辑，默认不分账，后续此逻辑可删除********************/
                if (payType == PayType.ALIPAY_SDK || payType == PayType.ALIPAY_API) {
                    return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp(),
                            REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR))));//兜底方-兜底
                }
                /************************************/
                return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getNormalStrategyResp(),assetId);//三方分账
            }
            return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp(),
                    REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR))));//兜底方-兜底
        }
        if (BooleanUtils.isTrue(planAllPayOff) &&
                BooleanUtils.isNotTrue(downAmountForStagePlan) &&
                BooleanUtils.isNotTrue(anyBgStagePlanListPayOff) &&
                BooleanUtils.isNotTrue(overdueLimit) &&
                BooleanUtils.isNotTrue(inDarkTime)) {
            /****************小店帮捉急需要，需要小贷+担保支持支付宝，兼容逻辑，默认不分账，后续此逻辑可删除********************/
            if (payType == PayType.ALIPAY_SDK || payType == PayType.ALIPAY_API) {
                return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp(),
                        REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR))));//兜底方-兜底
            }
            /************************************/
            return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getNormalStrategyResp(),assetId);
        }
        return rebuildStrategyResp(repayEngineLocalRepayChannelDecisionConfig.getBkStrategyResp(),
                REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR))));
    }

    public static RepayChannelStrategyResp rebuildStrategyResp(RepayChannelStrategyResp strategyResp, String bizCode) {
        strategyResp.getRepayComponentInfoMap().forEach((k,v) -> {
            v.setBizCode(bizCode);
        });
        return strategyResp;
    }
}
