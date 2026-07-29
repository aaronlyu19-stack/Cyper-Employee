package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Classname LendOrderExtWrapMapper
 * @Description LendOrderExtWrapMapper
 * @Date 2020/7/10 15:01
 * @Created by LZB
 */
@Mapper
public interface LendOrderExtWrapMapper extends LendOrderExtMapper {
    @Select({
            "select * from `bus_lend_order_ext`",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order_ext`",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByInnerSerial(@Param("innerSerial") String innerSerial);

    @Select({
            "select * from `bus_lend_order_ext`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByOrderNo(@Param("orderNo") String orderNo);

    /**
     * 根据orderNo和channel查询
     *
     * @param orderNo 订单号
     * @param channel 渠道
     * @return 订单扩展记录
     */
    @Select({
            "select * from `bus_lend_order_ext`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByOrderAndChannel(@Param("orderNo") String orderNo, @Param("channel") String channel);

    @Update({
            "update `bus_lend_order_ext` set status= #{status,jdbcType=VARCHAR},message= #{message,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateStatusAndMessageByInnerSerial(@Param("innerSerial") String innerSerial, @Param("status") String status, @Param("message") String message);

    @Update({
            "update `bus_lend_order_ext` set order_no= #{orderNo,jdbcType=VARCHAR},bank= #{bank,jdbcType=VARCHAR},asset_id= #{assetId,jdbcType=VARCHAR}, " +
                    " status= #{status,jdbcType=VARCHAR},ext_info= #{extInfo,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateOrderNoAndBankAndAssetIdByInnerSerial(@Param("innerSerial") String innerSerial, @Param("orderNo") String orderNo,
                                                    @Param("bank") String bank, @Param("assetId") String assetId,
                                                    @Param("status") String status,@Param("extInfo") String extInfo);
    @Update({
            "update `bus_lend_order_ext` set equity_order_no= #{equityOrderNo,jdbcType=VARCHAR} where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateEquityOrderNoAndBankAndAssetIdByInnerSerial(@Param("innerSerial") String innerSerial, @Param("equityOrderNo") String equityOrderNo);

    @Update({
            "update `bus_lend_order_ext` set status= #{status,jdbcType=VARCHAR},message= #{message,jdbcType=VARCHAR},ext_info= #{extInfo,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateStatusAndMessageAndExtInfoByInnerSerial(@Param("innerSerial") String innerSerial, @Param("status") String status,
                                            @Param("message") String message,@Param("extInfo") String extInfo);

    @Update({
            "update `bus_lend_order_ext` set order_no= #{orderNo,jdbcType=VARCHAR},first_order_no= #{firstOrderNo,jdbcType=VARCHAR},status= #{status,jdbcType=VARCHAR} ",
            "where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateOrderNoAndFirstOrderNoAndStatusByInnerSerial(@Param("innerSerial") String innerSerial, @Param("orderNo") String orderNo, @Param("firstOrderNo") String firstOrderNo, @Param("status") String status);
    
    @Update({
        "update `bus_lend_order_ext` set order_no= #{orderNo,jdbcType=VARCHAR},",
        " first_order_no = #{firstOrderNo,jdbcType=VARCHAR},",
        " status = #{status,jdbcType=VARCHAR},  message= #{message,jdbcType=VARCHAR}, ",
        " ext_info = #{extInfo,jdbcType=VARCHAR}, bank = #{bank,jdbcType=VARCHAR}, ",
        " asset_id = #{assetId,jdbcType=VARCHAR}",
        " where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateOrderNoAndFirstOrderNoAndStatusAndmsgAndextInfAndBankAndAssetIdByInerSerial(
    		@Param("innerSerial") String innerSerial, 
    		@Param("orderNo") String orderNo, 
    		@Param("firstOrderNo") String firstOrderNo, 
    		@Param("status") String status,
    		@Param("message") String message, 
    		@Param("extInfo") String extInfo,
    		@Param("bank") String bank,
    		@Param("assetId") String assetId);

    @Update({
            "update `bus_lend_order_ext` set bank = #{bank,jdbcType=VARCHAR}, ",
            " asset_id = #{assetId,jdbcType=VARCHAR}",
            " where `inner_serial` = #{innerSerial,jdbcType=VARCHAR}"
    })
    int updateBankInfoByInerSerial(
            @Param("innerSerial") String innerSerial,
            @Param("bank") String bank,
            @Param("assetId") String assetId);


    @Select({
            "select distinct order_no from `bus_lend_order_ext`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and DATE_FORMAT(updated_at,'%Y%m%d')= #{batchNo,jdbcType=VARCHAR} and status = #{status,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<String> queryLendOrdersByChannelAndBatchNo(@Param("channel") String channel ,
                                                    @Param("batchNo") String batchNo,
                                                    @Param("status") String status
    );

    @Select({
            "select distinct order_no from `bus_lend_order_ext`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and DATE_FORMAT(updated_at,'%Y%m%d')= #{batchNo,jdbcType=VARCHAR} and status = #{status,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    List<LendOrderExt> queryLendOrderExtsByChannelAndBatchNo(@Param("channel") String channel ,
                                                    @Param("batchNo") String batchNo,
                                                    @Param("status") String status
    );
    @Select({
            "select * from `bus_lend_order_ext`",
            "where `channel_equity_order_no` = #{channelEquityOrderNo,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByChannelEquityOrderNoAndChannel( @Param("channelEquityOrderNo")String channelEquityOrderNo,  @Param("channel")String channel);

    @Select({
            "select * from `bus_lend_order_ext`",
            "where `channel_equity_order_no` = #{channelEquityOrderNo,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByChannelEquityOrderNo( @Param("channelEquityOrderNo")String channelEquityOrderNo);


    @Select({
            "select * from `bus_lend_order_ext`",
            "where `equity_order_no` = #{equityOrderNo,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryExtByEquityOrderNo( @Param("equityOrderNo")String equityOrderNo);


    @Select({
            "select * from `bus_lend_order_ext`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and uid = #{uid,jdbcType=VARCHAR} and status = #{status,jdbcType=VARCHAR} order by updated_at desc limit 1"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    LendOrderExt queryEquityLendOrdersByChannelAndUid(@Param("channel") String channel ,
                                                    @Param("uid") String uid,
                                                    @Param("status") String status
    );

    /**
     * 查询渠道下指定流水号的放款订单
     *
     * @param channel    渠道
     * @param serialList 流水号
     * @return 放款订单
     */
    @Select({
            "<script>",
            "select * from `bus_lend_order_ext`",
            "where `channel` = #{channel,jdbcType=VARCHAR}",
            "<if test=\"serialList != null and serialList.size() > 0\">",
            "  and `serial` in ",
            "  <foreach collection=\"serialList\" item=\"item\" separator=\",\" open=\"(\" close=\")\">#{item,jdbcType=VARCHAR}</foreach>",
            "</if>",
            "</script>"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderExtMapper.BaseResultMap")
    List<LendOrderExt> selectByChannelAndSerials(@Param("channel") String channel, @Param("serialList") List<String> serialList);
}
