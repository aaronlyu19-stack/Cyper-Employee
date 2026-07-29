package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.bo.RepayTrialConfigs;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 14:39
 */
@Slf4j
@Service("P010010")
public class RepaymentTrialBizFlowP010010Service extends AbstractRepayBizFlowService {

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        convertTrailReq(repayContext);
        repayContext.getRepayTrialOrders().forEach(repayTrialOrder -> {
            PreRepaymentTrialConfigs orderConfig = repayContext.getPreRepaymentTrialConfigsMap().get(repayTrialOrder.getOrderNo());
            if(orderConfig.getProductConfigs() != null){
                RepayTrialConfigs repayTrialConfigs = BeanCopyUtil.depthCopy(orderConfig.getProductConfigs(), RepayTrialConfigs.class);
                repayTrialOrder.setRepayTrialConfigs(repayTrialConfigs);
            }

            RepayTrialConfigsV2 repayTrialConfigsV2 = orderConfig.getRepayTrialConfigsV2();
            if(repayTrialConfigsV2 != null){
                repayTrialOrder.setCapitalIrr(repayTrialConfigsV2.getCapitalIrr());
                repayTrialOrder.setEarlySettleFeeRule(repayTrialConfigsV2.getEarlySettleFeeRule());
                repayTrialOrder.setHighestIrr(repayTrialConfigsV2.getHighestIrr());
                repayTrialOrder.setEarlySettleJudgeType(repayTrialConfigsV2.getEarlySettleJudgeTypeEnum());
                repayTrialOrder.getRepayTrialConfigs().setAllowCouponComponents(repayTrialConfigsV2.getAllowCouponComponents());
            }

            RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = orderConfig.getBankEarlySettleInfo();
            if(bankEarlySettleInfo != null){
                repayTrialOrder.setBankEarlySettleInfo(bankEarlySettleInfo);
            }
        });
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010010;
    }
}
