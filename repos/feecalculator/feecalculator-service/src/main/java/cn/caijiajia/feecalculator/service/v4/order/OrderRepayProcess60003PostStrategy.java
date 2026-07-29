package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayOutputBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingValidationService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;


/**
 * desc:策略调用前置处理
 *
 * @author 1+7
 * @date 2024/4/7 2:01 PM
 */
@Component("order60003PostStrategy")
@Slf4j
public class OrderRepayProcess60003PostStrategy extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {
    @Autowired
    private RepaySparkingService repaySparkingService;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private RepaySparkingValidationService repaySparkingValidationService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 contextV4) {
        // hengine执行耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_SPARKLING_TIME_CONSUME, "订单制", contextV4.getSparklingStartTime());
        RepayOutputBo outputBo = repaySparkingService.getRepayOutputBo(contextV4ProcessContext.getFacts());
        List<String> errLog = outputBo.getErrLog();
        if (CollectionUtils.isNotEmpty(errLog)) {
            errLog.forEach(e -> logMonitorService.logMonitor(LogMonitorKeyEnum.STRATEGY_ERROR_LOG, e));
        }
        Map<String, List<StagePlanInfoBo>> deductRepayPlan = repaySparkingService.processRepayOutputBo(contextV4.getBizSerial(), contextV4.getThisRepayOrders(), outputBo);
        // 响应结果还款场景赋值
        deductRepayPlan.values().forEach(e -> e.forEach(stagePlanInfoBo -> stagePlanInfoBo.setRepayScene(contextV4.getThisRepaySceneEnum())));
        contextV4.setDeductRepayPlan(deductRepayPlan);

        //sparkling校验开关
        try {
            repaySparkingValidationService.validateSparking(contextV4.getBizSerial(),outputBo,deductRepayPlan,contextV4.getTrialDeducts());
        } catch (Exception e) {
            if (configs.getSparklingConfigs().isRepayBillSparkingFlag()) {
                throw new CjjServerException(ErrorCode.SPARKING_DEFAULT_ERR.getCode(), e.getMessage());
            }
        }
        //bizflow耗时监控
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_60003_POST_STRATEGY.getDesc();
    }
}
