package cn.caijiajia.channelcore.service.user;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.MigrateUserWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.enums.MigrateStatus;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * 用户查询服务
 *
 * @author liuchenglong
 * @date 2025-06-30 15:10
 */
@Service
public class UserQueryService {
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private MigrateUserWrapMapper migrateUserWrapMapper;

    /**
     * 根据渠道和cuid和applySerial获取uid
     *
     * @param channel     渠道
     * @param cuid        渠道用户id
     * @param applySerial 渠道进件流水号
     * @return uid 还呗用户ID
     */
    public Optional<String> getUid(String channel, String cuid, String applySerial) {
        Optional<String> uid = Optional.empty();
        if (StringUtils.isNotBlank(cuid)) {
            UserInfo userInfo = userInfoWrapMapper.getUserByCuid(channel, cuid);
            uid = Optional.ofNullable(userInfo).map(UserInfo::getUid);
        }
        if (!uid.isPresent() && StringUtils.isNotBlank(applySerial)) {
            UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(applySerial, channel);
            uid = Optional.ofNullable(userApply).map(UserApply::getUid);
        }
        return uid;
    }

    /**
     * 查询已迁移用户
     *
     * @param channel 渠道
     * @param uid     用户ID
     * @return 已迁移用户
     */
    public MigrateUser queryMigratedUser(String channel, String uid) {
        MigrateUser migrateUser = migrateUserWrapMapper.queryByChannelAndUid(channel, uid);
        return migrateUser == null || !Objects.equals(migrateUser.getMigrateStatus(), MigrateStatus.MIGRATED.name()) ? null : migrateUser;
    }

    /**
     * 查询迁移用户纪录
     *
     * @param channel 渠道
     * @param uid     用户ID
     * @return 迁移用户
     */
    public MigrateUser queryMigrateUser(String channel, String uid) {
        return migrateUserWrapMapper.queryByChannelAndUid(channel, uid);
    }

    /**
     * 根据ID更新迁移用户
     *
     * @param migrateUser 迁移用户
     */
    public void updateMigrateStatusById(MigrateUser migrateUser) {
        migrateUserWrapMapper.updateByPrimaryKeySelective(migrateUser);
    }

    /**
     * 更新迁移状态
     *
     * @param id                  主键 ID
     * @param beforeMigrateStatus 修改前的迁移状态
     * @param afterMigrateStatus  修改后的迁移状态
     * @return 影响行数
     */
    public int updateMigrateStatusByIdAndStatus(@NonNull Long id,
                                                @NonNull MigrateStatus beforeMigrateStatus,
                                                @NonNull MigrateStatus afterMigrateStatus) {
        return migrateUserWrapMapper.updateMigrateStatusByIdAndStatus(id, beforeMigrateStatus.name(), afterMigrateStatus.name());
    }
}
