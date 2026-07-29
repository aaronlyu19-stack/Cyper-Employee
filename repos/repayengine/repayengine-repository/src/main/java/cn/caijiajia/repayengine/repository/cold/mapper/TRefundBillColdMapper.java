package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TRefundBill;
import cn.caijiajia.repayengine.repository.query.RefundBillQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * REQ-34526 RE大表治理：提前结清返现单冷库(MySQL)只读 Mapper。
 *
 * 对应冷库数据源 caijiajia.db.databases[5]（coldMysql），仅提供查询方法。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface TRefundBillColdMapper {

    @Select("<script>" +
            "SELECT COUNT(1) FROM refund_bill " +
            "WHERE uid = #{q.uid} " +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.refundSubmitDatetimeStart != null'> AND refund_submit_datetime &gt;= #{q.refundSubmitDatetimeStart} </if>" +
            "<if test='q.refundSubmitDatetimeEnd != null'> AND refund_submit_datetime &lt;= #{q.refundSubmitDatetimeEnd} </if>" +
            "<if test='q.stageOrderNo != null and q.stageOrderNo != \"\"'> AND stage_order_no = #{q.stageOrderNo} </if>" +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.refundStatus != null and q.refundStatus != \"\"'> AND refund_status = #{q.refundStatus} </if>" +
            "<if test='q.refundBillNo != null and q.refundBillNo != \"\"'> AND refund_bill_no = #{q.refundBillNo} </if>" +
            "<if test='q.refundType != null and q.refundType != \"\"'> AND refund_type = #{q.refundType} </if>" +
            "</script>")
    long countByCondition(@Param("q") RefundBillQuery query);

    @Select("<script>" +
            "SELECT * FROM refund_bill " +
            "WHERE uid = #{q.uid} " +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.refundSubmitDatetimeStart != null'> AND refund_submit_datetime &gt;= #{q.refundSubmitDatetimeStart} </if>" +
            "<if test='q.refundSubmitDatetimeEnd != null'> AND refund_submit_datetime &lt;= #{q.refundSubmitDatetimeEnd} </if>" +
            "<if test='q.stageOrderNo != null and q.stageOrderNo != \"\"'> AND stage_order_no = #{q.stageOrderNo} </if>" +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.refundStatus != null and q.refundStatus != \"\"'> AND refund_status = #{q.refundStatus} </if>" +
            "<if test='q.refundBillNo != null and q.refundBillNo != \"\"'> AND refund_bill_no = #{q.refundBillNo} </if>" +
            "<if test='q.refundType != null and q.refundType != \"\"'> AND refund_type = #{q.refundType} </if>" +
            "ORDER BY create_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "RefundBillResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "repayApplyNo", column = "repay_apply_no"),
            @Result(property = "repayentBillNo", column = "repayent_bill_no"),
            @Result(property = "refundBillNo", column = "refund_bill_no"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "stageOrderNo", column = "stage_order_no"),
            @Result(property = "refundType", column = "refund_type"),
            @Result(property = "refundAmount", column = "refund_amount"),
            @Result(property = "refundSwitch", column = "refund_switch"),
            @Result(property = "refundStatus", column = "refund_status"),
            @Result(property = "refundDesc", column = "refund_desc"),
            @Result(property = "payOffDatetime", column = "pay_off_datetime"),
            @Result(property = "refundSubmitDatetime", column = "refund_submit_datetime"),
            @Result(property = "refundResultDatetime", column = "refund_result_datetime"),
            @Result(property = "assetBank", column = "asset_bank"),
            @Result(property = "assetId", column = "asset_id"),
            @Result(property = "payType", column = "pay_type"),
            @Result(property = "cardNo", column = "card_no"),
            @Result(property = "incomeSerialNo", column = "income_serial_no"),
            @Result(property = "refundXamount", column = "refund_xamount"),
            @Result(property = "refundYamount", column = "refund_yamount"),
            @Result(property = "extInfo", column = "ext_info"),
            @Result(property = "edtion", column = "edtion"),
            @Result(property = "createAt", column = "create_at"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "updateAt", column = "update_at"),
            @Result(property = "updateBy", column = "update_by")
    })
    List<TRefundBill> selectPageByCondition(@Param("q") RefundBillQuery query,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);
}
