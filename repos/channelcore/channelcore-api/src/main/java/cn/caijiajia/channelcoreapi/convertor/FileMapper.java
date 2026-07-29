package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.common.file.bean.FileInfo;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.file.ContractInfoBO;
import cn.caijiajia.channelcoreapi.domain.file.FileInfoBo;
import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.common.file.bean.FileSyncReq;
import cn.caijiajia.channelcoreapi.repository.po.FileSyncRequest;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.tradengine.apply.common.bo.*;
import cn.caijiajia.tradengine.apply.common.resp.ApplyFileResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xiayu
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface FileMapper {
    FileMapper INSTANCE = Mappers.getMapper(FileMapper.class);
    @Mappings({
            @Mapping(target = ".", source = "fileInfo", qualifiedByName = "convertToBo")

    })
    FileSyncBO map(FileSyncRequest fileSyncRequest);

    FileSyncBO map(FileSyncReq fileSyncReq);

    /**
     * 转换文件同步请求
     * @param fileInfo 文件请求对象
     * @return FileSyncBO
     */
    @Named("convertToBo")
    default FileSyncBO convertToBo(String fileInfo) {
        return Optional.ofNullable(fileInfo)
                .map(e -> JSON.parseObject(e, FileSyncBO.class))
                .orElse(null);
    }


    /**
     * 构建授信申请文件请求
     * @param fileSyncBO 文件同步bo
     * @return req
     */
    @Mappings({
            @Mapping(target = "applyFileInfoBO", expression = "java(getApplyFileInfoBO(fileSyncBO))"),
            @Mapping(target = "applyChannel", source = "channel"),
            @Mapping(target = "fileType", source = "fileType"),

    })
    cn.caijiajia.tradengine.apply.common.req.FileSyncReq buildApplyFileReq(FileSyncBO fileSyncBO);


    @Mappings({
            @Mapping(target = "identificationInfoFileBO", source = "fileInfoList", qualifiedByName = "convertIdentificationInfoFileBO"),
            @Mapping(target = "faceInfoBO", source = "fileInfoList", qualifiedByName = "convertFaceInfoBO"),
            @Mapping(target = "contractInfo", source = "fileInfoList", qualifiedByName = "convertContractInfoList"),
    })
    ApplyFileInfoBO getApplyFileInfoBO(FileSyncBO fileSyncBO);
    @Named("convertIdentificationInfoFileBO")
    default IdentificationInfoFileBO convertIdentificationInfoFileBO(List<FileInfoBo> fileInfoList) {
        if (CollectionUtils.isEmpty(fileInfoList)) {
            return null;
        }
        ImageInfoBO idCardFront = getImageFileByType(fileInfoList, ImageType.IDCARD_FRONT);
        ImageInfoBO idCardBack = getImageFileByType(fileInfoList, ImageType.IDCARD_BACK);
        List<FileInfoBo> fileInfoBoList = getFileInfoBoList(fileInfoList, ImageType.IDCARD_FRONT);
        if (!CollectionUtils.isEmpty(fileInfoBoList)) {
            IdentificationInfoFileBO identificationInfoBO = new IdentificationInfoFileBO();
            Date collectAt = fileInfoBoList.get(0).getCollectAt();
            String supplier = fileInfoBoList.get(0).getSupplier();
            identificationInfoBO.setIdCardBack(idCardBack);
            identificationInfoBO.setIdCardFront(idCardFront);
            identificationInfoBO.setSupplier(supplier);
            identificationInfoBO.setCollectAt(collectAt);
            return identificationInfoBO;
        }
        return null;
    }
    @Named("convertFaceInfoBO")
    default List<FaceInfoBO> convertFaceInfoBO(List<FileInfoBo> fileInfoBoList) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return Collections.emptyList();
        }
        List<FileInfoBo> fileInfoList = getFileInfoBoList(fileInfoBoList, ImageType.FACE_PHOTO);
        if (!CollectionUtils.isEmpty(fileInfoList)) {
            FaceInfoBO faceInfoBO = new FaceInfoBO();
            Date collectAt = fileInfoList.get(0).getCollectAt();
            String supplier = fileInfoList.get(0).getSupplier();
            faceInfoBO.setSupplier(supplier);
            faceInfoBO.setCollectAt(collectAt);
            ImageInfoBO imageInfoBO = getImageFileByType(fileInfoList, ImageType.FACE_PHOTO);
            ValidateUtil.checkArgument(Objects.nonNull(imageInfoBO), "图片不存在");
            faceInfoBO.setPhoto(imageInfoBO);
            return Lists.newArrayList(faceInfoBO);
        }
        return null;
    }
    @Named("getFileInfoBoList")
    default List<FileInfoBo> getFileInfoBoList(List<FileInfoBo> fileInfoBoList, ImageType fileTypeEnum) {
        if (fileInfoBoList == null) {
            return null;
        }
        return fileInfoBoList.stream().filter(e -> (e.getFileTypeEnum() == fileTypeEnum && e.getFileInfo() != null)).collect(Collectors.toList());
    }

    @Named("getImageFileByType")
    default ImageInfoBO getImageFileByType(List<FileInfoBo> fileInfoBoList, ImageType fileTypeEnum) {
        if (fileInfoBoList == null) {
            return null;
        }
        return fileInfoBoList.stream().filter(e -> (e.getFileTypeEnum() == fileTypeEnum && e.getFileInfo() != null)).findFirst().map(e -> {
                    FileInfo fileInfo = e.getFileInfo();
                    return ImageInfoBO.builder()
                            .bucketName(fileInfo.getBucketName())
                            .filePath(fileInfo.getFilePath())
                            .fileName(fileInfo.getFileName())
                            .build();
                }
        ).orElse(null);
    }

    /**
     * 转换合同信息
     * @param fileInfoBoList fileInfoBoList
     * @return List<ContractInfoBo>
     */
    @Named("convertContractInfoList")
    default List<ContractInfoBo> convertContractInfoList(List<FileInfoBo> fileInfoBoList) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return Collections.emptyList();
        }
        return fileInfoBoList.stream().map(this::convertContractInfo).filter(Objects::nonNull).collect(Collectors.toList());
    }


    /**
     * 外部模板编码转换
     * @param templateCode 外部协议编码
     * @return 内部协议编码
     */
    @Named("convertToInnerTemplateCode")
    default String convertToInnerTemplateCode(String templateCode) {
        return templateCode;
    }

    @Named("convertContractInfo")
    default ContractInfoBo convertContractInfo(FileInfoBo fileInfoBo) {
        if (fileInfoBo == null || fileInfoBo.getContractInfo() == null || fileInfoBo.getFileInfo() == null) {
            return null;
        }
        ContractInfoBO contractInfoBO = fileInfoBo.getContractInfo();
        String innerTemplateCode = convertToInnerTemplateCode(contractInfoBO.getTemplateCode());
        FileInfo fileInfo = fileInfoBo.getFileInfo();
        OssStoreInfoBo ossStoreInfoBo = new OssStoreInfoBo();
        ossStoreInfoBo.setBucketName(fileInfo.getBucketName());
        ossStoreInfoBo.setFileName(fileInfo.getFileName());
        ossStoreInfoBo.setFilePath(fileInfo.getFilePath());

        return ContractInfoBo.builder()
                .templateCode(innerTemplateCode)
                .authDate(contractInfoBO.getAuthDate())
                .signDate(contractInfoBO.getSignDate())
                .fileInfo(ossStoreInfoBo)
                .build();
    }
    @Mappings({
            @Mapping(target = "scene", ignore = true),
            @Mapping(target = "creditType", ignore = true)
    })
    FileSyncBO toSyncFileResp(ApplyFileResp applyFileResp);
}