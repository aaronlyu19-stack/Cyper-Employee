package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Classname RepayOrderWrapMapper
 * @Description RepayOrderMapper包装Dal类
 * @Date 2020/7/10 15:01
 * @Created by LZB
 */
@Mapper
public interface RepayOrderWrapMapper extends RepayOrderMapper {
    @Select({
            "select * from `bus_repay_order`",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    RepayOrder queryBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);


    @Select({
            "select * from `bus_repay_order`",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    List<RepayOrder> queryListBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);

    @Select({
            "select * from `bus_repay_order`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `status` = 'REPAY_SUCCESS' "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    List<RepayOrder> fundOrderByChannelAndOrderNoAndRepaySuc(@Param("channel") String channel, @Param("orderNo") String orderNo);

    @Select({
            "select * from `bus_repay_order`",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    RepayOrder queryByInnerSerial(@Param("innerSerial") String innerSerial);

    @Update({
            "update `bus_repay_order` set inner_serial= #{innerSerial,jdbcType=VARCHAR} ",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    int updateInnerSerialAndStatusBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("innerSerial") String innerSerial);

    @Update({
            "update `bus_repay_order` set inner_serial= #{innerSerial,jdbcType=VARCHAR} ",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int updateInnerSerialBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("orderNo") String orderNo, @Param("innerSerial") String innerSerial);

    @Update({
            "update `bus_repay_order` set message= #{message,jdbcType=VARCHAR},status= #{status,jdbcType=VARCHAR} ",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    int updateStatusAndMessageBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("status") String status, @Param("message") String message);

    @Update({
            "update `bus_repay_order` set message= #{message,jdbcType=VARCHAR},status= #{status,jdbcType=VARCHAR} ",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int updateStatusAndMessageBySerialAndChannelAndOrderNo(@Param("serial") String serial, @Param("channel") String channel, @Param("orderNo") String orderNo, @Param("status") String status, @Param("message") String message);

    @Update({
            "update `bus_repay_order` set message= #{message,jdbcType=VARCHAR},status= #{status,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR} "
    })
    int updateStatusAndMessageByInnerSerial(@Param("innerSerial") String innerSerial, @Param("status") String status, @Param("message") String message);

    @Update({
            "update `bus_repay_order` set result_info= #{resultInfo,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR} "
    })
    int updateResultInfoByInnerSerial(@Param("innerSerial") String innerSerial, @Param("resultInfo") String resultInfo);

    @Select({
            "select * from `bus_repay_order`",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    RepayOrder queryBySerialAndChannelAndOrderNo(@Param("serial") String serial, @Param("channel") String channel, @Param("orderNo") String orderNo);

    @Select({
            "select * from `bus_repay_order`",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and `order_no` = #{orderNo,jdbcType=VARCHAR} order by id desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    RepayOrder queryByCuidAndChannelAndOrderNo(@Param("cuid") String cuid, @Param("channel") String channel, @Param("orderNo") String orderNo);


    /**
     * 查询指定渠道指定订单对应还款记录
     *
     * @param channel     渠道
     * @param orderNoList 订单号
     * @return 还款记录
     */
    @Select({
            "<script>",
            "select * from `bus_repay_order`",
            "where `channel` = #{channel,jdbcType=VARCHAR}",
            "<if test=\"orderNoList != null and orderNoList.size() > 0\">",
            "  and `order_no` in ",
            "  <foreach collection=\"orderNoList\" item=\"item\" separator=\",\" open=\"(\" close=\")\">#{item,jdbcType=VARCHAR}</foreach>",
            "</if>",
            "</script>"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.RepayOrderMapper.BaseResultMap")
    List<RepayOrder> queryByChannelAndOrderNos(@Param("channel") String channel, @Param("orderNoList") List<String> orderNoList);
}
