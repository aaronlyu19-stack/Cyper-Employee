package cn.caijiajia.channelcore.components.service.limit;

import cn.caijiajia.channelcore.components.domain.limit.AccountAdjustBO;
import cn.caijiajia.channelcore.components.domain.limit.AdjustCreditLimitsBO;
import cn.caijiajia.channelcore.req.AccountAdjustRequest;
import cn.caijiajia.channelcore.req.AdjustCreditLimitsRequest;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LimitAdjustApplyMapper {
    LimitAdjustApplyMapper INSTANCE = Mappers.getMapper(LimitAdjustApplyMapper.class);
    AccountAdjustBO mapLimitAdjustBo(AccountAdjustRequest orderPO);
}