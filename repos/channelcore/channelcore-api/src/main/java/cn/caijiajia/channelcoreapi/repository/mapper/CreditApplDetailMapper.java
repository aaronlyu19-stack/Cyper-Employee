package cn.caijiajia.channelcoreapi.repository.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import cn.caijiajia.channelcoreapi.repository.po.CreditApplDetail;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

/**
 * 授信明细对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Mapper
public interface CreditApplDetailMapper extends BaseMapper<CreditApplDetail>{

    /**
     * 基于uk主键进行更新操作
     * 
     * 注意: 数据长度小于两千
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    @Insert("<script> "
            + "INSERT INTO credit_appl_detail (batch_no,credit_apply_no,credit_result,channel,line_no,code) "
            + " VALUES "
            + "<foreach collection='list' item='item' separator=','>"
              + "(#{item.batchNo}, #{item.creditApplyNo}, #{item.creditResult}, #{item.channel}, #{item.lineNo}, #{item.code})"
            + "</foreach>"
            + " ON DUPLICATE KEY UPDATE "
            + " credit_result = VALUES(credit_result) "
          + "</script>")
    int batchInsertonDupkeyUpd (@Param("list") List<CreditApplDetail> detail);
}
