package cn.caijiajia.channelcoreapi.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import cn.caijiajia.channelcoreapi.repository.po.LoanLendFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 借款对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper
public interface LoanLendFileMapper extends BaseMapper<LoanLendFile>{

    /**
     * 基于uk主键进行更新操作
     * 
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO loan_lend_file (batch_no,bill_no,ex_biz_order_id,uid,out_order_no,fund_order_no,lend_date,with_draw_date,loan_principal,loan_term,lend_purpose,product_cd,risk_int_rate,bank,asset_id,channel,line_no,code) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
              + "(#{item.batchNo}, #{item.billNo}, #{item.exBizOrderId}, #{item.uid},#{item.outOrderNo}, #{item.fundOrderNo}, #{item.lendDate}, #{item.withDrawDate}, #{item.loanPrincipal}, #{item.loanTerm}, #{item.lendPurpose}, #{item.productCd}, #{item.riskIntRate}, #{item.bank}, #{item.assetId}, #{item.channel}, #{item.lineNo}, #{item.code} )"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " lend_date = VALUES(lend_date),with_draw_date = VALUES(with_draw_date),loan_principal = VALUES(loan_principal),loan_term = VALUES(loan_term)"
          + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<LoanLendFile> detail);
}
