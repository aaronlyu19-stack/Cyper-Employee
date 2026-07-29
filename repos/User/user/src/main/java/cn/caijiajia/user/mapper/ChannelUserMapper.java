package cn.caijiajia.user.mapper;

import cn.caijiajia.user.channeluser.domain.ChannelUser;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 渠道用户Mapper
 * @author : claude
 * @date : 2025/10/29
 */
public interface ChannelUserMapper {

    int deleteByPrimaryKey(Long id);

    int insert(ChannelUser record);

    int insertSelective(ChannelUser record);

    ChannelUser selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(ChannelUser record);

    int updateByPrimaryKey(ChannelUser record);

    /**
     * 根据渠道和UID查询
     */
    List<ChannelUser> selectByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid);

    /**
     * 根据渠道和手机号查询
     */
    List<ChannelUser> selectByChannelAndMobile(@Param("channel") String channel, @Param("mobile") String mobile);

    /**
     * 根据渠道和手机号查询正常状态的用户
     */
    List<ChannelUser> selectNormalByChannelAndMobile(@Param("channel") String channel, @Param("mobile") String mobile);

    /**
     * 根据手机号查询
     * @param mobile mobile
     * @return List<ChannelUser>
     */
    List<ChannelUser> selectByMobile(@Param("mobile") String mobile);

    /**
     * 根据手机号查询正常状态的用户
     * @param mobile mobile
     * @return List<ChannelUser>
     */
    List<ChannelUser> selectNormalByMobile(@Param("mobile") String mobile);

    /**
     * 根据UID查询所有渠道的用户
     * @param uid uid
     * @return List<ChannelUser>
     */
    List<ChannelUser> selectByUid(@Param("uid") String uid);

    /**
     * 更新状态
     */
    int updateStatusByChannelAndUid(@Param("updatedStatus") String updatedStatus, @Param("channel") String channel, @Param("uid") String uid, @Param("closeAt") Date closeAt);

    /**
     * 更新手机号和MD5(包括mobile_md5和channel_mobile_md5)
     */
    int updateMobileAndMobileMd5ByChannelAndUid(@Param("updatedMobile") String updatedMobile, @Param("updatedMobileMd5") String updatedMobileMd5, @Param("updatedChannelMobileMd5") String updatedChannelMobileMd5, @Param("channel") String channel, @Param("uid") String uid);

    /**
     * 更新注销时间(不更新updated_at)
     * <p>
     * 用于历史数据修正场景,通过将updated_at设置为原值来实现保持不变
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @param closeAt 注销时间
     * @param currentUpdatedAt 当前的更新时间,传入原值以保持不变
     * @return 更新行数
     */
    int updateCloseAtByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid, @Param("closeAt") Date closeAt, @Param("currentUpdatedAt") Date currentUpdatedAt);

    /**
     * 根据渠道和UID删除用户
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @return 删除行数
     */
    int deleteByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid);

    /**
     * 更新手机号和相关MD5值(不更新updated_at)
     * <p>
     * 用于历史数据修正场景,更新手机号的同时保持updatedAt字段不变
     *
     * @param channel 渠道标识
     * @param uid 用户ID
     * @param newMobile 新手机号
     * @param newMobileMd5 新手机号的MD5值
     * @param newChannelMobileMd5 渠道和手机号组合的MD5值
     * @param currentUpdatedAt 当前的更新时间,传入原值以保持不变
     * @return 更新行数
     */
    int updateMobileWithoutUpdatingTime(@Param("channel") String channel, @Param("uid") String uid, @Param("newMobile") String newMobile, @Param("newMobileMd5") String newMobileMd5, @Param("newChannelMobileMd5") String newChannelMobileMd5, @Param("currentUpdatedAt") Date currentUpdatedAt);
}
