package cn.caijiajia.repayfront.client;

import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import cn.caijiajia.repayfront.domain.bo.SignContractInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 支付
 * @description: 支付
 * @author: wuqingwu
 * @create: 2024/10/09 15:45
 */
@Slf4j
@Service
public class PaymentClient {


    @Autowired
    private ValidationFeignClient validationFeignClient;


    /**
     * 查询用户已绑定的渠道列表
     * uid下所有渠道
     * @param uid 用户标识
     * @return 渠道列表
     */
    public List<SignContractInfo> querySignContractInfo(String uid){

        //查询已绑渠道
        ChannelContractInfoResp channelContractInfoResp = validationFeignClient.querySignContractInfo(QueryChannelContractStatusReq.builder().uid(uid).build());
        //响应校验
        if(channelContractInfoResp == null || CollectionUtils.isEmpty(channelContractInfoResp.getContractInfoList())){
            return Lists.newArrayList();
        }
        //响应转换后返回
        return channelContractInfoResp.getContractInfoList().stream().map(source -> {
            return SignContractInfo.builder()
                    .cardNo(source.getCardNo())
                    .contractNo(source.getContractNo())
                    .signAt(source.getSignAt())
                    .thirdPartyChannel(source.getThirdPartyChannel())
                    .build();
        }).collect(Collectors.toList());
    }
}
