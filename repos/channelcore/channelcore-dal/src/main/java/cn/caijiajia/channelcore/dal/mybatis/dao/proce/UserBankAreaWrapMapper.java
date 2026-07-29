
package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserBankAreaMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserBankArea;

@Mapper
public interface UserBankAreaWrapMapper extends UserBankAreaMapper{

	@Select("select * from bus_user_bank_area  where uid = #{uid} order by id desc ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserBankAreaMapper.BaseResultMap")
	List<UserBankArea> findAllOrderIdByUid (@Param("uid")String uid);
	
	@Select("select * from bus_user_bank_area  where uid = #{uid} and bank_area = #{bankArea}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserBankAreaMapper.BaseResultMap")
	List<UserBankArea> findAllOrderIdByUidAndBankArea (@Param("uid")String uid,@Param("bankArea")String bankArea);
}