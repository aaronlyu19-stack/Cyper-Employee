package cn.caijiajia.channelcoreapi.repository.mapper;

import cn.caijiajia.channelcoreapi.repository.po.LoanCompensateDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * Copyright (C) 2025/10/15 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/15 14:42
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 代偿明细对账文件
 * @datetime 2025/10/15 14:42
 **/
@Mapper
public interface LoanCompensateDetailFileMapper extends BaseMapper<LoanCompensateDetailFile> {
    /**
     * 基于uk主键进行更新操作(新增|修改)
     *
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO loan_compensate_detail_file (batch_no,biz_key,uid,bill_no,compensate_type,term_no,compensate_date,compensate_amount,compensate_prin,compensate_int,compensate_guar_fee,compensate_pen,line_no,code) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
            + "(#{item.batchNo}, #{item.bizKey}, #{item.uid}, #{item.billNo}, #{item.compensateType}, #{item.termNo}, #{item.compensateDate}, #{item.compensateAmount}, #{item.compensatePrin}, #{item.compensateInt}, #{item.compensateGuarFee}, #{item.compensatePen}, #{item.lineNo}, #{item.code} )"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " compensate_amount = VALUES(compensate_amount), compensate_prin = VALUES(compensate_prin), compensate_int = VALUES(compensate_int), compensate_guar_fee = VALUES(compensate_guar_fee), compensate_pen = VALUES(compensate_pen), compensate_date = VALUES(compensate_date), term_no = VALUES(term_no)"
            + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<LoanCompensateDetailFile> detail);
}
