package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.LoanRepayDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 还款明细对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper
public interface LoanRepayDetailFileMapper extends BaseMapper<LoanRepayDetailFile> {

    /**
     * 基于uk主键进行更新操作(新增|修改)
     * <p>
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO loan_repay_detail_file (batch_no,repay_serial_no,deduct_type,uid,bill_no,repay_time,repay_amount,term_no,repay_prin,repay_int,repay_guarfee,repay_pen,repay_pre_fee,is_compensate,line_no,code) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
              + "(#{item.batchNo}, #{item.repaySerialNo}, #{item.deductType}, #{item.uid}, #{item.billNo}, #{item.repayTime}, #{item.repayAmount}, #{item.termNo}, #{item.repayPrin}, #{item.repayInt}, #{item.repayGuarfee}, #{item.repayPen}, #{item.repayPreFee}, #{item.isCompensate}, #{item.lineNo}, #{item.code} )"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " term_no = VALUES(term_no),repay_prin = VALUES(repay_prin),repay_int = VALUES(repay_int),repay_guarfee = VALUES(repay_guarfee),repay_pen = VALUES(repay_pen),repay_pre_fee = VALUES(repay_pre_fee)"
          + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<LoanRepayDetailFile> detail);

    /**
     * 连表查询待恢复额度还款记录数据
     * 主表: loan_repay_detail_file
     * 副表: risk_account_operation_record, 关联条件: loan_repay_detail_file.repay_serial_no = risk_account_operation_record.biz_serial
     * 查询条件: loan_repay_detail_file.batchNo=batchNo, loan_repay_detail_file.repay_status='SUCCESS', risk_account_operation_record,id is null
     * 分区查询条件: id % #{shardingTotal} = #{shardingItem}
     * 分页条数: #{limit}
     *
     * @param shardingTotal 分区总数
     * @param shardingItem  分区序号
     * @param limit         查询条数
     * @param batchNo       批次号
     * @return 待恢复额度还款记录数据
     */
    @Results({
            @Result(column = "id", property = "id"),
            @Result(column = "batch_no", property = "batchNo"),
            @Result(column = "repay_serial_no", property = "repaySerialNo"),
            @Result(column = "deduct_type", property = "deductType"),
            @Result(column = "repay_scene", property = "repayScene"),
            @Result(column = "uid", property = "uid"),
            @Result(column = "bill_no", property = "billNo"),
            @Result(column = "repay_time", property = "repayTime"),
            @Result(column = "repay_amount", property = "repayAmount"),
            @Result(column = "term_no", property = "termNo"),
            @Result(column = "repay_prin", property = "repayPrin"),
            @Result(column = "repay_int", property = "repayInt"),
            @Result(column = "repay_guarfee", property = "repayGuarfee"),
            @Result(column = "repay_pen", property = "repayPen"),
            @Result(column = "repay_pre_fee", property = "repayPreFee"),
            @Result(column = "is_compensate", property = "isCompensate"),
            @Result(column = "line_no", property = "lineNo"),
            @Result(column = "code", property = "code"),
            @Result(column = "created_at", property = "createdAt"),
            @Result(column = "updated_at", property = "updatedAt")
    })
    @Select("<script>" +
            "SELECT " +
            "lrdf.id, lrdf.batch_no, lrdf.repay_serial_no, lrdf.deduct_type, lrdf.repay_scene, " +
            "lrdf.uid, lrdf.bill_no, lrdf.repay_time, lrdf.repay_amount, lrdf.term_no, " +
            "lrdf.repay_prin, lrdf.repay_int, lrdf.repay_guarfee, lrdf.repay_pen, lrdf.repay_pre_fee, " +
            "lrdf.is_compensate, lrdf.line_no, lrdf.code, lrdf.created_at, lrdf.updated_at " +
            "FROM loan_repay_detail_file lrdf " +
            "LEFT JOIN risk_account_operation_record raor " +
            "ON lrdf.repay_serial_no = raor.biz_serial " +
            "WHERE lrdf.batch_no = #{batchNo} " +
            "AND (raor.id IS NULL or raor.operation_status IS NULL or raor.operation_status != 'SUCCESS') " +
            "<if test='shardingTotal != null and shardingTotal > 0'>" +
            "AND lrdf.id % #{shardingTotal} = #{shardingItem} " +
            "</if>" +
            "LIMIT #{limit}" +
            "</script>")
    List<LoanRepayDetailFile> queryNeedLimitRecoverData(@Param("shardingTotal") Integer shardingTotal,
                                                        @Param("shardingItem") Integer shardingItem,
                                                        @Param("limit") int limit,
                                                        @Param("batchNo") String batchNo);
    
}
