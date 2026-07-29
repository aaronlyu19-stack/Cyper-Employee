package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.sunline.common.enums.Indicator;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.enums.SuccessType;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.cls.base.facility.logmonitor.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 支付结果同步 还款计划校验
 *
 * @author wangtaotao
 */
public class TFBPPSynScheduleListCheckFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LogMonitorUtils logMonitorUtils;

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Override
    public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
        PushReq req = context.getReqInfo();
        PushResp resp = context.getRespInfo();
        List<ScheduleReq> scheduleList = req.getScheduleList();

        try {
            // 放款成功时校验
            if (StringUtils.isNotBlank(req.getRespCode()) && RespCode.isSuccess(req.getRespCode())) {
                if (CollectionUtils.isEmpty(scheduleList)) {
                    RespCode.E_001.exception("还款计划不能为空");
                }
                // 校验优惠金额
                scheduleList.forEach(this::checkCoupAmt);
                if (isSwitchOn()) {
                    // 还款计划非负校验
                    scheduleList.forEach(this::checkNegative);
                }
                // AMC标识校验
                if (req.getLoanConfigs() != null && req.getLoanConfigs().getLendConfigs() != null) {
                    if ((Indicator.Y == req.getWhetherAmc()) != req.getLoanConfigs().getLendConfigs().isAmcFeeMode()) {
                        RespCode.E_001.exception("AMC标识异常");
                    }
                }
                if (req.getFundCostIntRate() != null && req.getFundCostIntRate().compareTo(BigDecimal.ONE) > 0) {
                    RespCode.E_001.exception(String.format("保费切线字段异常，%s", req.getFundCostIntRate()));
                }
            }
        } catch (ProcessException e) {
            logger.error(String.format("流水号%s:放款失败,%s", req.getOrderId(), e.getMessage()), e);
            resp.setRespCode(e.getErrorCode());
            resp.setRespDesc(e.getMessage());
            resp.setSuccessInd(SuccessType.N);
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }

        return ExecuteStatus.CONTINUE;
    }

    private void checkCoupAmt(ScheduleReq scheduleReq) {
        if (lessThanZero(scheduleReq.getCoupPrin())
                || lessThanZero(scheduleReq.getCoupInt())
                || lessThanZero(scheduleReq.getCoupGuarFee())
                || lessThanZero(scheduleReq.getCoupAmcFee())
                || lessThanZero(scheduleReq.getCoupAmt())) {
            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_COUPON_AMT_ERROR, "优惠金额不能小于0");
            RespCode.E_001.exception("优惠金额不能小于0");
        }
    }

    private static boolean lessThanZero(BigDecimal value) {
        if (value == null) {
            return false;
        }
        return value.compareTo(BigDecimal.ZERO) < 0;
    }


    private void checkOrigAmt(ScheduleReq scheduleReq) {
        if (lessThanZero(scheduleReq.getOrigSchdPrin())
                || lessThanZero(scheduleReq.getOrigSchdInt())
                || lessThanZero(scheduleReq.getOrigSchdGuarFee())
                || lessThanZero(scheduleReq.getOrigSchdAmcFee())
                || lessThanZero(scheduleReq.getOrigSchdAmt())) {
            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_ORIG_SCHEDULE_AMT_ERROR, "原始应还金额不能小于0");
            RespCode.E_001.exception("原始应还金额不能小于0");
        }
    }

    private void checkSchdAmt(ScheduleReq scheduleReq) {
        if (lessThanZero(scheduleReq.getSchdPrin())
                || lessThanZero(scheduleReq.getSchdInt())
                || lessThanZero(scheduleReq.getSchdGuaranteeFee())
                || lessThanZero(scheduleReq.getSchdAmcFee())
                || lessThanZero(scheduleReq.getSchdAmt())) {
            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_SCHEDULE_AMT_ERROR, "应还金额不能小于0");
            RespCode.E_001.exception("应还金额不能小于0");
        }
    }

    private void checkSchdTotalAmt(ScheduleReq scheduleReq) {
        if (lessThanZero(scheduleReq.getSchdTotalPrin())
                || lessThanZero(scheduleReq.getSchdTotalInt())
                || lessThanZero(scheduleReq.getSchdTotalGuarFee())
                || lessThanZero(scheduleReq.getSchdTotalAmcFee())
                || lessThanZero(scheduleReq.getSchdTotalPreFee())
                || lessThanZero(scheduleReq.getSchdTotalLateFee())
                || lessThanZero(scheduleReq.getSchdTotalPen())
                || lessThanZero(scheduleReq.getSchdTotalComp())) {
            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_SCHEDULE_TOTAL_AMT_ERROR, "应还总金额不能小于0");
            RespCode.E_001.exception("应还总金额不能小于0");
        }
    }

    private void checkUnpaidAmt(ScheduleReq scheduleReq) {
        if (lessThanZero(scheduleReq.getUnpaidPrin())
                || lessThanZero(scheduleReq.getUnpaidInt())
                || lessThanZero(scheduleReq.getUnpaidGuarFee())
                || lessThanZero(scheduleReq.getUnpaidAmcFee())
                || lessThanZero(scheduleReq.getUnpaidPen())
                || lessThanZero(scheduleReq.getUnpaidComp())
                || lessThanZero(scheduleReq.getUnpaidLateFee())
                || lessThanZero(scheduleReq.getUnpaidPreFee())) {
            logMonitorUtils.logMonitor(LogMonitorKey.LOAN_UNPAID_AMT_ERROR, "未还金额不能小于0");
            RespCode.E_001.exception("未还总金额不能小于0");
        }
    }

    private void checkNegative(ScheduleReq schedule) {
        // 校验原始金额
        this.checkOrigAmt(schedule);
        // 校验应还金额
        this.checkSchdAmt(schedule);
        // 校验应还总金额
        this.checkSchdTotalAmt(schedule);
        // 校验未还金额
        this.checkUnpaidAmt(schedule);
    }

    private boolean isSwitchOn() {
        boolean isSwitchOn = false;
        if (Objects.nonNull(loanCoreAppConfig.getWithdrawConfig())){
            isSwitchOn = loanCoreAppConfig.getWithdrawConfig().isCheckNegativeSwitch();
        }
        return isSwitchOn;
    }

}
