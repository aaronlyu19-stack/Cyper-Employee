package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.hbloandeal.bo.TransResult;
import cn.caijiajia.hbloandeal.bo.repay.WeChatRefundBo;
import cn.caijiajia.hbloandeal.delegator.PaymentFeignClient;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.AppPayRefundReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JobInfo(jobName = "WeChatRefundJob")
@Slf4j
public class WeChatRefundJob extends JobExecutor {

    @Autowired
    private PaymentFeignClient paymentFeignClient;

    @Override
    public JobResult execute(String refundInfo) {

        refundProcess(refundInfo);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    public void refundProcess(String refundInfo) {
        List<WeChatRefundBo> weChatPayResultBo = JSONObject.parseArray(refundInfo, WeChatRefundBo.class);

        weChatPayResultBo.forEach(weChatRefundBo -> {
            PaymentResultResp resultResp = getPayResult(weChatRefundBo.getBizSerial());
            if (TransResultStatus.SUCCESS.equals(resultResp.getResult())) {
                //退款流水号由payment生成
                final String refundSerial = paymentFeignClient.queryChannelSerialNo(ThirdPartyChannel.WeChat, ThirdAppPayBizTypeEnum.REFUND);
                weChatPayRefund(weChatRefundBo.getBizSerial(), refundSerial, weChatRefundBo.getRefundAmount(), weChatRefundBo.getBizCode());
                log.info("微信退款成功， bizSerial: {}", weChatRefundBo.getBizSerial());
            } else {
                log.warn("微信还款失败bizSerial: {}", weChatRefundBo.getBizSerial());
            }
        });
    }

    private PaymentResultResp getPayResult(String bizSerial) {
        Map<String, String> requestParams = new HashMap<>();
        requestParams.put("bizSerial", bizSerial);
        requestParams.put("forceQuery", String.valueOf(true));
        //以下是默认值
        HttpClientThreadLocal.setConnectTimeout(LoanProductConstants.SYNC_LOG_TIMEOUT);
        HttpClientThreadLocal.setReadTimeout(LoanProductConstants.SYNC_LOG_TIMEOUT);

        return paymentFeignClient.getPaymentResult(requestParams);
    }

    private TransResult weChatPayRefund(String originBizSerial, String bizSerial, Integer refundAmount, String bizCode) {
        return  paymentFeignClient.weChatRefund(AppPayRefundReq.builder()
                .originBizSerial(originBizSerial)
                .bizSerial(bizSerial)
                .amount(String.valueOf(refundAmount))
                .bizCode(bizCode)
                .build());
    }

}
