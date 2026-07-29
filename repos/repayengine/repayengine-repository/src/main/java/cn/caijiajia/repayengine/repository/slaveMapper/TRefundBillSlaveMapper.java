package cn.caijiajia.repayengine.repository.slaveMapper;

import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.dto.TRefundBillExample;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface TRefundBillSlaveMapper {
    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int countByExample(TRefundBillExample example);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int deleteByExample(TRefundBillExample example);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    @Delete({
        "delete from `refund_bill`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    @Insert({
        "insert into `refund_bill` (`id`, `repay_apply_no`, ",
        "`repayent_bill_no`, `refund_bill_no`, ",
        "`uid`, `stage_order_no`, ",
        "`refund_type`, `refund_amount`, ",
        "`refund_switch`, `refund_status`, ",
        "`refund_desc`, `pay_off_datetime`, ",
        "`refund_submit_datetime`, `refund_result_datetime`, ",
        "`asset_bank`, `asset_id`, ",
        "`pay_type`, `card_no`, ",
        "`income_serial_no`, `refund_xamount`, ",
        "`refund_yamount`, `ext_info`, ",
        "`edtion`, `create_at`, ",
        "`create_by`, `update_at`, ",
        "`update_by`)",
        "values (#{id,jdbcType=BIGINT}, #{repayApplyNo,jdbcType=VARCHAR}, ",
        "#{repayentBillNo,jdbcType=VARCHAR}, #{refundBillNo,jdbcType=VARCHAR}, ",
        "#{uid,jdbcType=VARCHAR}, #{stageOrderNo,jdbcType=VARCHAR}, ",
        "#{refundType,jdbcType=VARCHAR}, #{refundAmount,jdbcType=INTEGER}, ",
        "#{refundSwitch,jdbcType=VARCHAR}, #{refundStatus,jdbcType=VARCHAR}, ",
        "#{refundDesc,jdbcType=VARCHAR}, #{payOffDatetime,jdbcType=TIMESTAMP}, ",
        "#{refundSubmitDatetime,jdbcType=TIMESTAMP}, #{refundResultDatetime,jdbcType=TIMESTAMP}, ",
        "#{assetBank,jdbcType=VARCHAR}, #{assetId,jdbcType=VARCHAR}, ",
        "#{payType,jdbcType=VARCHAR}, #{cardNo,jdbcType=VARCHAR}, ",
        "#{incomeSerialNo,jdbcType=VARCHAR}, #{refundXamount,jdbcType=INTEGER}, ",
        "#{refundYamount,jdbcType=INTEGER}, #{extInfo,jdbcType=CHAR}, ",
        "#{edtion,jdbcType=INTEGER}, #{createAt,jdbcType=TIMESTAMP}, ",
        "#{createBy,jdbcType=VARCHAR}, #{updateAt,jdbcType=TIMESTAMP}, ",
        "#{updateBy,jdbcType=VARCHAR})"
    })
    int insert(TRefundBill record);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int insertSelective(TRefundBill record);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    List<TRefundBill> selectByExample(TRefundBillExample example);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    @Select({
        "select",
        "`id`, `repay_apply_no`, `repayent_bill_no`, `refund_bill_no`, `uid`, `stage_order_no`, ",
        "`refund_type`, `refund_amount`, `refund_switch`, `refund_status`, `refund_desc`, ",
        "`pay_off_datetime`, `refund_submit_datetime`, `refund_result_datetime`, `asset_bank`, ",
        "`asset_id`, `pay_type`, `card_no`, `income_serial_no`, `refund_xamount`, `refund_yamount`, ",
        "`ext_info`, `edtion`, `create_at`, `create_by`, `update_at`, `update_by`",
        "from `refund_bill`",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    TRefundBill selectByPrimaryKey(Long id);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int updateByExampleSelective(@Param("record") TRefundBill record, @Param("example") TRefundBillExample example);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int updateByExample(@Param("record") TRefundBill record, @Param("example") TRefundBillExample example);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    int updateByPrimaryKeySelective(TRefundBill record);

    /**
     * 
     * This method corresponds to the database table refund_bill
     *
     * @mbggenerated
     */
    @Update({
        "update `refund_bill`",
        "set `repay_apply_no` = #{repayApplyNo,jdbcType=VARCHAR},",
          "`repayent_bill_no` = #{repayentBillNo,jdbcType=VARCHAR},",
          "`refund_bill_no` = #{refundBillNo,jdbcType=VARCHAR},",
          "`uid` = #{uid,jdbcType=VARCHAR},",
          "`stage_order_no` = #{stageOrderNo,jdbcType=VARCHAR},",
          "`refund_type` = #{refundType,jdbcType=VARCHAR},",
          "`refund_amount` = #{refundAmount,jdbcType=INTEGER},",
          "`refund_switch` = #{refundSwitch,jdbcType=VARCHAR},",
          "`refund_status` = #{refundStatus,jdbcType=VARCHAR},",
          "`refund_desc` = #{refundDesc,jdbcType=VARCHAR},",
          "`pay_off_datetime` = #{payOffDatetime,jdbcType=TIMESTAMP},",
          "`refund_submit_datetime` = #{refundSubmitDatetime,jdbcType=TIMESTAMP},",
          "`refund_result_datetime` = #{refundResultDatetime,jdbcType=TIMESTAMP},",
          "`asset_bank` = #{assetBank,jdbcType=VARCHAR},",
          "`asset_id` = #{assetId,jdbcType=VARCHAR},",
          "`pay_type` = #{payType,jdbcType=VARCHAR},",
          "`card_no` = #{cardNo,jdbcType=VARCHAR},",
          "`income_serial_no` = #{incomeSerialNo,jdbcType=VARCHAR},",
          "`refund_xamount` = #{refundXamount,jdbcType=INTEGER},",
          "`refund_yamount` = #{refundYamount,jdbcType=INTEGER},",
          "`ext_info` = #{extInfo,jdbcType=CHAR},",
          "`edtion` = #{edtion,jdbcType=INTEGER},",
          "`create_at` = #{createAt,jdbcType=TIMESTAMP},",
          "`create_by` = #{createBy,jdbcType=VARCHAR},",
          "`update_at` = #{updateAt,jdbcType=TIMESTAMP},",
          "`update_by` = #{updateBy,jdbcType=VARCHAR}",
        "where `id` = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(TRefundBill record);

    Long getTotalAmount(TRefundBillExample example);
}