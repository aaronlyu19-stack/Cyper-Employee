package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.MigrateUserMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;
import org.apache.ibatis.annotations.*;

/**
 * MigrateUserMapper包装Dal类
 *
 * @author liuchenglong
 * @date 2025-06-30 15:21
 */
@Mapper
public interface MigrateUserWrapMapper extends MigrateUserMapper {

    /**
     * 查询迁移用户
     *
     * @param channel 渠道
     * @param uid     用户ID
     * @return 迁移用户
     */
    @Select({
            "select * from `migrate_user`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `uid` = #{uid,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.MigrateUserMapper.BaseResultMap")
    MigrateUser queryByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid);

    /**
     * 更新迁移状态
     *
     * @param id                  主键 ID
     * @param beforeMigrateStatus 修改前的迁移状态
     * @param afterMigrateStatus  修改后的迁移状态
     * @return 更新的记录数
     */
    @Update({
            "update `migrate_user` set `migrate_status` = #{afterMigrateStatus,jdbcType=VARCHAR}",
            "where `id` = #{id,jdbcType=BIGINT} and `migrate_status` = #{beforeMigrateStatus,jdbcType=VARCHAR}"
    })
    int updateMigrateStatusByIdAndStatus(@Param("id") Long id,
                                         @Param("beforeMigrateStatus") String beforeMigrateStatus,
                                         @Param("afterMigrateStatus") String afterMigrateStatus);

    /**
     * 更新迁移状态
     *
     * @param channel             渠道
     * @param uid                 用户 uid
     * @param beforeMigrateStatus 修改前的迁移状态
     * @param afterMigrateStatus  修改后的迁移状态
     * @return 更新的记录数
     */
    @Update({
            "update `migrate_user` set `migrate_status` = #{afterMigrateStatus,jdbcType=VARCHAR}",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `uid` = #{uid,jdbcType=VARCHAR} and `migrate_status` = #{beforeMigrateStatus,jdbcType=VARCHAR}"
    })
    int updateMigrateStatus(@Param("channel") String channel,
                            @Param("uid") String uid,
                            @Param("beforeMigrateStatus") String beforeMigrateStatus,
                            @Param("afterMigrateStatus") String afterMigrateStatus);
}
