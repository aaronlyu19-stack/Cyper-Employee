package cn.caijiajia.channelcoreapi.integration.payment.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.BindCardMapping;
import cn.caijiajia.channelcoreapi.domain.payment.PaymentContractBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.payment.IPaymentDelegator;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 调用Payment应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class HbPaymentDelegator extends BaseHbDelegator implements IPaymentDelegator {

    @Autowired
    private ValidationFeignClient validationFeignClient;

    @Override
    public List<PaymentContractBO> querySignContractInfo(String uid, String cardNo) {
        return super.apply(() -> {
            QueryChannelContractStatusReq queryChannelContractStatusReq = new QueryChannelContractStatusReq();
            queryChannelContractStatusReq.setUid(uid);
            queryChannelContractStatusReq.setCardNo(cardNo);
            final ChannelContractInfoResp channelContractInfoResp = validationFeignClient.querySignContractInfo(queryChannelContractStatusReq);
            if (channelContractInfoResp != null && CollectionUtils.isNotEmpty(channelContractInfoResp.getContractInfoList())) {
                return BindCardMapping.INSTANCE.convertPaymentContractBO(channelContractInfoResp.getContractInfoList());
            }
            return Lists.newArrayList();
        });
    }


    @Override
    protected String callError() {
        return CallError.CALL_PAYMENT_ERROR.getMsg();
    }

}
