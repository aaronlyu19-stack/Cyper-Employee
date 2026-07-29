package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.lend.LendPlanInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendSyncAuditResultBO;
import cn.caijiajia.channelcore.req.LendResultRequest;
import cn.caijiajia.channelcore.resp.RepayPlanResp;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LendPlanMapper {
    LendPlanMapper INSTANCE = Mappers.getMapper(LendPlanMapper.class);
    RepayPlanResp mapLendPlanInfo(LendPlanInfoBo lendPlanInfoBo);
}