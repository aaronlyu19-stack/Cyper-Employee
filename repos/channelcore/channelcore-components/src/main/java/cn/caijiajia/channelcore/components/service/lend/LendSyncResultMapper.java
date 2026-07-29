package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.req.LendResultRequest;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LendSyncResultMapper {
    LendSyncResultMapper INSTANCE = Mappers.getMapper(LendSyncResultMapper.class);
    LendSyncAuditResultBO mapCreditApplyInfoInBo(LendResultRequest syncAuditResultReq);
}