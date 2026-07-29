package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.RepayTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayTrailLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RepayTrailLogWrapMapper extends RepayTrailLogMapper {
    @Select("select * from bus_repay_trail_log where cuid=#{cuid} and channel=#{channel}  and status='SUCCESS' order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayTrailLogMapper.BaseResultMap")
    RepayTrailLog getRepayTrailLogByCuidAndChannelLatest(@Param("cuid") String cuid,
                                                       @Param("channel") String channel);

    @Select("select * from bus_repay_trail_log where serial=#{serial} and channel=#{channel}  and status='SUCCESS' order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayTrailLogMapper.BaseResultMap")
    RepayTrailLog getRepayTrailLogBySerialAndChannelLatest(@Param("serial") String serial,
                                                         @Param("channel") String channel);

    /**
     * 根据serial和channel查询最新的记录
     *
     * @param serial  流水号
     * @param channel 渠道
     * @return RepayTrailLog
     */
    @Select("select * from bus_repay_trail_log where serial=#{serial,jdbcType=VARCHAR} and channel=#{channel,jdbcType=VARCHAR} order by id desc limit 1 ")
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayTrailLogMapper.BaseResultMap")
    RepayTrailLog getLatestBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);
}