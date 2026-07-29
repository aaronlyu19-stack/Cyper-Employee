package cn.caijiajia.channelcore.components.service.credit;

import cn.caijiajia.channelcore.components.domain.credit.SyncAuditResultBO;
import cn.caijiajia.channelcore.req.SyncAuditResultReq;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CreditSyncResultMapper {
    CreditSyncResultMapper INSTANCE = Mappers.getMapper(CreditSyncResultMapper.class);
    SyncAuditResultBO mapCreditApplyInfoInBo(SyncAuditResultReq syncAuditResultReq);
}