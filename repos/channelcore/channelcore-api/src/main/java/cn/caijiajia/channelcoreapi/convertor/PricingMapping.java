package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 定价对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface PricingMapping {

    PricingMapping INSTANCE = Mappers.getMapper(PricingMapping.class);

//    @Mapping(target = "stagePricingBOList", expression = "java(convertStagePricingBOList(userLevelPricingBo))")
    @Mapping(target = "stagePricingBOList", source = "stagePricingBoList")
    UserPricingBO convertPricingBo(UserLevelPricingBo userLevelPricingBo);
}
