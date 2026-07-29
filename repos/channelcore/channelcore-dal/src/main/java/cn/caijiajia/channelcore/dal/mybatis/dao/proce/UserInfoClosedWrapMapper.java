package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoClosedMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

/**
 * @Classname UserInfoWarpMapper
 * @Description UserInfoWarpMapper包装Dal类
 * @Date 2020/7/10 15:01
 * @Created by LZB
 */
@Mapper
public interface UserInfoClosedWrapMapper extends UserInfoClosedMapper {

    @Select({
            "select * from `bus_user_info_closed`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `uid` = #{uid,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoClosedMapper.BaseResultMap")
    UserInfoClosed queryByUidAndChannel(@Param("uid") String uid, @Param("channel") String channel);


    @Select({
            "select * from `bus_user_info_closed`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `cuid` = #{cuid,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoClosedMapper.BaseResultMap")
    UserInfoClosed queryByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);
}
