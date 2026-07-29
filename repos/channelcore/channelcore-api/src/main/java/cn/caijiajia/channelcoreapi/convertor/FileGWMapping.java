package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.filegw.SubFileTransferBO;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import com.alibaba.fastjson.JSON;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

/**
 * 文件网关转换器
 *
 * @author liuchenglong
 * @date 2025-04-27 10:08
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSON.class},
        uses = CommonMapping.class)
public interface FileGWMapping {
    FileGWMapping INSTANCE = Mappers.getMapper(FileGWMapping.class);

    /**
     * 转换文件网关请求
     *
     * @param fileGwTransferBO 文件网关请求内部BO对象
     * @return 文件网关请求
     */
    FileGwTransferReq convertToFileGwTransferReq(FileGwTransferBO fileGwTransferBO);

    /**
     * 转换子文件网关请求
     *
     * @param subFileTransferBO 子文件网关请求内部BO对象
     * @return 子文件网关请求
     */
    SubFileTransferReq convertToSubFileTransferReq(SubFileTransferBO subFileTransferBO);

    /**
     * 转换文件网关响应
     *
     * @param fileGwTransferResp 文件网关响应
     * @return 文件网关响应内部BO对象
     */
    FileGwTransferResponseBO convertToFileGwTransferResponseBO(FileGwTransferResp fileGwTransferResp);
}
