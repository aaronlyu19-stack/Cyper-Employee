package cn.caijiajia.user.channeluser.dao;

import cn.caijiajia.user.channeluser.domain.ChannelUser;
import cn.caijiajia.user.mapper.ChannelUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 渠道用户DAO
 * @author : claude
 * @date : 2025/10/29
 */
@Service
@Slf4j
public class ChannelUserDao {

    /**
     * 用户状态常量
     */
    public static final class UserStatus {
        /** 已注销 */
        public static final String CLOSED = "CLOSED";
        /** 修改手机号 */
        public static final String CHANGE_MOBILE = "CHANGE_MOBILE";

        private UserStatus() {
            // 工具类,禁止实例化
        }
    }

    @Autowired
    private ChannelUserMapper channelUserMapper;

    /**
     * 计算channel和mobile的MD5值
     * @param channel channel
     * @param mobile mobile
     * @return md5
     */
    public static String calculateChannelMobileMd5(String channel, String mobile) {
        return DigestUtils.md5Hex(channel + ":" + mobile);
    }

    /**
     * 根据渠道和UID查询用户
     * @param channel channel
     * @param uid uid
     * @return ChannelUser
     */
    public ChannelUser getOneByChannelAndUid(String channel, String uid) {
        List<ChannelUser> list = channelUserMapper.selectByChannelAndUid(channel, uid);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    /**
     * 根据渠道和手机号查询正常状态的用户
     * @param channel channel
     * @param mobile mobile
     * @return ChannelUser
     */
    public ChannelUser getOneNormalByChannelAndMobile(String channel, String mobile) {
        List<ChannelUser> list = channelUserMapper.selectNormalByChannelAndMobile(channel, mobile);
        if (list.isEmpty()) {
            return null;
        }
        // 极端异常存在多条(一般不存在),取注册时间最新的一条
        list.sort((o1, o2) -> o2.getRegisterAt().compareTo(o1.getRegisterAt()));
        return list.get(0);
    }

    /**
     * 根据渠道和手机号查询正常状态的用户列表
     * @param channel channel
     * @param mobile mobile
     * @return ist<ChannelUser>
     */
    public List<ChannelUser> getNormalByChannelAndMobile(String channel, String mobile) {
        return channelUserMapper.selectNormalByChannelAndMobile(channel, mobile);
    }

    /**
     * 根据手机号查询正常状态的用户列表
     * @param mobile 手机号
     * @return 正常状态的用户列表
     */
    public List<ChannelUser> getNormalByMobile(String mobile){
        return channelUserMapper.selectNormalByMobile(mobile);
    }

    /**
     * 根据UID查询所有渠道的用户列表
     * @param uid 用户ID
     * @return 用户列表
     */
    public List<ChannelUser> getByUid(String uid) {
        return channelUserMapper.selectByUid(uid);
    }

    /**
     * 保存渠道用户
     * @param channelUser channelUser
     */
    public void save(ChannelUser channelUser) {
        channelUserMapper.insertSelective(channelUser);
    }

    /**
     * 根据主键更新，所有字段都更新。
     * @param channelUser channelUser
     * @return int
     */
    public int updateByPrimaryKey(ChannelUser channelUser){
        channelUser.setMobileMd5(DigestUtils.md5Hex(channelUser.getMobile()));
        channelUser.setChannelMobileMd5(calculateChannelMobileMd5(channelUser.getChannel(), channelUser.getMobile()));
        return channelUserMapper.updateByPrimaryKey(channelUser);
    }

    /**
     * 更新状态
     * @param channel channel
     * @param uid uid
     * @param status status
     */
    public void updateStatusByChannelAndUid(String channel, String uid, String status) {
        channelUserMapper.updateStatusByChannelAndUid(status, channel, uid, null);
    }

    /**
     * 更新状态并设置注销时间
     * @param channel channel
     * @param uid uid
     * @param status status
     * @param closeAt closeAt
     */
    public void updateStatusByChannelAndUidWithCloseAt(String channel, String uid, String status, Date closeAt) {
        channelUserMapper.updateStatusByChannelAndUid(status, channel, uid, closeAt);
    }

    /**
     * 更新手机号
     * @param channel channel
     * @param uid uid
     * @param newMobile newMobile
     */
    public void updateMobileByChannelAndUid(String channel, String uid, String newMobile) {
        String newMobileMd5 = DigestUtils.md5Hex(newMobile);
        String newChannelMobileMd5 = calculateChannelMobileMd5(channel, newMobile);
        channelUserMapper.updateMobileAndMobileMd5ByChannelAndUid(newMobile, newMobileMd5, newChannelMobileMd5, channel, uid);
    }

    /**
     * 更新注销时间(不更新updated_at)
     * <p>
     * 用于历史数据修正场景,更新closeAt字段的同时保持updatedAt字段不变
     * <p>
     * 注意:通过传入原updatedAt值来实现保持updatedAt不变的效果
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @param closeAt 注销时间
     * @param currentUpdatedAt 当前的更新时间,用于保持不变
     */
    public void updateCloseAtByChannelAndUid(String channel, String uid, Date closeAt, Date currentUpdatedAt) {
        channelUserMapper.updateCloseAtByChannelAndUid(channel, uid, closeAt, currentUpdatedAt);
    }

    /**
     * 根据渠道和UID删除用户
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @return 删除行数
     */
    public int deleteByChannelAndUid(String channel, String uid) {
        return channelUserMapper.deleteByChannelAndUid(channel, uid);
    }

    /**
     * 更新手机号(不更新updated_at)
     * <p>
     * 用于历史数据修正场景,更新手机号的同时保持updatedAt字段不变
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @param newMobile 新手机号
     * @param currentUpdatedAt 当前的更新时间,用于保持不变
     */
    public void updateMobileWithoutUpdatingTime(String channel, String uid, String newMobile, Date currentUpdatedAt) {
        String newMobileMd5 = DigestUtils.md5Hex(newMobile);
        String newChannelMobileMd5 = calculateChannelMobileMd5(channel, newMobile);
        channelUserMapper.updateMobileWithoutUpdatingTime(channel, uid, newMobile, newMobileMd5, newChannelMobileMd5, currentUpdatedAt);
    }
}
