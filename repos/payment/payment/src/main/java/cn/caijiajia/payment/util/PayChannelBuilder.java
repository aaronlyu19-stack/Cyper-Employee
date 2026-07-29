package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.resp.FetchPayChannelResp;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2019/10/23 16:11
 * @Description:
 */
public class PayChannelBuilder {

    public static List<FetchPayChannelResp.PayChannel> getPayChannelList(){
        HashSet<FetchPayChannelResp.PayChannel> list=new HashSet<>(64);
        for(ThirdPartyChannel tpChannel:ThirdPartyChannel.values()){
            list.add(new FetchPayChannelResp.PayChannel(tpChannel.name(),tpChannel.getCaption(),tpChannel.isEnabled(),tpChannel.isSupportContract()));
        }

        for(ValidationChannel payChannel:ValidationChannel.values()){
            if(!isExistPayChannel(list,payChannel.name())){
                list.add(new FetchPayChannelResp.PayChannel(payChannel.name(),payChannel.getCaption(),payChannel.isEnabled(),payChannel.isSupportContract()));
            }
        }

        for(PayChannelEnum payChannel:PayChannelEnum.values()){
            if(!isExistPayChannel(list,payChannel.name())){
                list.add(new FetchPayChannelResp.PayChannel(payChannel.name(),payChannel.getCaption()));
            }
        }


        return new ArrayList<>(list);
    }

    private static boolean isExistPayChannel(HashSet<FetchPayChannelResp.PayChannel> list, String payChannelName) {
        return list.stream().anyMatch(payChannel -> payChannel.getChannelName().equals(payChannelName));
    }
}
