package cn.caijiajia.channelcore.components.service.credit;

import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.credit.CreditSupplementInfoBo;
import cn.caijiajia.channelcore.req.CreditApplyRequest;
import cn.caijiajia.channelcore.req.CreditSupplementRequest;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CreditSupplementMapper {
    CreditSupplementMapper INSTANCE = Mappers.getMapper(CreditSupplementMapper.class);
    CreditSupplementInfoBo mapCreditApplyInfoInBo(CreditSupplementRequest orderPO);
}