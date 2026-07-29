package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepaymentStagePlanItemQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：分期计划项冷库(MySQL)只读 Mapper。
 *
 * @author wangtaotao
 * @date 2026-04-22
 */
@Mapper
public interface TRepaymentStagePlanItemColdMapper {

    @Select("<script>" +
            "SELECT id, repayment_bill_no, uid, stage_plan_no, stage_no, stage_order_no, amount," +
            " create_at, create_by, update_at, update_by" +
            " FROM repayment_stage_plan_item WHERE uid = #{q.uid}" +
            "<if test='q.repaymentBillNo != null'> AND repayment_bill_no = #{q.repaymentBillNo} </if>" +
            "<if test='q.repaymentBillNoList != null and q.repaymentBillNoList.size() > 0'>" +
            " AND repayment_bill_no IN <foreach collection='q.repaymentBillNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.stageOrderNoList != null and q.stageOrderNoList.size() > 0'>" +
            " AND stage_order_no IN <foreach collection='q.stageOrderNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            " ORDER BY create_at DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "RepaymentStagePlanItemResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "repaymentBillNo", column = "repayment_bill_no"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "stagePlanNo", column = "stage_plan_no"),
            @Result(property = "stageNo", column = "stage_no"),
            @Result(property = "stageOrderNo", column = "stage_order_no"),
            @Result(property = "amount", column = "amount"),
            @Result(property = "createAt", column = "create_at"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "updateAt", column = "update_at"),
            @Result(property = "updateBy", column = "update_by")
    })
    List<TRepaymentStagePlanItem> selectPageByCondition(@Param("q") RepaymentStagePlanItemQuery query,
                                                        @Param("offset") int offset,
                                                        @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM repayment_stage_plan_item WHERE uid = #{q.uid}" +
            "<if test='q.repaymentBillNo != null'> AND repayment_bill_no = #{q.repaymentBillNo} </if>" +
            "<if test='q.repaymentBillNoList != null and q.repaymentBillNoList.size() > 0'>" +
            " AND repayment_bill_no IN <foreach collection='q.repaymentBillNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.stageOrderNoList != null and q.stageOrderNoList.size() > 0'>" +
            " AND stage_order_no IN <foreach collection='q.stageOrderNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "</script>")
    long countByCondition(@Param("q") RepaymentStagePlanItemQuery query);

    @Select("<script>" +
            "SELECT id, repayment_bill_no, uid, stage_plan_no, stage_no, stage_order_no, amount," +
            " create_at, create_by, update_at, update_by" +
            " FROM repayment_stage_plan_item WHERE uid = #{uid}" +
            "<if test='repaymentBillNoList != null and repaymentBillNoList.size() > 0'>" +
            " AND repayment_bill_no IN <foreach collection='repaymentBillNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            " AND create_at BETWEEN #{timeStart} AND #{timeEnd} " +
            "</script>")
    @ResultMap("RepaymentStagePlanItemResultMap")
    List<TRepaymentStagePlanItem> selectAllByRepaymentBillNos(@Param("repaymentBillNoList") List<String> repaymentBillNoList,
                                                              @Param("uid") String uid,
                                                              @Param("timeStart") Date timeStart,
                                                              @Param("timeEnd") Date timeEnd);

    /**
     * 按 uid、还款账单号列表和创建时间范围查询还款计划明细冷数据。
     *
     * <p>用于扣款单结果补充字段，调用方必须保证 uid、timeStart、timeEnd 非空，
     * 避免对冷库存储发起无用户或无时间范围的大扫描。
     *
     * @param repaymentBillNoList 还款账单号列表
     * @param uid 用户 ID
     * @param timeStart 创建时间下界（含）
     * @param timeEnd 创建时间上界（含）
     * @return 匹配的还款计划明细列表
     */
    @Select("<script>" +
            "SELECT id, repayment_bill_no, uid, stage_plan_no, stage_no, stage_order_no, amount," +
            " create_at, create_by, update_at, update_by" +
            " FROM repayment_stage_plan_item WHERE uid = #{uid}" +
            " AND repayment_bill_no IN <foreach collection='repaymentBillNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            " AND create_at BETWEEN #{timeStart} AND #{timeEnd} " +
            " ORDER BY create_at DESC" +
            "</script>")
    @ResultMap("RepaymentStagePlanItemResultMap")
    List<TRepaymentStagePlanItem> selectAllByRepaymentBillNosForEnrich(@Param("repaymentBillNoList") List<String> repaymentBillNoList,
                                                                       @Param("uid") String uid,
                                                                       @Param("timeStart") Date timeStart,
                                                                       @Param("timeEnd") Date timeEnd);
}
