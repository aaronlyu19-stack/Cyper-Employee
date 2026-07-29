package cn.caijiajia.channelcore.components.service.credit;

import cn.caijiajia.channelcore.components.domain.credit.QueryCreditResponseBo;
import cn.caijiajia.channelcore.resp.QueryCreditResponse;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CreditQueryResultMapper {
    CreditQueryResultMapper INSTANCE = Mappers.getMapper(CreditQueryResultMapper.class);
    QueryCreditResponse mapQueryCreditResponseBo(QueryCreditResponseBo orderPO);
}