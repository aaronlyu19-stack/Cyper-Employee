package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.ProductConfigs;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 11:29
 */
@Slf4j
@Service("P010003")
public class RepaymentTrialBizFlowP010003Service extends AbstractRepayBizFlowService {

    @Autowired
    private ProductService productService;

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        for (RepayTrialOrderV2 repayTrialOrderV2 : repayContext.getRepayTrialOrderV2s()) {
            PreRepaymentTrialConfigs preRepaymentTrialConfigs = repayContext.getPreRepaymentTrialConfigsMap().get(repayTrialOrderV2.getOrderNo());
            ProductConfigs productConfigs = productService.getProductConfig(repayTrialOrderV2.getProductCd());
            preRepaymentTrialConfigs.setProductConfigs(productConfigs);
        }
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010003;
    }
}
