package cn.caijiajia.channelcore.service.localized;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import org.springframework.stereotype.Service;

@Service
public class UserInfoLocalService extends BaseLocalService<UserInfoWrapMapper,UserInfo>{

    public UserInfo getUserByCuidAndChannel(String cuid,String channel) {
        UserInfo userInfo = baseMapper.queryByCuidAndChannel(cuid, channel);
        if (null == userInfo) {
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        return userInfo;
    }
    public UserInfo getUserByCuidAndChannelNoError(String cuid,String channel) {
        UserInfo userInfo = baseMapper.queryByCuidAndChannel(cuid, channel);
        return userInfo;
    }
    public UserInfo getUserMd5AndChannel(String channel,String md5) {
        UserInfo userInfo = baseMapper.getUserMd5AndChannel(channel, md5);
        return userInfo;
    }

}