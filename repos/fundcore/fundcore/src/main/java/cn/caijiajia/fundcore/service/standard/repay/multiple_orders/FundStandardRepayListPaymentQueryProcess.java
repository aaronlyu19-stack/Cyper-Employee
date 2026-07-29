package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.payment.PaymentService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.TransLogResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 多订单payment扣款结果查询
 *
 * @author 黄士民
 * @date 2024/10/22 14:51
 */
@Service
public class FundStandardRepayListPaymentQueryProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private PaymentService paymentService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        TransLogResp transLogResp = paymentService.searchLogV2(repayListTransBo.getBizSerial(), repayListTransBo.getBank());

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
        repayListTransBo.setRepayResult(RepayResult.builder().status(status)
                .repayAmount(transLogResp.getAmount())
                .retMsg(transLogResp.getMessage()).build());
        repayListTransBo.setPaymentResult(transLogResp);
        Optional.ofNullable(transLogResp.getAmount()).ifPresent(amount ->  repayListTransBo.setAmount(amount.intValue()));
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
