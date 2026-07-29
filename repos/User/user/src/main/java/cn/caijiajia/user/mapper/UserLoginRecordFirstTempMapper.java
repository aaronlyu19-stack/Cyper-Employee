package cn.caijiajia.user.mapper;

import cn.caijiajia.user.domain.UserLoginRecordFirstTemp;

import java.util.List;

import org.apache.ibatis.annotations.Param;

/**
 * @author : zds
 * @date : 2022/7/18 下午 2:01
 */
public interface UserLoginRecordFirstTempMapper {
	int deleteByPrimaryKey(Long id);

	int insert(UserLoginRecordFirstTemp record);

	int insertSelective(UserLoginRecordFirstTemp record);

	UserLoginRecordFirstTemp selectByPrimaryKey(Long id);

	int updateByPrimaryKeySelective(UserLoginRecordFirstTemp record);

	int updateByPrimaryKey(UserLoginRecordFirstTemp record);

	int batchInsert(@Param("list") List<UserLoginRecordFirstTemp> list);

	List<UserLoginRecordFirstTemp> selectByImeiNot(@Param("notImei") String notImei, @Param("limit") Integer limit);


}