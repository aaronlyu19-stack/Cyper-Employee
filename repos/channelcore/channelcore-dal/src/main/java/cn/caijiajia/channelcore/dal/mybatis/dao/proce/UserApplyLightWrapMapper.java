package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLightMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLight;

@Mapper
public interface UserApplyLightWrapMapper extends UserApplyLightMapper {

    @Select("select * from bus_user_apply_light  where channel = #{channel} and uid = #{uid} and account_audit_status = 'ACCEPTED' order by account_limit desc")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLightMapper.BaseResultMap")
	List<UserApplyLight> findAllByChannelAndUidOrderBylimitDesc( 
			@Param("channel")String channel, @Param("uid")String uid);
}