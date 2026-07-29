package cn.caijiajia.channelcore.service.common.channel.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.ChannelInfoResponse;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.channel.IchannelService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChannelService {

    @Autowired
    private LendOrderWrapMapper lendOrderWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private List<IchannelService> ichannelServiceList;

    public DefaultResponseBody getChannelInfo(String uid, String orderNo) {

        if(StringUtils.isEmpty(uid)){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_400.getCode(),"uid不为空");
        }
        if(StringUtils.isEmpty(orderNo)){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_400.getCode(),"orderNo不为空");
        }

        LendOrder lendOrder=lendOrderWrapMapper.queryByOrderNo(orderNo);
        if(lendOrder==null || StringUtils.isEmpty(lendOrder.getChannel())){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_400.getCode(),"无对应订单记录");
        }

        String channel=lendOrder.getChannel();
        UserApplyLog userApplyLog=userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid,channel);
        if(userApplyLog==null || StringUtils.isEmpty(userApplyLog.getApplyInfo())){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_400.getCode(),"无对应进件记录");
        }
        // by channel 实现具体查数逻辑
        if(CollectionUtils.isEmpty(ichannelServiceList)){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_500.getCode(),"无对应渠道实现");
        }
        IchannelService channelService=null;
        for(IchannelService ichannelService:ichannelServiceList){
            if(channel.equals(ichannelService.getChannel())){
                channelService=ichannelService;
                break;
            }
        }
        if(channelService==null){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_500.getCode(),"无对应渠道实现");
        }
        JSONObject applyInfo=JSONObject.parseObject(userApplyLog.getApplyInfo());
        if(applyInfo==null || applyInfo.get("extendData")==null){
            return DefaultResponseBody.failure(RespChannelCoreCode.STATUS_400.getCode(),"无对应进件扩展信息");
        }
        return channelService.getChannelInfo(channel,applyInfo);
    }


}
