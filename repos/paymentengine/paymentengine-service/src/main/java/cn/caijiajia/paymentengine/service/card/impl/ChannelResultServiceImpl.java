package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.TransDetailReq;
import cn.caijiajia.payment.common.resp.TransDetailResp;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.response.ChannelResultResp;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.IChannelResultService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/09 14:41
 */
@Service
@Slf4j
@Deprecated
public class ChannelResultServiceImpl implements IChannelResultService {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private ModelMapper modelMapper;

    @Deprecated
    @Override
    public ChannelResultResp getChannelResult(String bizSerial){
        TransDetailReq transDetailReq = TransDetailReq.builder().transType(TransType.USER_PAY).bizSerial(bizSerial).build();
        TransDetailResp transDetail = paymentValidationClient.getTransDetail(transDetailReq);
        if(transDetail == null || transDetail.getPayChannelTransDetail() == null || StringUtils.isBlank(transDetail.getPayChannelTransDetail().getPayChannelTransResult())){
            throw PEExceptionUtils.newServerException(HBCode.RESP_DATA_EMPTY_ERROR);
        }
        ChannelResultResp resultResp = new ChannelResultResp();
        modelMapper.map(transDetail.getPayChannelTransDetail(),resultResp);
        return resultResp;
    }
}
