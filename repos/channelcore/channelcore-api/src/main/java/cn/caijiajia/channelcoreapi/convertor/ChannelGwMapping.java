package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.channelgw.ChannelGwResponseBO;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import com.alibaba.fastjson.JSON;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * channelgw 转换器
 *
 * @author liuchenglong
 * @date 2025-02-26 19:00
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface ChannelGwMapping {
    ChannelGwMapping INSTANCE = Mappers.getMapper(ChannelGwMapping.class);

    ChannelGwResponseBO convertToFundGwResponseBO(GateWayMessageResponse gatewayMessageResponse);

}
