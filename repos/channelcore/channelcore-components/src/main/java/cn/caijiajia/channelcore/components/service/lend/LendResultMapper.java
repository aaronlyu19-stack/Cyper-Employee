package cn.caijiajia.channelcore.components.service.lend;

import cn.caijiajia.channelcore.components.domain.lend.LendApplyResp;
import cn.caijiajia.tradengine.lend.common.resp.LendSubmitResp;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 借款结果映射
 * </pre>
 *
 * @author xiayu
 * @date 2026/1/5
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface LendResultMapper {
    LendResultMapper INSTANCE = Mappers.getMapper(LendResultMapper.class);

    /**
     * 放款结果映射
     * @param lendSubmitResp tradengine放款结果
     * @return 放款申请结果
     */
    @Mapping(target = "lendSubmitStatusEnum", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "errorEnum", ignore = true)
    @Mapping(target = "lendCardId", source = "loanCardId")
    LendApplyResp mapLendResultMapper(LendSubmitResp lendSubmitResp);
}