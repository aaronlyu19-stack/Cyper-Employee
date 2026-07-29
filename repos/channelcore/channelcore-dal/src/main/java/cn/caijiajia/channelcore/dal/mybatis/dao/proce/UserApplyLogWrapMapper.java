package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserApplyLogWrapMapper extends UserApplyLogMapper {

    @Select("select * from bus_user_apply_log  where law_id=#{lawId} limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogByLawId(@Param("lawId")String lawId) ;


    @Select("select * from bus_user_apply_log where law_id=#{lawId} and channel=#{channel} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogByLawIdLatest(@Param("lawId")String lawId,
                                              @Param("channel")String channel) ;

    @Select("select * from bus_user_apply_log where serial=#{serial} and channel=#{channel} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogBySerialAndChannelLatest(@Param("serial")String serial,
                                              @Param("channel")String channel) ;

    @Select("select * from bus_user_apply_log where uid=#{uid} and channel=#{channel} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogByUidLatest(@Param("uid")String uid,
                                              @Param("channel")String channel) ;
    
    @Update("update bus_user_apply_log set status = #{status} , message = #{message} where uid=#{uid} and channel=#{channel} and law_id = #{lawid}")
    int upualogStatusAndMsgByChannelAndUidAndLawid(@Param("uid") String uid,@Param("channel") String channel
    		,@Param("status") String status , @Param("message") String message , @Param("lawid")String lawid);

    @Select("select * from bus_user_apply_log where uid=#{uid} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogByUid(@Param("uid")String uid) ;

    @Select("select * from bus_user_apply_log  where channel=#{channel} and uid in (select uid from bus_user_info where cuid=#{cuid} and channel=#{channel} ) order by id desc limit 1")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    UserApplyLog getUserApplyLogByCuidAndChannel(@Param("cuid")String cuid,@Param("channel")String channel) ;

    @Select("<script>\n" +
            "\tselect\n" +
            "    *\n" +
            "    from `bus_user_apply_log`\n" +
            "    where id % ${shardingTotal} = ${shardingItem}\n" +
            "    and status='INIT'\n" +
            "    and updated_at > DATE_SUB(now(),INTERVAL 3 DAY)\n" +
            "    and channel in\n" +
            "    <foreach collection=\"channels\" item=\"channel\" index=\"index\" open=\"(\" close=\")\" separator=\",\">\n" +
            "      #{channel}\n" +
            "    </foreach>\n" +
            "    limit 0,#{limit}\n" +
            "</script>")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    List<UserApplyLog> getUserSubmitingApplyLog(@Param("channels") List<String> channels, @Param("shardingTotal") Integer shardingTotal, @Param("shardingItem") Integer shardingItem, @Param("limit") Integer limit);

    @Select("select * from bus_user_apply_log where uid=#{uid} and channel=#{channel}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper.BaseResultMap")
    List<UserApplyLog> getUserApplyLogByChannelAndUid(@Param("channel") String channel,
                                                      @Param("uid") String uid);
}