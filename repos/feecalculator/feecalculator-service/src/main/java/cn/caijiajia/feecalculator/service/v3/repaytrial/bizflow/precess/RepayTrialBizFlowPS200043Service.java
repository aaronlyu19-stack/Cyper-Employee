package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayOutputBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 响应组装-sparkling策略化
 * 对应bizflow-P00003
 */
@Service("PS200043")
@Slf4j
public class RepayTrialBizFlowPS200043Service extends BaseBillRepayTrialBizFlowProcess {

    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private RepaySparkingValidationService repaySparkingValidationService;

    @Autowired
    private RepaySparkingService repaySparkingService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();

        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_SPARKLING_TIME_CONSUME, "账单制", stTim);

        Map<String, List<StagePlanInfoBo>> deductRepayPlan = repaySparkingService.processRepayOutputBo(
                repayBizFlowContext.getLogId(),
            repayBizFlowContext.getRepaymentTrialBo().getOrderList(), repayBizFlowContext.getRepayOutputBo());
        repayBizFlowContext.setDeductRepayPlan(deductRepayPlan);

        //sparkling校验开关
        try {
            repaySparkingValidationService.validateSparking(repayBizFlowContext.getLogId(),repayBizFlowContext.getRepayOutputBo(),deductRepayPlan,repayBizFlowContext.getRepayInputBo().getTrialDeducts());
        } catch (Exception e) {
            if(configs.getSparklingConfigs().isRepayBillSparkingFlag()) {
                throw new CjjServerException(ErrorCode.SPARKING_DEFAULT_ERR.getCode(),e.getMessage());
            }
        }

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "PS200043-sparkl响应组装", stTim);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "PS200043-sparkl响应组装";
    }

    @Override
    protected void initFacts(ProcessContext<BillRepayBizFlowContext> processContext, BillRepayBizFlowContext repayBizFlowContext) {
        super.initFacts(processContext, repayBizFlowContext);
        JSONObject repay = JSONObject.parseObject(processContext.getFacts().get("OUTPUT").toString()).getJSONObject("REPAY");
        RepayOutputBo outputBo = JSONObject.parseObject(repay.toJSONString(),RepayOutputBo.class);
        // 日期字段处理，HEngine中无空值，无日期值时会返回 0000-00-00 00:00:01
        outputBo.getOrderInfo().forEach(e-> e.setSettleFeeDate(DateUtil.hEngineDate(e.getSettleFeeDate())));
        repayBizFlowContext.setRepayOutputBo(outputBo);

        List<String> errLog = outputBo.getErrLog();
        if (CollectionUtils.isNotEmpty(errLog)) {
            errLog.forEach(e-> logMonitorService.logMonitor(LogMonitorKeyEnum.STRATEGY_ERROR_LOG, e));
        }
    }
}
