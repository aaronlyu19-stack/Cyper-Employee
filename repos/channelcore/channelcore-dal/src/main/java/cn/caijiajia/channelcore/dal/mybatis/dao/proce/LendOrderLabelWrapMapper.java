package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderLabelMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderLabel;
import org.apache.ibatis.annotations.*;

@Mapper
public interface LendOrderLabelWrapMapper extends LendOrderLabelMapper {
    @Select({
            "select * from bus_lend_order_label ",
            "where serial = #{serial,jdbcType=VARCHAR} and channel = #{channel,jdbcType=VARCHAR} ",
            "and label = #{label,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderLabelMapper.BaseResultMap")
    LendOrderLabel queryBySerialAndChannelAndLabel(@Param("serial") String serial, @Param("channel") String channel,
                                                   @Param("label") String label);

    @Update({
            "update bus_lend_order_label set status = #{status,jdbcType=VARCHAR},msg = #{msg,jdbcType=VARCHAR} ",
            "where id = #{id,jdbcType=BIGINT} "
    })
    int updateStatusById(@Param("id") Long id, @Param("status") String status, @Param("msg") String msg);

    @Select({
            "select * from bus_lend_order_label ",
            "where order_no = #{orderNo,jdbcType=VARCHAR} and label = #{label,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderLabelMapper.BaseResultMap")
    LendOrderLabel queryByOrderNoAndLabel(@Param("orderNo") String orderNo, @Param("label") String label);
}