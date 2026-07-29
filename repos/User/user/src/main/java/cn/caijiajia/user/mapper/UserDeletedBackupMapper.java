package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserDeletedBackup;

import java.util.List;

import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2024/6/22 15:31
 */
public interface UserDeletedBackupMapper {
	int deleteByPrimaryKey(Long id);

	int insert(UserDeletedBackup record);

	int insertSelective(UserDeletedBackup record);

	UserDeletedBackup selectByPrimaryKey(Long id);

	int updateByPrimaryKeySelective(UserDeletedBackup record);

	int updateByPrimaryKey(UserDeletedBackup record);

	int batchInsert(@Param("list") List<UserDeletedBackup> list);

	List<UserDeletedBackup> selectByUid(@Param("uid")String uid);


}