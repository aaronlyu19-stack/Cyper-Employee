package cn.caijiajia.channelcore.difference.aqy.mapstruct;

import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyFaceInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendFaceInfoReq;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 扩展参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ExtendInfoReqMapping {

    ExtendInfoReqMapping INSTANCE = Mappers.getMapper(ExtendInfoReqMapping.class);

    ExtendFaceInfoReq toExtendFaceInfoReq(AqyFaceInfo aqyFaceInfo);

}
