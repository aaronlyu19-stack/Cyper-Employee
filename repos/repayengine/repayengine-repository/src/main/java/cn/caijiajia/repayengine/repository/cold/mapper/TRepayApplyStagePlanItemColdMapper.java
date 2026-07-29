package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TRepayApplyStagePlanItem;
import cn.caijiajia.repayengine.repository.query.RepayApplyStagePlanItemQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

/**
 * REQ-34526 RE大表治理：还款申请分期计划项冷库(MySQL)只读 Mapper。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface TRepayApplyStagePlanItemColdMapper {

    @Select("<script>" +
            "SELECT DISTINCT repay_apply_no FROM repay_apply_stage_plan_item " +
            "WHERE stage_order_no IN " +
            "<foreach collection='stageOrderNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            " AND uid = #{uid} " +
            " AND create_at BETWEEN #{timeStart} AND #{timeEnd} " +
            "</script>")
    List<String> findRepayApplyNosByStageOrderNo(@Param("stageOrderNoList") List<String> stageOrderNoList,
                                                 @Param("uid") String uid,
                                                 @Param("timeStart") Date timeStart,
                                                 @Param("timeEnd") Date timeEnd);

    @Select("<script>" +
            "SELECT id, repay_apply_no, uid, stage_plan_no, stage_no, stage_order_no, amount, create_at, create_by, update_at, update_by" +
            " FROM repay_apply_stage_plan_item WHERE uid = #{q.uid}" +
            "<if test='q.repayApplyNo != null'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'>" +
            " AND repay_apply_no IN <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.stageOrderNoList != null and q.stageOrderNoList.size() > 0'>" +
            " AND stage_order_no IN <foreach collection='q.stageOrderNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            " ORDER BY create_at DESC LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "RepayApplyStagePlanItemResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "repayApplyNo", column = "repay_apply_no"),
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
    List<TRepayApplyStagePlanItem> selectPageByCondition(@Param("q") RepayApplyStagePlanItemQuery query,
                                                         @Param("offset") int offset,
                                                         @Param("limit") int limit);

    @Select("<script>" +
            "SELECT COUNT(*) FROM repay_apply_stage_plan_item WHERE uid = #{q.uid}" +
            "<if test='q.repayApplyNo != null'> AND repay_apply_no = #{q.repayApplyNo} </if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() > 0'>" +
            " AND repay_apply_no IN <foreach collection='q.repayApplyNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            "<if test='q.stageOrderNoList != null and q.stageOrderNoList.size() > 0'>" +
            " AND stage_order_no IN <foreach collection='q.stageOrderNoList' item='item' open='(' separator=',' close=')'>#{item}</foreach>" +
            "</if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "</script>")
    long countByCondition(@Param("q") RepayApplyStagePlanItemQuery query);
}
