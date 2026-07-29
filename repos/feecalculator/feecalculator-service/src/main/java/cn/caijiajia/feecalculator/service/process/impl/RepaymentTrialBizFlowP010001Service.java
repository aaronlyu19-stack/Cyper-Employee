package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.ProductConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/15 14:33
 */
@Service("P010001")
@Slf4j
@Deprecated
public class RepaymentTrialBizFlowP010001Service extends AbstractRepayBizFlowService {

    @Autowired
    private FundCoreService fundCoreService;

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        Map<String, PreRepaymentTrialConfigs> preRepaymentTrialConfigsMap = Maps.newHashMap();

        for (RepayTrialOrderV2 repayTrialOrderV2 : repayContext.getRepayTrialOrderV2s()) {
            PreRepaymentTrialConfigs preRepaymentTrialConfigs;
            if (repayTrialOrderV2.getCalculatorVersion() != null && CalculatorVersionEnum.IRR_AND_APR == repayTrialOrderV2.getCalculatorVersion()) {
                //参数校验
                checkParam(repayTrialOrderV2);

                preRepaymentTrialConfigs = buildConfigsBySettleConfigs(repayTrialOrderV2);
                //若提前结清计算规则为按挡板按日计息，修改订单年化
//                updateAnnualFeeRate(repayTrialOrderV2);
            } else {
                preRepaymentTrialConfigs = buildPreRepaymentTrialConfigs(repayTrialOrderV2);
            }

            preRepaymentTrialConfigs.setBank(repayTrialOrderV2.getBank());
            preRepaymentTrialConfigs.setAssetId(repayTrialOrderV2.getAssetId());

            preRepaymentTrialConfigsMap.put(repayTrialOrderV2.getOrderNo(), preRepaymentTrialConfigs);
        }
        repayContext.setPreRepaymentTrialConfigsMap(preRepaymentTrialConfigsMap);
        return createSuccessProcessResult();
    }

    private PreRepaymentTrialConfigs buildPreRepaymentTrialConfigs(RepayTrialOrderV2 repayTrialOrderV2) {
        PreRepaymentTrialConfigs preRepaymentTrialConfigs = new PreRepaymentTrialConfigs();
        //资金利率
        BigDecimal capitalIrr = fundCoreService.getCapitalIrr(repayTrialOrderV2);

        if (repayTrialOrderV2.getRepayTrialConfig() == null) {
            RepayTrialConfigsV2 repayTrialConfigsV2 = fundCoreService.getRepayTrialConfigs(repayTrialOrderV2.getBank(), repayTrialOrderV2.getAssetId()
                    , repayTrialOrderV2.getFirstInterestDate());
            // 随借随还特殊逻辑，产品维度，不走资金配置中心
            if (RepaymentTrialService.anyRepay(repayTrialOrderV2.getProductCd())) {
                repayTrialConfigsV2.setEarlySettleFeeRule(Constants.ANY_REPAY_EARLY_SETTLE_RULE);
            }
            repayTrialConfigsV2.setCapitalIrr(capitalIrr);
            //查询提前结清计算规则和挡板
            preRepaymentTrialConfigs.setRepayTrialConfigsV2(repayTrialConfigsV2);
        } else {
            repayTrialOrderV2.getRepayTrialConfig().setCapitalIrr(capitalIrr);
            preRepaymentTrialConfigs.setRepayTrialConfigsV2(repayTrialOrderV2.getRepayTrialConfig());
            preRepaymentTrialConfigs.setBankEarlySettleInfo(BeanCopyUtil.depthCopy(repayTrialOrderV2.getRepayTrialConfig().getBankEarlySettleInfo(), RepayTrialOrder.BankEarlySettleInfo.class));
        }
        return preRepaymentTrialConfigs;
    }

    private PreRepaymentTrialConfigs buildConfigsBySettleConfigs(RepayTrialOrderV2 repayTrialOrderV2) {

        SettleConfigs settleConfigs = repayTrialOrderV2.getSettleConfigs();
        //资金利率
        BigDecimal capitalIrr = fundCoreService.getCapitalIrr(repayTrialOrderV2);

        RepayTrialConfigsV2 repayTrialConfigsV2 = new RepayTrialConfigsV2();
        repayTrialConfigsV2.setEarlySettleFeeRule(getEarlySettleFeeRule(settleConfigs.getSettlementCalculationMethod()));
        repayTrialConfigsV2.setHighestIrr(settleConfigs.getConfigCostBaffleRate());
        repayTrialConfigsV2.setEarlySettleJudgeTypeEnum(settleConfigs.getEarlySettleJudgeType());
        repayTrialConfigsV2.setCapitalIrr(capitalIrr);
        repayTrialConfigsV2.setAllowCouponComponents(settleConfigs.getAllowCouponComponents());

        ProductConfigs productConfigs = new ProductConfigs();
        productConfigs.setIncomeOrder(settleConfigs.getIncomeOrder());

        PreRepaymentTrialConfigs preRepaymentTrialConfigs = new PreRepaymentTrialConfigs();
        preRepaymentTrialConfigs.setRepayTrialConfigsV2(repayTrialConfigsV2);
        preRepaymentTrialConfigs.setProductConfigs(productConfigs);
        if(repayTrialOrderV2.getRepayTrialConfig() != null && repayTrialOrderV2.getRepayTrialConfig().getBankEarlySettleInfo() != null){
            preRepaymentTrialConfigs.setBankEarlySettleInfo(BeanCopyUtil.depthCopy(repayTrialOrderV2.getRepayTrialConfig().getBankEarlySettleInfo(), RepayTrialOrder.BankEarlySettleInfo.class));
        }
        return preRepaymentTrialConfigs;
    }

    private void checkParam(RepayTrialOrderV2 repayTrialOrderV2){
        if(repayTrialOrderV2.getSettleConfigs() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "settleConfigs不能为空");
        }

        if(repayTrialOrderV2.getCapitalIrr() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "capitalIrr不能为空");
        }
    }

//    private void updateAnnualFeeRate(RepayTrialOrderV2 repayTrialOrderV2) {
//        SettleConfigs settleConfigs = repayTrialOrderV2.getSettleConfigs();
//        if(settleConfigs.getSettlementCalculationMethod() == SettlementCalculationMethod.DCB) {
//            repayTrialOrderV2.setAnnualFeeRate(settleConfigs.getConfigCostBaffleRate());
//        }
//    }

    private String getEarlySettleFeeRule(SettlementCalculationMethod settlementCalculationMethod) {
        switch (settlementCalculationMethod) {
            case DAY:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_DAY.toString();
            case DCB:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_HIGHEST_IRR.toString();
            case TER:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_APR.toString();
            case ALL:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FULL.toString();
            default:
                return EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FULL.toString();
        }
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010001;
    }
}
