package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.AccessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

@Mapper
public interface AccessLogWrapMapper extends AccessLogMapper {

    @Select({
            " <script> " +
                    " select * from bus_access_log where `channel` is not null " +
                    " <if test=\" channel != null \" > " +
                    " and channel = #{channel} </if> " +
                    " <if test=\" beginTime != null and endTime != null \" > "+
                    " and updated_at between #{beginTime} and #{endTime} </if> " +
                    " order by id asc </script> "
    })
    @ResultMap(" cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper.BaseResultMap ")
    List<AccessLog> findAllByChannelOrCreatedTimePageDescId(@Param("channel") String channel , @Param("beginTime") Date beginTime ,
            @Param("endTime") Date endTime);

    @Select({
            " <script> " +
                    " select * from bus_access_log where mobile is not null and mobile!='' and   json_extract(ext_info,'$.inputdata.uid') is not null  " +
                    " <if test=\" channel != null \" > " +
                    " and channel = #{channel} </if> " +
                    " <if test=\" beginTime != null and endTime != null \" > "+
                    " and updated_at between #{beginTime} and #{endTime} </if> " +
                    " order by updated_at asc </script> "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper.BaseResultMap")
    List<AccessLog> findAcessLogHour (
            @Param("channel") String channel , @Param("beginTime") Date beginTime ,
            @Param("endTime") Date endTime);

    @Select({
            " <script> " +
                    " select * from bus_access_log where `channel` is not null " +
                    " <if test=\" accessType != null \" > " +
                    " and product_id = #{accessType} </if> " +
                    " <if test=\" beginTime != null \" > "+
                    " and updated_at > #{beginTime} </if> " +
                    " <if test=\" endTime != null \" > "+
                    " and updated_at &lt;= #{endTime} </if> " +
                    " <if test=\" beginId != null \" > "+
                    " and id > #{beginId} </if> " +
                    " <if test=\"endId != null \" > "+
                    " and id &lt;= #{endId} </if> " +
                    " order by id asc limit 1000 </script> "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper.BaseResultMap")
    List<AccessLog> findAllByChannelOrCreatedTimeOrId(@Param("accessType") String accessType ,
                                                            @Param("beginTime") Date beginTime ,
                                                            @Param("endTime") Date endTime,
                                                            @Param("beginId") Long beginId,
                                                            @Param("endId") Long endId
                                        );

    @Select("select * from bus_access_log where channel=#{channel} and md5=#{md5}")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper.BaseResultMap")
    List<AccessLog> getAccessLogByMd5(@Param("md5") String md5, @Param("channel") String channel);

    /**
     * 按serial查询撞库记录
     *
     * @param serial  撞库流水号
     * @param channel 渠道
     * @return AccessLog
     */
    @Select("select * from bus_access_log where channel=#{channel,jdbcType=VARCHAR} and serial=#{serial,jdbcType=VARCHAR} order by id desc limit 1")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.AccessLogMapper.BaseResultMap")
    AccessLog getAccessLogBySerial(@Param("serial") String serial, @Param("channel") String channel);
}