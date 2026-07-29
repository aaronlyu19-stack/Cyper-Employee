package cn.caijiajia.repayengine.service.soldrepay.mapper;

import cn.caijiajia.repayengine.common.resp.SoldRepayRecordResp;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 出让订单还款记录映射器
 * @author Claude Code
 * @date 2026-03-25
 */
@Mapper
public interface SoldRepayRecordMapper {

    SoldRepayRecordMapper INSTANCE = Mappers.getMapper(SoldRepayRecordMapper.class);

    /**
     * 将 DO 转换为响应 DTO
     * 注意：createdAt -> createAt 字段名映射，并格式化日期
     */
    @Mapping(source = "createdAt", target = "createAt", dateFormat = "yyyy-MM-dd HH:mm:ss")
    SoldRepayRecordResp toResp(TSoldRepayApply record);

    /**
     * 批量转换
     */
    List<SoldRepayRecordResp> toRespList(List<TSoldRepayApply> records);
}