package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserFirstLoginRecord;
import java.util.Collection;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Fcb
 * @date 2019-10-12
 * @description
 */
public interface UserFirstLoginRecordMapper {
	int deleteByPrimaryKey(Long id);

	int insert(UserFirstLoginRecord record);

	int insertSelective(UserFirstLoginRecord record);

	UserFirstLoginRecord selectByPrimaryKey(Long id);

	int updateByPrimaryKeySelective(UserFirstLoginRecord record);

	int updateByPrimaryKey(UserFirstLoginRecord record);

	int batchInsert(@Param("list") List<UserFirstLoginRecord> list);

	int save(UserFirstLoginRecord userFirstLoginRecord);

	List<UserFirstLoginRecord> listUserFirstLoginRecord(@Param("startId") Long startId, @Param("endId") Long endId, @Param("limitCount") int limitCount);

	int deleteByUid(@Param("uid") String uid);

	UserFirstLoginRecord selectByUidOrderByFirstLoginAtDesc(@Param("uid") String uid);

	UserFirstLoginRecord selectByUidAndIsolationType(@Param("uid") String uid, @Param("isolationType") String isolationType);

	UserFirstLoginRecord selectByUidAndAppNameAndIsolationType(@Param("uid") String uid, @Param("appName") String appName, @Param("isolationType") String isolationType);

	List<UserFirstLoginRecord> selectByUid(@Param("uid") String uid);

	int deleteByIdIn(@Param("idCollection") Collection<Long> idCollection);
}