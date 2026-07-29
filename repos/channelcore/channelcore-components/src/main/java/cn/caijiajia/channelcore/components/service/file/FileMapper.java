package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.req.FileSyncReq;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true), mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface FileMapper {
    FileMapper INSTANCE = Mappers.getMapper(FileMapper.class);
    FileSyncBO map(FileSyncReq fileSyncReq);
}