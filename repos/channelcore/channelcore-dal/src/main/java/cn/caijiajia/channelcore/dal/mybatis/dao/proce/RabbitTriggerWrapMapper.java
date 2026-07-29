package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RabbitTriggerWrapMapper {
	
	@Select("select * from bus_user_info where uid = #{uid} order by updated_at desc ")
	@ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
	List<UserInfo> findByUid (@Param("uid")String uid) ;

	@Select("select * from bus_user_apply  where  uid=#{uid} and status='ACCEPTED' order by updated_at desc limit 1 ")
	@ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
	UserApply getUserApplyPass(@Param("uid")String uid) ;
}
