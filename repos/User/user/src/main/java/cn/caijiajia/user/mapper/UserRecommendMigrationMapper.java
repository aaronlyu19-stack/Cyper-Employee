package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserRecommendMigration;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author : zds
 * @date : 2025/10/22 14:16
 */
public interface UserRecommendMigrationMapper {
    int deleteByPrimaryKey(Long id);

    int insert(UserRecommendMigration record);

    int insertSelective(UserRecommendMigration record);

    UserRecommendMigration selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(UserRecommendMigration record);

    int updateByPrimaryKey(UserRecommendMigration record);
    
    List<UserRecommendMigration> selectByMigrated(@Param("migrated") Boolean migrated, @Param("limit") Integer limit);
}