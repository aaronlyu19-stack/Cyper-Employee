package cn.caijiajia.repayengine.repository.mapper;

import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import cn.caijiajia.repayengine.repository.dto.SoldRepaySuccessStatistics;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;
import java.util.List;

/**
 * 出让订单还款记录 Mapper (通用DAO)
 * @author Claude Code
 * @date 2026-03-13
 */
@Mapper
public interface TSoldRepayApplyMapper extends BaseMapper<TSoldRepayApply> {

    /**
     * 根据条件分页查询记录列表
     * @param uid 用户ID
     * @param bizSerial 业务流水号(可选)
     * @param orderNoList 订单号列表(可选)
     * @param offset 偏移量
     * @param limit 查询数量
     * @return 记录列表
     */
    @Select("<script>" +
            "SELECT " +
            "  id, " +
            "  repay_apply_no AS repayApplyNo, " +
            "  uid, " +
            "  order_no AS orderNo, " +
            "  biz_serial AS bizSerial, " +
            "  biz_code AS bizCode, " +
            "  biz_code_name AS bizCodeName, " +
            "  repay_amount AS repayAmount, " +
            "  repay_status AS repayStatus, " +
            "  status_desc AS statusDesc, " +
            "  repay_way AS repayWay, " +
            "  bank_card_id AS bankCardId, " +
            "  payment_serial AS paymentSerial, " +
            "  ext_field AS extField, " +
            "  request_source AS requestSource, " +
            "  created_at AS createdAt, " +
            "  created_by AS createdBy, " +
            "  updated_at AS updatedAt, " +
            "  updated_by AS updatedBy " +
            "FROM sold_repay_apply " +
            "WHERE uid = #{uid} " +
            "<if test='bizSerial != null and bizSerial != \"\"'>" +
            "  AND biz_serial = #{bizSerial} " +
            "</if>" +
            "<if test='orderNoList != null and orderNoList.size() > 0'>" +
            "  AND order_no IN " +
            "  <foreach collection='orderNoList' item='orderNo' open='(' separator=',' close=')'>" +
            "    #{orderNo}" +
            "  </foreach>" +
            "</if>" +
            "ORDER BY created_at DESC " +
            "LIMIT #{offset}, #{limit}" +
            "</script>")
    List<TSoldRepayApply> selectPageByCondition(@Param("uid") String uid,
                                                 @Param("bizSerial") String bizSerial,
                                                 @Param("orderNoList") List<String> orderNoList,
                                                 @Param("offset") int offset,
                                                 @Param("limit") int limit);

    /**
     * 统计用户指定订单的成功还款总金额和总条数
     *
     * @param uid     用户ID
     * @param orderNo 订单号
     * @return 成功还款统计结果
     */
    @Select("SELECT COALESCE(SUM(repay_amount), 0) AS totalAmount, COUNT(1) AS totalCount " +
            "FROM sold_repay_apply " +
            "WHERE uid = #{uid} " +
            "  AND order_no = #{orderNo} " +
            "  AND repay_status = 'SUCCESS'")
    SoldRepaySuccessStatistics sumSuccessAmountByUidAndOrderNo(@Param("uid") String uid,
                                                                @Param("orderNo") String orderNo);

    /**
     * CAS 更新还款记录状态
     *
     * @param uid         用户ID
     * @param bizSerial   业务流水号
     * @param toStatus    目标状态
     * @param statusDesc  状态描述
     * @param updateAt    更新时间
     * @return 更新的行数
     */
    @Update("<script>" +
            "UPDATE sold_repay_apply " +
            "SET repay_status = #{toStatus}, " +
            "    status_desc = #{statusDesc}, " +
            "    updated_at = #{updateAt} " +
            "WHERE uid = #{uid} " +
            "  AND biz_serial = #{bizSerial} " +
            "</script>")
    int updateStatus(@Param("uid") String uid,
                             @Param("bizSerial") String bizSerial,
                             @Param("toStatus") String toStatus,
                             @Param("statusDesc") String statusDesc,
                             @Param("updateAt") Date updateAt);

    /**
     * 更新 Payment 流水号
     *
     * @param uid            用户ID
     * @param bizSerial      业务流水号
     * @param paymentSerial  Payment 流水号
     * @param updateAt       更新时间
     * @return 更新的行数
     */
    @Update("UPDATE sold_repay_apply " +
            "SET payment_serial = #{paymentSerial}, " +
            "    updated_at = #{updateAt} " +
            "WHERE uid = #{uid} " +
            "  AND biz_serial = #{bizSerial}")
    int updatePaymentSerial(@Param("uid") String uid,
                            @Param("bizSerial") String bizSerial,
                            @Param("paymentSerial") String paymentSerial,
                            @Param("updateAt") Date updateAt);
}