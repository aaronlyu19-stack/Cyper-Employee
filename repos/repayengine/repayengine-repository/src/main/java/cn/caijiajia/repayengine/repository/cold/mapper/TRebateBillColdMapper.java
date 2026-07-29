package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TRebateBill;
import cn.caijiajia.repayengine.repository.query.RebateBillQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * REQ-34526 RE大表治理：优惠券返现单冷库(MySQL)只读 Mapper。
 *
 * 对应冷库数据源 caijiajia.db.databases[5]（coldMysql），仅提供查询方法。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface TRebateBillColdMapper {

    @Select("<script>" +
            "SELECT COUNT(1) FROM rebate_bill " +
            "WHERE uid = #{q.uid} " +
            " AND created_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.stageOrderNo != null and q.stageOrderNo != \"\"'> AND stage_order_no = #{q.stageOrderNo} </if>" +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.rebateStatus != null and q.rebateStatus != \"\"'> AND rebate_status = #{q.rebateStatus} </if>" +
            "<if test='q.rebateBillNo != null and q.rebateBillNo != \"\"'> AND rebate_bill_no = #{q.rebateBillNo} </if>" +
            "</script>")
    long countByCondition(@Param("q") RebateBillQuery query);

    @Select("<script>" +
            "SELECT * FROM rebate_bill " +
            "WHERE uid = #{q.uid} " +
            " AND created_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.stageOrderNo != null and q.stageOrderNo != \"\"'> AND stage_order_no = #{q.stageOrderNo} </if>" +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.rebateStatus != null and q.rebateStatus != \"\"'> AND rebate_status = #{q.rebateStatus} </if>" +
            "<if test='q.rebateBillNo != null and q.rebateBillNo != \"\"'> AND rebate_bill_no = #{q.rebateBillNo} </if>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "RebateBillResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "repayApplyNo", column = "repay_apply_no"),
            @Result(property = "repaymentBillNo", column = "repayment_bill_no"),
            @Result(property = "rebateBillNo", column = "rebate_bill_no"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "stageOrderNo", column = "stage_order_no"),
            @Result(property = "stagePlanNo", column = "stage_plan_no"),
            @Result(property = "rebateType", column = "rebate_type"),
            @Result(property = "rebateAmount", column = "rebate_amount"),
            @Result(property = "rebateSwitch", column = "rebate_switch"),
            @Result(property = "rebateStatus", column = "rebate_status"),
            @Result(property = "rebateDesc", column = "rebate_desc"),
            @Result(property = "rebateSubmitDatetime", column = "rebate_submit_datetime"),
            @Result(property = "rebateResultDatetime", column = "rebate_result_datetime"),
            @Result(property = "assetBank", column = "asset_bank"),
            @Result(property = "assetId", column = "asset_id"),
            @Result(property = "payType", column = "pay_type"),
            @Result(property = "payNo", column = "pay_no"),
            @Result(property = "incomeSerialNo", column = "income_serial_no"),
            @Result(property = "extInfo", column = "ext_info"),
            @Result(property = "edtion", column = "edtion"),
            @Result(property = "createdAt", column = "created_at"),
            @Result(property = "createdBy", column = "created_by"),
            @Result(property = "updatedAt", column = "updated_at"),
            @Result(property = "updatedBy", column = "updated_by")
    })
    List<TRebateBill> selectPageByCondition(@Param("q") RebateBillQuery query,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);
}
