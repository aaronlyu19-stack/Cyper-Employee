package cn.caijiajia.channelcore.repository.settlerule;

import cn.caijiajia.channelcore.repository.entity.BindCard;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.mapper.BusBindCardMapper;
import cn.caijiajia.channelcore.repository.mapper.BusUserInfoMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;



/**
 * 功能描述：授信记录操作类
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class UserRepo extends BaseRepository<UserInfo, BusUserInfoMapper> {

    /**
     * 根据用户uid查询用户信息
     * @param uid 小贷用户uid
     * @return 用户信息
     */
    public UserInfo findOneByUid(String channel, String uid){
        Condition<UserInfo> condition = new Condition<>(UserInfo.class);
        condition.and().andEqual(UserInfo::getUid, uid).andEqual(UserInfo::getChannel, channel);
        return findOne(condition);

    }

    /**
     * 根据用户uid查询用户信息
     *
     * @param openId 渠道用户uid
     * @param channel 渠道
     * @param mobile 手机号
     * @return 用户信息
     */
    public UserInfo findOneByOpenIdChannelMobile(String openId, String channel, String mobile){
        Condition<UserInfo> condition = new Condition<>(UserInfo.class);
        condition.and().andEqual(UserInfo::getCuid, openId).andEqual(UserInfo::getChannel, channel).andEqual(UserInfo::getMobile, mobile);
        return findOne(condition);

    }

    /**
     * 根据用户uid查询用户信息
     * @param channel 渠道
     * @param openId 渠道用户uid
     * @return 用户信息
     */
    public UserInfo findOneByOpenIdChannel(String channel, String openId){
        Condition<UserInfo> condition = new Condition<>(UserInfo.class);
        condition.and().andEqual(UserInfo::getCuid, openId).andEqual(UserInfo::getChannel, channel);
        return findOne(condition);

    }

    /**
     * 根据用户uid删除用户信息
     * @param uid 用户uid
     */
    public void deleteByUid(String channel, String uid){
        Condition<UserInfo> condition = new Condition<>(UserInfo.class);
        condition.and().andEqual(UserInfo::getUid, uid).andEqual(UserInfo::getChannel, channel);
        delete(condition);
    }
}
