package cn.caijiajia.fundcore.service.fundcore.batch.snbank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 * @date 2022/05/31/14:16
 */
@Slf4j
@Service
public class SnbankRepairRepaySuccessProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService translogService;

    private static final String PARTNER_BANK_HANDLE_FAIL = "还款资方结果处理失败";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult successResult = repayTransBo.getRepayResult();
            if (successResult == null) {
                log.warn("还款成功结果为空, biz_serial:{}", repayTransBo.getBizSerial());
                return createPausedProcessResult("还款成功结果为空");
            }
            updateActualAmount(processContext, repayTransBo);
            recordRepayLog(processContext, repayTransBo);

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(PARTNER_BANK_HANDLE_FAIL, e);
        }
        return createPausedProcessResult(PARTNER_BANK_HANDLE_FAIL);
    }

    public void recordRepayLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = repayTransBo.getRepayResult();
        TransLog transLog = new TransLog();
        if (result.getStatus() == StatusEnum.SUCCESS) {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        } else {
            transLog.setResult(TransResultStatus.FAILED.toString());
        }
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            result.setRepayWay(repayTransBo.getRepayWay());
            transLog.setRespInfo(JSON.toJSONString(result));
            transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        // 支付流水号
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
        Optional.ofNullable(result.getRepayChannel()).ifPresent(transLog::setDeductChannel);
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        transLog.setMerchDate(merchDate);

        // 设置还款金额
        transLog.setAmount(repayTransBo.getRepayTrialResp().getTrialAmount().intValue());
        translogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
    }

    private void updateActualAmount(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        String stageOrderNo = repayTransBo.getRepayReq().getOrderNo();
        List<Integer> planNoList = repayTransBo.getRepayReq().getStagePlans().stream()
                .map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andStageNoIn(planNoList)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan stagePlan = stagePlanService.getStagePlanByExample(example).get(0);
        Integer amount = repayTransBo.getRepayTrialResp().getTrialAmount().intValue();
        Integer actualAmount = Objects.nonNull(stagePlan.getActualAmount()) ? stagePlan.getActualAmount() + amount : amount;
        TransLog transLog = translogService.getSuccessLogByOrderNoAndStageNoAndTransType(stageOrderNo, stagePlan.getStageNo(), "REPAY");
        StagePlan updatePlan = new StagePlan();
        updatePlan.setId(stagePlan.getId());
        updatePlan.setActualAmount(actualAmount);
        if (transLog != null && transLog.getAmount() != null) {
            Integer repayTotal = transLog.getAmount();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, actualAmount);
            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT,
                    repayTotal == null ? 0 : repayTotal - actualAmount);
            updatePlan.setExtraParam(jsonObject.toJSONString());
        } else {
            log.info("苏宁银行还款修数，查询transLog失败，stageOrderNo:{}, stageNo:{}, transType:{}", stageOrderNo, stagePlan.getStageNo(), "REPAY");
        }
        stagePlanService.updateStagePlanSelective(updatePlan);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
