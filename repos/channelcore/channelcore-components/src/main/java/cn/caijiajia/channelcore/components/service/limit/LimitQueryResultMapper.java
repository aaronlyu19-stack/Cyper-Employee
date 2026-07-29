package cn.caijiajia.channelcore.components.service.limit;

import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.components.domain.limit.LimitInfoBO;
import cn.caijiajia.channelcore.resp.LimitResultResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LimitQueryResultMapper {
    LimitQueryResultMapper INSTANCE = Mappers.getMapper(LimitQueryResultMapper.class);
    LimitResultResponse mapQueryLimitResponseBo(LimitInfoBO orderPO);
    LimitResultResponse mapLimitResultResponse(AdjustCreditLimitsBO adjustCreditLimitsBO);
}