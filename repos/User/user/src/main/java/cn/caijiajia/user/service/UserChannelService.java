package cn.caijiajia.user.service;

import cn.caijiajia.user.common.req.UserChannelReq;
import cn.caijiajia.user.common.resp.UserChannelResp;
import cn.caijiajia.user.domain.UserChannel;
import cn.caijiajia.user.mapper.UserChannelMapper;
import cn.caijiajia.user.producer.UserEventsProducer;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * created by likun on 2018/6/21
 */
@Slf4j
@Service
public class UserChannelService {

    @Autowired
    private UserChannelMapper userChannelMapper;

    @Autowired
    private UserEventsProducer userEventsProducer;

    /**
     * 用户渠道登记
     * @param userChannelReq
     */
    public void registered (UserChannelReq userChannelReq) {
        Integer count = userChannelMapper.countUser(userChannelReq.getUid());
        if (count > 0) {
            return;
        }
        UserChannel userChannel = new UserChannel();
        BeanUtils.copyProperties(userChannelReq,userChannel);

        try {
            userChannelMapper.save(userChannel);
        } catch (DuplicateKeyException e) {
            log.warn("uid重复异常.userChannelReq:{}", JSON.toJSONString(userChannelReq));
            return;
        }
    }

    /**
     * 根据uid获取userChannel渠道
     *
     * @param uid
     * @return
     */
    public UserChannelResp getUserChannelByUid(String uid) {
        UserChannelResp result = null;
        UserChannel userChannel = userChannelMapper.getUserChannelByUid(uid);
        if (userChannel != null) {
            result = UserChannelResp.builder()
                .uid(userChannel.getUid()).mobile(userChannel.getMobile()).fromAppName(userChannel.getFromAppName())
                .channel(userChannel.getChannel()).registerAt(userChannel.getCreatedAt())
                .build();
        }
        return result;
    }
}
