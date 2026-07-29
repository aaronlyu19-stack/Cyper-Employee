package cn.caijiajia.channelcoreapi.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import cn.caijiajia.channelcoreapi.repository.po.LoanTermFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 还款计划对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper
public interface LoanTermFileMapper extends BaseMapper<LoanTermFile>{

    /**
     * 基于uk主键进行更新操作(新增|修改)
     * 
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO loan_term_file (batch_no,out_order_no,bill_no,uid,term_no,pmt_due_date,schd_total_prin,schd_total_int,schd_total_guar_fee,schd_total_pen,schd_total_pre_fee,interest_rate,line_no,code, file_tag) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
              + "(#{item.batchNo},#{item.outOrderNo}, #{item.billNo}, #{item.uid}, #{item.termNo}, #{item.pmtDueDate}, #{item.schdTotalPrin}, #{item.schdTotalInt}, #{item.schdTotalGuarFee}, #{item.schdTotalPen}, #{item.schdTotalPreFee}, #{item.interestRate}, #{item.lineNo}, #{item.code}, #{item.fileTag} )"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " term_no = VALUES(term_no),pmt_due_date = VALUES(pmt_due_date),schd_total_prin = VALUES(schd_total_prin),schd_total_int = VALUES(schd_total_int),schd_total_guar_fee = VALUES(schd_total_guar_fee)"
          + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<LoanTermFile> detail);
}
