package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

/**
 * 标准流程-还款v2失败
 *
 * @author liuchenglong
 * @date 2021/12/30 下午2:57
 */
@Slf4j
@Service
public class FundStandardRepayFailV2Process extends AbstractStandardFundFlowControlProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;

    private static final String FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR = "还款失败处理异常";

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.REPAY, FundTransFLowStatusEnum.DONE);
    }


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult result = repayTransBo.getRepayResult();
            if (result.getStatus() != StatusEnum.FAILED) {
                log.warn("FundStandardRepayFailV2Process,{}", JSONObject.toJSONString(processContext));
                return createPausedProcessResult("状态异常");
            }
            TransLog transLog = new TransLog();
            transLog.setResult(TransResultStatus.FAILED.toString());
            // 还款默认内部拒绝，只有在还款查询接口资方返回失败设置了 还款外部拒绝
            transLog.setRejectPhase(StringUtils.isBlank(repayTransBo.getRejectPhase()) ? RejectPhaseEnum.REPAY_FAILED_IN.name() : repayTransBo.getRejectPhase());

            transLog.setRespInfo(JSON.toJSONString(result));
            transLog.setUid(repayTransBo.getUid());
            Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
                transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
            });
            // 支付流水号
            Optional.ofNullable(result.getRepaymentNo()).ifPresent(transLog::setSerialNo);
            Optional.ofNullable(result.getRepayChannel()).ifPresent(transLog::setDeductChannel);
            Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
            transLog.setMerchDate(merchDate);
            // 如果repayTransBo的amount经过前置逻辑处理结果为0的情况下,更新为上游请求结果
            if (Optional.ofNullable(repayTransBo.getAmount()).filter(i -> i == 0).isPresent() && repayTransBo.getRepayReq() != null) {
                repayTransBo.setAmount(repayTransBo.getRepayReq().getRepayTotal());
            }
            // 还款金额,优先拿还款结果里面的金额，资方没有返回或者返回金额为0就拿还款申请的金额
            Integer repayAmount = (result.getRepayAmount() != null && result.getRepayAmount() != 0L) ? Integer.valueOf(result.getRepayAmount().intValue()) : repayTransBo.getAmount();
            Optional.ofNullable(repayAmount).ifPresent(transLog::setAmount);

            transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR, e);
            return createPausedProcessResult(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
