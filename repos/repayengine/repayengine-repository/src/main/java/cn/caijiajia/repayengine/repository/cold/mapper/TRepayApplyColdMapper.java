package cn.caijiajia.repayengine.repository.cold.mapper;

import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.repository.query.RepayApplyQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.ResultMap;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * REQ-34526 RE大表治理:还款申请记录冷库(MySQL)只读 Mapper。
 *
 * 对应冷库数据源 caijiajia.db.databases[5](coldMysql),仅提供查询方法。
 * 条件与 RepayApplyServiceImpl.getByDef 对齐,由 Repository 层以
 * {@link RepayApplyQuery} 传入。
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface TRepayApplyColdMapper {

    String BASE_COLUMNS = "id, repay_apply_no, uid, biz_serial, repay_type, repay_status, repay_way, " +
            "repay_amount, repay_success_amount, repay_failure_amount, repay_lock_serial, favor_items, " +
            "status_desc, repay_tag, ext_field, edtion, request_source, create_at, create_by, update_at, update_by";

    @Select("<script>" +
            "SELECT COUNT(1) FROM repay_apply " +
            "WHERE uid = #{q.uid} " +
            "<if test='q.lastId != null and q.lastId &gt; 0'> AND id &lt; #{q.lastId} </if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.repayTypeList != null and q.repayTypeList.size() &gt; 0'>" +
            "  AND repay_type IN <foreach collection='q.repayTypeList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayStatusList != null and q.repayStatusList.size() &gt; 0'>" +
            "  AND repay_status IN <foreach collection='q.repayStatusList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayWayList != null and q.repayWayList.size() &gt; 0'>" +
            "  AND repay_way IN <foreach collection='q.repayWayList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.requestSourceList != null and q.requestSourceList.size() &gt; 0'>" +
            "  AND request_source IN <foreach collection='q.requestSourceList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.unRequestSourceList != null and q.unRequestSourceList.size() &gt; 0'>" +
            "  AND request_source NOT IN <foreach collection='q.unRequestSourceList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() &gt; 0'>" +
            "  AND repay_apply_no IN <foreach collection='q.repayApplyNoList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "</script>")
    long countByCondition(@Param("q") RepayApplyQuery query);

    @Select("<script>" +
            "SELECT " + BASE_COLUMNS + " FROM repay_apply " +
            "WHERE uid = #{q.uid} " +
            "<if test='q.lastId != null and q.lastId &gt; 0'> AND id &lt; #{q.lastId} </if>" +
            " AND create_at BETWEEN #{q.timeStart} AND #{q.timeEnd} " +
            "<if test='q.repayTypeList != null and q.repayTypeList.size() &gt; 0'>" +
            "  AND repay_type IN <foreach collection='q.repayTypeList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayStatusList != null and q.repayStatusList.size() &gt; 0'>" +
            "  AND repay_status IN <foreach collection='q.repayStatusList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayWayList != null and q.repayWayList.size() &gt; 0'>" +
            "  AND repay_way IN <foreach collection='q.repayWayList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.requestSourceList != null and q.requestSourceList.size() &gt; 0'>" +
            "  AND request_source IN <foreach collection='q.requestSourceList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.unRequestSourceList != null and q.unRequestSourceList.size() &gt; 0'>" +
            "  AND request_source NOT IN <foreach collection='q.unRequestSourceList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "<if test='q.repayApplyNoList != null and q.repayApplyNoList.size() &gt; 0'>" +
            "  AND repay_apply_no IN <foreach collection='q.repayApplyNoList' item='it' open='(' separator=',' close=')'>#{it}</foreach>" +
            "</if>" +
            "ORDER BY create_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    @Results(id = "RepayApplyResultMap", value = {
            @Result(property = "id", column = "id", id = true),
            @Result(property = "repayApplyNo", column = "repay_apply_no"),
            @Result(property = "uid", column = "uid"),
            @Result(property = "bizSerial", column = "biz_serial"),
            @Result(property = "repayType", column = "repay_type"),
            @Result(property = "repayStatus", column = "repay_status"),
            @Result(property = "repayWay", column = "repay_way"),
            @Result(property = "repayAmount", column = "repay_amount"),
            @Result(property = "repaySuccessAmount", column = "repay_success_amount"),
            @Result(property = "repayFailureAmount", column = "repay_failure_amount"),
            @Result(property = "repayLockSerial", column = "repay_lock_serial"),
            @Result(property = "favorItems", column = "favor_items"),
            @Result(property = "statusDesc", column = "status_desc"),
            @Result(property = "repayTag", column = "repay_tag"),
            @Result(property = "extField", column = "ext_field"),
            @Result(property = "edtion", column = "edtion"),
            @Result(property = "requestSource", column = "request_source"),
            @Result(property = "createAt", column = "create_at"),
            @Result(property = "createBy", column = "create_by"),
            @Result(property = "updateAt", column = "update_at"),
            @Result(property = "updateBy", column = "update_by")
    })
    List<TRepayApply> selectPageByCondition(@Param("q") RepayApplyQuery query,
                                            @Param("offset") int offset,
                                            @Param("limit") int limit);

    @Select("SELECT " + BASE_COLUMNS + " FROM repay_apply WHERE repay_apply_no = #{repayApplyNo} AND uid = #{uid}")
    @ResultMap("RepayApplyResultMap")
    TRepayApply selectByRepayApplyNo(@Param("uid") String uid,
                                     @Param("repayApplyNo") String repayApplyNo);
}
