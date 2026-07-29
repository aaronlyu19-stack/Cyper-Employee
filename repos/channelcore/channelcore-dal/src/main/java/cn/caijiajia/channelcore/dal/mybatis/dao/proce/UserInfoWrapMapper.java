package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.dal.mybatis.model.proce.UserProductInfoResp;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Classname UserInfoWarpMapper
 * @Description UserInfoWarpMapper包装Dal类
 * @Date 2020/7/10 15:01
 * @Created by LZB
 */
@Mapper
public interface UserInfoWrapMapper extends UserInfoMapper {

    @Select({
            "select * from `bus_user_info`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo queryByCuid(@Param("cuid") String cuid);

    @Select({
            "select * from `bus_user_info`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `cuid` = #{cuid,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo queryByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);

    @Select({
            "select * from `bus_user_info`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `uid` = #{uid,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo queryByUidAndChannel(@Param("uid") String uid, @Param("channel") String channel);

    
    @Select({
        "select * from `bus_user_info`",
        "where `uid` = #{uid,jdbcType=VARCHAR} order by created_at desc limit 1"
	})
	@ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
	UserInfo queryByUid(@Param("uid") String uid);

    @Select({
            "select * from `bus_user_info`",
            "where `uid` = #{uid,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    List<UserInfo> queryListByUid(@Param("uid") String uid);
    
    @Select({
        "select * from `bus_user_info`",
        "where `mobile` = #{mobile,jdbcType=VARCHAR} order by id desc limit 1"
	})
	@ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
	UserInfo queryByMobile(@Param("mobile") String mobile);

    @Select({
            "select * from `bus_user_info`",
            "where `md5` = #{md5,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo queryByMd5(@Param("md5") String md5);

    @Select("select * from bus_user_info " +
            "where channel=#{channel} and cuid=#{cuid} and mobile=#{mobile}  " +
            "order by created_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo getUserByMobile(@Param("channel") String channel, @Param("cuid") String cuid, @Param("mobile") String mobile);
    
    @Select("select * from bus_user_info " +
            "where channel=#{channel} and cuid=#{cuid} " +
            "order by created_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo getUserByCuid(@Param("channel") String channel, @Param("cuid") String cuid);

    @Update({
            "update `bus_user_info` set  `default_lend_card` = #{defaultCard,jdbcType=VARCHAR},`default_repay_card` = #{defaultCard,jdbcType=VARCHAR}",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    int updateDefaultCard(@Param("cuid") String cuid, @Param("channel") String channel, @Param("defaultCard") String defaultCard);

    @Select({
            "select * from bus_user_info " +
                    "where channel=#{channel} and md5=#{md5}  " +
                    "order by created_at desc limit 1 "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserInfoMapper.BaseResultMap")
    UserInfo getUserMd5AndChannel(@Param("channel") String channel, @Param("md5") String md5);

    @Select({
            "SELECT info.id,info.uid,info.channel,info.mobile,info.created_at registerAt,apply.status auditStatus,apply.created_at applyAt,apply.updated_at auditAt,",
            "info.default_repay_card defaultRepayCard,info.default_lend_card defaultLendCard,apply.ext_info extInfo ",
            "FROM bus_user_info info ",
            "LEFT JOIN bus_user_apply apply ON info.uid=apply.uid AND info.channel=apply.channel ",
            "WHERE info.uid=#{uid,jdbcType=VARCHAR} ",
            "ORDER BY info.created_at DESC LIMIT 1"
    })
    UserProductInfoResp getUserProductInfo(@Param("uid") String uid);

    @Update({
            "update `bus_user_info` set `name` = #{name,jdbcType=VARCHAR}",
            "where `id` = #{id,jdbcType=BIGINT}"
    })
    void upateNameById(@Param("id")Long id, @Param("name")String name);

    @Delete({
            "delete from `bus_user_info` ",
            "where `uid` =#{uid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    void deleteByUidAndChannel(@Param("uid")String uid, @Param("channel")String channel);

}
