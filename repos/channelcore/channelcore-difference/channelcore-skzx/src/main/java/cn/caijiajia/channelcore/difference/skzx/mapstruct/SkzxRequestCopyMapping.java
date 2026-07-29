package cn.caijiajia.channelcore.difference.skzx.mapstruct;

import cn.caijiajia.channelcore.difference.skzx.entity.webvo.SkzxRequestWrapper;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * <pre>
 * 拷贝SkzxRequest
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/16
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface SkzxRequestCopyMapping {

    SkzxRequestCopyMapping INSTANCE = Mappers.getMapper(SkzxRequestCopyMapping.class);

    /**
     * 拷贝SkzxRequest
     *
     * @param requestWrapper 原SkzxRequest
     * @return 新SkzxRequest
     */
    SkzxRequestWrapper copySkzxRequest(SkzxRequestWrapper requestWrapper);
}
