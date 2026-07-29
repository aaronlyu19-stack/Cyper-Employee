package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;


@Mapper
public interface UserApplyWrapMapper extends UserApplyMapper {

    @Select("select count(1) from bus_user_apply  where uid=#{uid} ")
    int countUserApply(@Param("uid")String uid) ;

    @Select("select * from bus_user_apply  where channel=#{channel} and uid=#{uid} order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApply(@Param("uid")String uid, @Param("channel") String channel) ;

    @Select("select * from bus_user_apply  where channel=#{channel} and uid=#{uid} and status='ACCEPTED' order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyPass(@Param("uid")String uid,@Param("channel")String channel) ;

    @Select("select * from bus_user_apply  where channel=#{channel} and cuid=#{cuid} and status='ACCEPTED' order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyPassByCuid(@Param("cuid")String cuid,@Param("channel")String channel) ;


    @Select("select * from bus_user_apply  where channel=#{channel} and cuid=#{cuid} order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyPassByCuidNoStatus(@Param("cuid")String cuid,@Param("channel")String channel) ;


    @Select("select * from bus_user_apply  where channel=#{channel} and serial=#{serial} order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyBySerial(@Param("serial")String serial,@Param("channel") String channel) ;

    @Select("select * from bus_user_apply  where channel=#{channel} and cuid=#{cuid} and  serial=#{serial}  order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyByCuidAndSerial(@Param("cuid") String cuid,@Param("serial")String serial,@Param("channel") String channel) ;


    @Select("select * from bus_user_apply  where channel=#{channel} and cuid=#{cuid} and  lawid=#{lawId}  order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyByCuidAndLawId(@Param("cuid") String cuid,@Param("lawId")String lawId,@Param("channel") String channel) ;


    @Update("update bus_user_apply set status=#{status} where uid=#{uid} and channel=#{channel} ")
    int updateUserApplyStatus(@Param("uid") String uid,@Param("channel") String channel,@Param("status") String status);

    @Select("select * from bus_user_apply  where lawid=#{lawid} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findByLawid (@Param("lawid")String lawid) ;

    @Update("<script>update bus_user_apply set status=#{status}" +
            "<if test=\"null!=creditLimit\">" +
            ",credit_limit=#{creditLimit} " +
            "</if>" +
            "where id=#{id} and status='AUDITING'" +
            "</script>")
    int updateApplyStatus(@Param("id") long id,@Param("status") String status,@Param("creditLimit") Integer creditLimit);

    @Select("select * from bus_user_apply  where uid=#{uid} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findByUid (@Param("uid")String uid) ;

    @Select("select * from bus_user_apply  where channel=#{channel} ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findByChannel (@Param("channel")String channel) ;

    @Select("select * from bus_user_apply ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findAll () ;

    @Select({
        " <script> " +
        " select * from bus_user_apply where `status` = 'ACCEPTED' " +
        " <if test=\" channel != null \" > " +
          " and channel = #{channel} </if> " +
        " <if test=\" beginTime != null and endTime != null \" > "+
          " and created_at between #{beginTime} and #{endTime} </if> " +
        " order by id asc </script> "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findAllByChannelOrCreatedTimePageDescId (
    		@Param("channel") String channel , @Param("beginTime") Date beginTime ,
    		@Param("endTime") Date endTime);

    @Select({
            " <script> " +
                    " select * from bus_user_apply where `status` = 'AUDITING' " +
                    " <if test=\" channel != null \" > " +
                    " and channel = #{channel} </if> " +
                    " <if test=\" beginTime != null and endTime != null \" > "+
                    " and created_at between #{beginTime} and #{endTime} </if> " +
                    " order by id asc </script> "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findAuditingByChannelOrCreatedTimePageDescId (
            @Param("channel") String channel , @Param("beginTime") Date beginTime ,
            @Param("endTime") Date endTime);

    @Select("select lawid from bus_user_apply  where channel=#{channel} and status='ACCEPTED'")
    List<String> findLawidsByChannel (@Param("channel")String channel) ;

    @Select("select * from bus_user_apply  where uid=#{uid} order by updated_at desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    UserApply getUserApplyByUid(@Param("uid")String uid) ;

    @Select("select * from bus_user_apply  where channel=#{channel} and cuid=#{cuid}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> getUserApplyByCuid(@Param("cuid") String cuid, @Param("channel") String channel);




    @Select({
            "select *  from `bus_user_apply`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and DATE_FORMAT(updated_at,'%Y%m%d')= #{batchNo,jdbcType=VARCHAR} " +
                    "and status = #{status,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> queryUserApplysByChannelAndBatchNo(@Param("channel") String channel ,
                                                             @Param("batchNo") String batchNo,
                                                             @Param("status") String status
    );


    @Select({
            " <script> select * from bus_user_apply where id > #{startId} and `status` = 'AUDITING' " +
            " <if test=\" channel != null \" > " +
            " and channel = #{channel} " +
            " </if> " +
            " <if test=\" beginTime != null and endTime != null \" > "+
            " and updated_at between #{beginTime} and #{endTime} " +
            " </if> " +
            " <if test=\" lawIds != null \" > " +
            " and lawid in (#{lawIds}) " +
            " </if> " +
            " order by id asc " +
            " <if test=\" limits != null \" > " +
            " limit #{limits} " +
            " </if> " +
            " </script>"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> queryAuditingUserApplys(@Param("startId") Long startId,@Param("beginTime") Date beginTime ,
                                            @Param("endTime") Date endTime,@Param("limits") Integer limits,
                                            @Param("lawIds") String lawIds,@Param("channel") String channel);

    /**
     * 根据lawid和channel查询已通过申请记录
     *
     * @param channel 渠道
     * @param uid   用户id
     * @return 进件记录
     */
    @Select("select * from bus_user_apply  where uid=#{uid} and channel=#{channel} and status='ACCEPTED'")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> findAcceptedByChannelAndLawid(@Param("channel") String channel, @Param("uid") String uid);


    /**
     * 查询用户进件记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 用户进件记录
     */
    @Select("select * from bus_user_apply  where channel=#{channel} and uid=#{uid}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyMapper.BaseResultMap")
    List<UserApply> getUserApplyByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid);
}