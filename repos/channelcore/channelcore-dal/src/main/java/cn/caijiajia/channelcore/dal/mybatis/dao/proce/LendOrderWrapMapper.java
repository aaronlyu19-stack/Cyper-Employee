package cn.caijiajia.channelcore.dal.mybatis.dao.proce;

import cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

/**
 * @Classname LendOrderWrapMapper
 * @Description LendOrderMapper包装Dal类
 * @Date 2020/7/10 15:01
 * @Created by LZB
 */
@Mapper
public interface LendOrderWrapMapper extends LendOrderMapper {
    @Select({
            "select * from `bus_lend_order`",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    LendOrder queryBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    LendOrder queryByOrderNoAndChannel(@Param("orderNo") String orderNo, @Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order`",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    LendOrder queryByOrderNo(@Param("orderNo") String orderNo);

    @Select({
            "select * from `bus_lend_order`",
            "where `uid` = #{uid,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLendingOrdersByUid(@Param("uid") String uid);

    @Select({
            "select * from bus_lend_order where uid = #{uid,jdbcType=VARCHAR} and channel = #{channel,jdbcType=VARCHAR} ",
            " and loan_status = 'LEND_SUCCESS' order by id asc "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> findAllByLendingOrderASC(@Param("uid") String uid, @Param("channel") String channel);

    @Select({
            "select * from bus_lend_order where uid = #{uid,jdbcType=VARCHAR} and channel = #{channel,jdbcType=VARCHAR} ",
            " and loan_status in('CREATED','PROCESSING') order by id desc "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> findProcessingOrder(@Param("uid") String uid, @Param("channel") String channel);

    @Update({
            "update `bus_lend_order` set order_no= #{orderNo,jdbcType=VARCHAR},loan_status= #{loanStatus,jdbcType=VARCHAR} ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `serial` = #{serial,jdbcType=VARCHAR} "
    })
    int updateOrderNoAndStatusBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("orderNo") String orderNo, @Param("loanStatus") String loanStatus);

    @Update({
            "update `bus_lend_order` set order_no= #{orderNo,jdbcType=VARCHAR},",
            " loan_status= #{loanStatus,jdbcType=VARCHAR}, ",
            " lent_time= #{lentTime,jdbcType=TIMESTAMP}, ",
            " message= #{message,jdbcType=VARCHAR} ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `serial` = #{serial,jdbcType=VARCHAR} "
    })
    int updateOrderNoAndLoanStatusAndMsgByChannelAndSerial(@Param("serial") String serial, @Param("channel") String channel, @Param("orderNo") String orderNo, @Param("loanStatus") String loanStatus,
                                                           @Param("message") String message, @Param("lentTime") Date lentTime);

    @Update({
            "update `bus_lend_order` set message= #{message,jdbcType=VARCHAR},loan_status= #{loanStatus,jdbcType=VARCHAR} ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `serial` = #{serial,jdbcType=VARCHAR} "
    })
    int updateStatusAndMessageBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("loanStatus") String status, @Param("message") String message);

    @Update({
            "update `bus_lend_order` set message= #{message,jdbcType=VARCHAR},loan_status= #{loanStatus,jdbcType=VARCHAR},audit_status= #{auditStatus,jdbcType=VARCHAR} ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `serial` = #{serial,jdbcType=VARCHAR} "
    })
    int updateStatusAndAuditStatusAndMessageBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel, @Param("loanStatus") String status, @Param("auditStatus") String auditStatus, @Param("message") String message);


    @Update({
            "update `bus_lend_order` set message= #{message,jdbcType=VARCHAR},loan_status= #{loanStatus,jdbcType=VARCHAR} ",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int updateStatusAndMessageByOrderNo(@Param("orderNo") String orderNo, @Param("loanStatus") String status, @Param("message") String message);

    @Update({
            "update `bus_lend_order` set message= '已还清',loan_status= 'PAY_OFF' ,pay_off_time= #{payOffTime,jdbcType=TIMESTAMP}",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int payOffByOrderNo(@Param("orderNo") String orderNo, @Param("payOffTime") Date payOffTime);

    @Update({
            "update `bus_lend_order` set  audit_status= #{auditStatus,jdbcType=VARCHAR} ",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int updateAuditStatusByOrderNo(@Param("orderNo") String orderNo, @Param("auditStatus") String auditStatus);

    @Update({
            "update `bus_lend_order` set  ext_info = #{extInfo,jdbcType=VARCHAR} ",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int updateExtInfoByOrderNo(@Param("orderNo") String orderNo, @Param("extInfo") String extInfo);

    @Select({
            "select * from `bus_lend_order`",
            "where `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLendOrdersByChannel(@Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `loan_status` = #{loanStatus,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLendOrdersByChannelAndLoanStatus(@Param("channel") String channel,
                                                          @Param("loanStatus") String loanStatus);

    @Select({
            "select distinct order_no from `bus_lend_order`",
            "where `channel` = #{channel,jdbcType=VARCHAR} and DATE_FORMAT(created_at,'%Y%m%d')= #{batchNo,jdbcType=VARCHAR} and loan_status in ('LEND_SUCCESS','PAY_OFF') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<String> queryLendOrdersByChannelAndBatchNo(@Param("channel") String channel,
                                                    @Param("batchNo") String batchNo
    );

    @Select({
            "select * from `bus_lend_order`",
            "where   `loan_status` = #{loanStatus,jdbcType=VARCHAR} "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLendOrdersLoanStatus(@Param("loanStatus") String loanStatus);

    @Select({
            " <script> " +
                    " select * from bus_lend_order where loan_status = 'LEND_SUCCESS' " +
                    " <if test=\" channel != null \" > " +
                    " and channel = #{channel} </if> " +
                    " <if test=\" beginTime != null and endTime != null \" > " +
                    " and created_at between #{beginTime} and #{endTime} </if> " +
                    " order by id asc </script> "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> findAllByChannelOrCreatedTimePageDescId(
            @Param("channel") String channel, @Param("beginTime") Date beginTime,
            @Param("endTime") Date endTime);

    @Select({
            "select * from `bus_lend_order`",
            "where `uid` = #{uid,jdbcType=VARCHAR} and loan_status in ('LEND_SUCCESS','PAY_OFF','EXCEED') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLentOrdersByUid(@Param("uid") String uid);

    @Select({
            "select * from `bus_lend_order`",
            "where `uid` = #{uid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} and loan_status in ('LEND_SUCCESS','PAY_OFF','EXCEED') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLentOrdersByUidAndChannel(@Param("uid") String uid, @Param("channel") String channel);

    @Update({
            "update `bus_lend_order` set message= '已逾期',loan_status= 'EXCEED'",
            "where `order_no` = #{orderNo,jdbcType=VARCHAR}"
    })
    int overdueOrderNo(@Param("orderNo") String orderNo);


    @Update({
            "update `bus_lend_order` set order_no= #{orderNo,jdbcType=VARCHAR},loan_status= #{loanStatus,jdbcType=VARCHAR},audit_status= #{auditStatus,jdbcType=VARCHAR} ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and `serial` = #{serial,jdbcType=VARCHAR} "
    })
    void updateOrderNoAndStatusAndAuditStatusBySerialAndChannel(String serial, String channel, String orderNo, String status, String auditStatus);

    @Select({
            "select * from `bus_lend_order` ",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and loan_status in  ('LEND_SUCCESS','EXCEED') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryUnPayOffOrdersByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order` ",
            "where `cuid` = #{cuid,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and loan_status in ('LEND_SUCCESS','PAY_OFF','EXCEED') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryLendSuccessOrdersByCuidAndChannel(@Param("cuid") String cuid, @Param("channel") String channel);

    @Select({
            "select * from `bus_lend_order` ",
            "where `channel` = #{channel,jdbcType=VARCHAR} and loan_status = #{loanStatus,jdbcType=VARCHAR} " +
                    "and created_at between #{startTime} and #{endTime}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryByChannelAndLoanStatusAndStartAndEndTime(@Param("channel") String channel, @Param("loanStatus") String loanStatus,
                                                                  @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    @Select({
            "select * from `bus_lend_order` ",
            "where `serial` = #{serial,jdbcType=VARCHAR} and `channel` = #{channel,jdbcType=VARCHAR} " +
                    "and loan_status in ('LEND_SUCCESS','PAY_OFF','EXCEED') "
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    LendOrder queryLendSuccessOrdersBySerialAndChannel(@Param("serial") String serial, @Param("channel") String channel);

    /**
     * 查询用户所有借款纪录
     *
     * @param channel 渠道
     * @param uid     用户ID
     * @return 用户所有借款纪录
     */
    @Select({
            "select * from `bus_lend_order`",
            "where `uid` = #{uid} and `channel` = #{channel,jdbcType=VARCHAR}"
    })
    @ResultMap("cn.caijiajia.channelcore.dal.mybatis.dao.LendOrderMapper.BaseResultMap")
    List<LendOrder> queryByChannelAndUid(@Param("channel") String channel, @Param("uid") String uid);
}
