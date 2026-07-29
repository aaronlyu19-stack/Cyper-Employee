package cn.caijiajia.channelcore.dal.mybatis.dao;

import cn.caijiajia.channelcore.dal.mybatis.model.MigrateUser;

/**
 * 迁移用户表 mapper
 *
 * @author liuchenglong
 * @date 2025-06-27 13:51
 */
public interface MigrateUserMapper {

    /**
     * 插入
     *
     * @param migrateUser 迁移用户
     * @return 变更的纪录数
     */
    int insert(MigrateUser migrateUser);

    /**
     * 插入
     *
     * @param migrateUser 迁移用户
     * @return 变更的纪录数
     */
    int insertSelective(MigrateUser migrateUser);

    /**
     * 根据主键查询
     *
     * @param id 主键
     * @return 迁移用户
     */
    MigrateUser selectByPrimaryKey(Long id);

    /**
     * 根据主键更新指定属性
     *
     * @param migrateUser 迁移用户
     * @return 变更的纪录数
     */
    int updateByPrimaryKeySelective(MigrateUser migrateUser);

    /**
     * 根据主键更新所有属性
     *
     * @param migrateUser 迁移用户
     * @return 变更的纪录数
     */
    int updateByPrimaryKey(MigrateUser migrateUser);
}