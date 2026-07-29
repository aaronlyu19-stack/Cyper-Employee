package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.BankDockingCryptoUtils;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 标准化放款入口类
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardPaymentLendApplyProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Autowired
    private BankDockingCryptoUtils bankDockingCryptoUtils;

    @Autowired
    private RedisSerivce redisSerivce;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        log.info("payment_lend_origin_request_body {}", lendTransBo.getPaymentLendParameters());
        Map<String, Object> encrypt = bankDockingCryptoUtils.encryptBody(lendTransBo.getPaymentLendParameters(), lendTransBo.getBank());
        PaymentCipherReq paymentCipherReq = PaymentCipherReq.builder()
                .bizCode(lendTransBo.getBank())
                .context(String.valueOf(encrypt.get("context")))
                .version(String.valueOf(encrypt.get("version")))
                .build();

        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.LEND_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            paymentFeignClient.merchPay(paymentCipherReq);
        } catch (Exception e) {
            log.warn("payment_lend_error{}", lendTransBo.getBizSerial(), e);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
