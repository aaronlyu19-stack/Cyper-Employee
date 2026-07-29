package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface LendTrailLogWrapMapper extends LendTrailLogMapper {
    @Select("select * from bus_lend_trail_log where cuid=#{cuid} and channel=#{channel}  and status='SUCCESS' order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getLendTrailLogByCuidAndChannelLatest(@Param("cuid") String cuid,
                                                       @Param("channel") String channel);

    @Select("select * from bus_lend_trail_log where cuid=#{cuid} and channel=#{channel}  " +
            "and status='SUCCESS' and stage = #{stage} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getLendTrailLogByCuidAndChannelStageLatest(@Param("cuid") String cuid,
                                                       @Param("channel") String channel,
                                                            @Param("stage") int stage);

    @Select("select * from bus_lend_trail_log where serial=#{serial} and channel=#{channel}  and status='SUCCESS' order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getLendTrailLogBySerialAndChannelLatest(@Param("serial") String serial,
                                                       @Param("channel") String channel);

    @Select("select * from bus_lend_trail_log where cuid=#{cuid} and channel=#{channel} " +
            "and status='SUCCESS' and created_at > CURDATE() " +
            "order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getLendTrailLogByCuidAndChannelTodayLatest(@Param("cuid") String cuid,
                                                       @Param("channel") String channel);

    /**
     * 根据流水号和渠道查询最新一条记录
     *
     * @param serial  流水号
     * @param channel 渠道
     * @return LendTrailLog
     */
    @Select("select * from bus_lend_trail_log where serial=#{serial,jdbcType=VARCHAR} and channel=#{channel,jdbcType=VARCHAR} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getLatestBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);

    @Select("select * from bus_lend_trail_log where cuid=#{cuid} and channel=#{channel}  and status='SUCCESS' and equity_token is not null order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper.BaseResultMap")
    LendTrailLog getEquityLendTrailLogByCuidAndChannelLatest(@Param("cuid") String cuid, @Param("channel") String channel);
}