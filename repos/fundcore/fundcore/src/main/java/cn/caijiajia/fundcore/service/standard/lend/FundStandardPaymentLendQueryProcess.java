package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 标准化payment放款查询
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardPaymentLendQueryProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();


        if (StringUtils.isNotBlank(redisSerivce.get(lendTransBo.getCreditAndLendPausedRedisKey()))) {
            return createPausedProcessResult("Please wait a moment and lend check again");
        }

        SearchLogForm searchForm = new SearchLogForm();
        searchForm.setBizSerial(lendTransBo.getBizSerial());
        searchForm.setEntityTypeEnum(EntityTypeEnum.SH);
        TransLogResp paymentQueryResp = paymentFeignClient.searchLogV2(searchForm);
        if (paymentQueryResp == null) {
            return createPausedProcessResult("payment没有返回结果");
        }
        String paymentResult = paymentQueryResp.getResult();
        if (TransResultStatus.NOT_FOUND.toString().equals(paymentResult)) {
            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
            if (isOverTimeLimit) {
                log.info("用户{}的放款订单{}多次查询仍未查询到，设置为失败", lendForm.getUid(), lendForm.getStageOrderNo());
                paymentResult = TransResultStatus.FAILED.toString();
            }
        }
        if (TransResultStatus.SUCCESS.toString().equals(paymentResult) || TransResultStatus.FAILED.toString().equals(paymentResult)) {
            // 设置交易结果
            LendProcessParam lendProcessParam = Optional.ofNullable(lendTransBo.getLendProcess()).orElseGet(LendProcessParam::new);
            QuotaHandleResult quotaHandleResult = Optional.ofNullable(lendProcessParam.getLendResult()).orElseGet(QuotaHandleResult::new);
            quotaHandleResult.setStatus(TransResultStatus.SUCCESS.toString().equals(paymentResult) ? StatusEnum.SUCCESS : StatusEnum.FAIL);
            quotaHandleResult.setLoanNo(paymentQueryResp.getThirdPartySerial());
            quotaHandleResult.setMerchTransSerial(paymentQueryResp.getMerchTransSerial());
            quotaHandleResult.setThirdPartySerial(paymentQueryResp.getThirdPartySerial());
            quotaHandleResult.setRetMsg(paymentQueryResp.getMessage());
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, paymentResult);

            lendProcessParam.setLendResult(quotaHandleResult);
            return createSuccessProcessResult();
        }

        return createPausedProcessResult(String.format("查询用户%s放款结果未明，等待重试", lendForm.getUid()));
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
