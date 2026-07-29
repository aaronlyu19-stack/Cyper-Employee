package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TDeductBill;
import cn.caijiajia.repayengine.repository.query.DeductBillQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * REQ-34526 RE大表治理：扣款单冷库(MySQL)只读 Mapper。
 *
 * 对应冷库数据源 caijiajia.db.databases[5]（coldMysql），仅提供查询方法。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface TDeductBillColdMapper {

    @Select("<script>" +
            "SELECT COUNT(1) FROM deduct_bill " +
            "WHERE uid = #{q.uid} " +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "</script>")
    long countByCondition(@Param("q") DeductBillQuery query);

    @Select("<script>" +
            "SELECT * FROM deduct_bill " +
            "WHERE uid = #{q.uid} " +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.repayApplyNo != null and q.repayApplyNo != \"\"'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'> AND repay_apply_no IN " +
            "  <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "ORDER BY create_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "DeductBillResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "deductBillNo", column = "deduct_bill_no"),
            @Result(property = "deductBillType", column = "deduct_bill_type"),
            @Result(property = "payChannel", column = "pay_channel"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "repayApplyNo", column = "repay_apply_no"),
            @Result(property = "repaymentBillNo", column = "repayment_bill_no"),
            @Result(property = "deductAmount", column = "deduct_amount"),
            @Result(property = "realDeductAmount", column = "real_deduct_amount"),
            @Result(property = "deductStatus", column = "deduct_status"),
            @Result(property = "deductDesc", column = "deduct_desc"),
            @Result(property = "assetBank", column = "asset_bank"),
            @Result(property = "payType", column = "pay_type"),
            @Result(property = "payInstrumentNo", column = "pay_instrument_no"),
            @Result(property = "incomeSerialNo", column = "income_serial_no"),
            @Result(property = "deductSeqNo", column = "deduct_seq_no"),
            @Result(property = "extInfo", column = "ext_info"),
            @Result(property = "edtion", column = "edtion"),
            @Result(property = "createAt", column = "create_at"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "updateAt", column = "update_at"),
            @Result(property = "updateBy", column = "update_by")
    })
    List<TDeductBill> selectPageByCondition(@Param("q") DeductBillQuery query,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);
}
