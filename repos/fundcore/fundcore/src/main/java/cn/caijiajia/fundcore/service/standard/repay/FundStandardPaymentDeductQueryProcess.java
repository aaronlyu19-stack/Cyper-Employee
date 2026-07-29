package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.TransLogResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * payment扣款查询
 *
 * @author liuchenglong
 * @date 2023/12/08/11:07
 */
@Slf4j
@Service
public class FundStandardPaymentDeductQueryProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private PaymentService paymentService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        String bizSerial = repayTransBo.getBizSerial();
        try {
            TransLogResp transLogResp = paymentService.searchLogV2(bizSerial, repayTransBo.getBank());

            if (transLogResp == null) {
                return createPausedProcessResult("payment result is empty");
            }

            String result = transLogResp.getResult();
            if (!Objects.equals(result, TransResultStatus.SUCCESS.name())
                    && !Objects.equals(result, TransResultStatus.FAILED.name())) {
                return createPausedProcessResult("No terminal payment result");
            }
            StatusEnum status = Objects.equals(result, TransResultStatus.FAILED.name())
                    ? StatusEnum.FAIL : StatusEnum.SUCCESS;
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, status);
            repayTransBo.setPaymentResult(transLogResp);
            repayTransBo.setAmount(getAmount(repayTransBo));
            // 设置渠道流水号
            repayTransBo.setThidPartSerial(transLogResp.getThirdPartySerial());
            repayTransBo.setMerchTransSerial(transLogResp.getMerchTransSerial());
            repayTransBo.setRepayResult(RepayResult.builder().status(status)
                    .repayAmount(repayTransBo.getAmount().longValue())
                    .repayTime(getRepayTime(transLogResp))
                    .retMsg(transLogResp.getMessage()).build());
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("payment扣款查询异常,bizSerial={}", bizSerial, e);
            return createPausedProcessResult("Failed to check payment result");
        }
    }

    /**
     * 获取扣款时间
     * @param transLogResp payment扣款结果
     * @return date
     */
    private Date getRepayTime(TransLogResp transLogResp) {
        return Optional.ofNullable(transLogResp).map(TransLogResp::getExtend)
                .filter(extend -> extend.containsKey("transChannelFinalTime") && extend.get("transChannelFinalTime") != null)
                .map(extend -> new Date((Long) extend.get("transChannelFinalTime")))
                .orElse(new Date());
    }


    private Integer getAmount(RepayTransBo repayTransBo) {
        return Optional.ofNullable(repayTransBo.getDeductAmount())
                .map(BigDecimal::intValue)
                .orElse(repayTransBo.getRepayReq().getRepayTotal());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
