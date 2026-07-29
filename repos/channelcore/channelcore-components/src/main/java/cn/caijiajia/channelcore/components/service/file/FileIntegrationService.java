package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.components.common.sftp.SftpService;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.contract.ContractInfoBO;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfoExtBo;
import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcore.components.domain.user.UserFaceInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserIdentificationInfoBO;
import cn.caijiajia.channelcore.components.integration.filegw.XDFileGwDelegator;
import cn.caijiajia.channelcore.components.integration.file.OssFileService;
import cn.caijiajia.channelcore.components.integration.file.SftpFileService;
import cn.caijiajia.channelcore.constants.enums.BizSceneEnum;
import cn.caijiajia.channelcore.constants.enums.FileTypeEnum;
import cn.caijiajia.channelcore.constants.enums.RecordFileTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.repository.settlerule.FileSyncRepo;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.utils.PreconditionUtil;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 文件通用服
 * @author xiayu
 */
@Service
@Slf4j
public class FileIntegrationService {

    @Autowired
    private OssFileService ossFileService;

    @Autowired
    private SftpFileService sftpFileService;

    @Autowired
    private FileDbService fileDbService;

    @Autowired
    private FileConverter fileConverter;
    @Autowired
    private SftpService sftpService;

    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private FileSyncRepo fileSyncRepo;
    @Autowired
    private XDFileGwDelegator xdFileGwDelegator;
    public FileInfo sftpToOss(String thirdUrl, RecordFileTypeEnum recordFileTypeEnum, ChannelConfigBo channelConfigBo) {
        Checker.checkTrueThrowSeverException(StringUtils.isNotBlank(thirdUrl), ChannelBusinessErrorEnum.SERVICE_ERROR, "图片不能为空");
        if(channelConfigBo.isUseFileGw()){
            return sftpToOssByFileGw(thirdUrl,recordFileTypeEnum,channelConfigBo);
        }

        InputStream is = null;
        FtpSupport ftpSupport = new SftpCommons();
        try {
            if (channelConfigBo.isUseSftpPool()) {
                is = sftpService.get(thirdUrl);
            } else {
                is = sftpFileService.downThirdFile(channelConfigBo.getHost(), channelConfigBo.getPort(), channelConfigBo.getUsername(), channelConfigBo.getPassword(), thirdUrl, ftpSupport);
            }
            String fileName = UUID.randomUUID().toString();
            String folderName = "channelfront/" + channelConfigBo.getChannel() + recordFileTypeEnum.getPath();
            // 上传文件
            return ossFileService.uploadFile(is, bucketName, folderName, fileName);
        } finally {
            log.info("sftpToOss close ftp");
            ftpSupport.disconnect();
        }

    }

    /**
     * 通过文件网关将sftp文件传输至oss
     * @param thirdUrl sftp文件路径
     * @param recordFileTypeEnum 文件类型
     * @param channelConfigBo 配置信息
     * @return oss文件信息
     */
    public FileInfo sftpToOssByFileGw(String thirdUrl, RecordFileTypeEnum recordFileTypeEnum, ChannelConfigBo channelConfigBo) {
        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(UUID.randomUUID().toString());
        fileGwTransferBO.setInterfaceId(channelConfigBo.getFileGwInterfaceId());
        fileGwTransferBO.setSrcPath(thirdUrl);
        Map<String, Object> extField = Maps.newHashMap();
        String fileName = UUID.randomUUID().toString();
        String folderName = "channelfront/" + channelConfigBo.getChannel() + recordFileTypeEnum.getPath();
        extField.put("path", folderName + "/" + fileName);
        fileGwTransferBO.setExtField(extField);
        FileGwTransferResponseBO fileGwTransferResponseBO = xdFileGwDelegator.transfer(fileGwTransferBO);
        PreconditionUtil.checkArgument(fileGwTransferResponseBO != null
                        && Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE),
                () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg()));
        return FileInfo.builder()
                .bucketName(bucketName)
                .fileName(fileName)
                .filePath(folderName)
                .build();
    }

    /**
     * 通过文件网关将oss文件传输至sftp
     * @param sourceFilePath 元路径
     * @param targetFilePath 目标路径
     * @param interfaceId 文件接口
     */
    public void ossToSftpByFileGw(String sourceFilePath, String targetFilePath, String interfaceId) {
        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(UUID.randomUUID().toString());
        fileGwTransferBO.setInterfaceId(interfaceId);
        fileGwTransferBO.setSrcPath(sourceFilePath);
        Map<String, Object> extField = Maps.newHashMap();
        extField.put("targetFilePath", targetFilePath);
        fileGwTransferBO.setExtField(extField);
        FileGwTransferResponseBO fileGwTransferResponseBO = xdFileGwDelegator.transfer(fileGwTransferBO);
        PreconditionUtil.checkArgument(fileGwTransferResponseBO != null
                        && Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE),
                () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), ChannelBusinessErrorEnum.UNKONW_PHOTO.getMsg()));
    }

    private String getHandleServiceKey(String channel, BizSceneEnum bizSceneEnum) {
        return Joiner.on("_").join(channel, bizSceneEnum.name());
    }

    /**
     * 转换文件信息对象
     *
     * @param filePath
     * @param fileTypeEnum   文件类型
     * @param contractInfoBO 协议对象
     * @return 文件信息
     */
    public FileInfoBo convertFileInfoBo(String filePath, FileTypeEnum fileTypeEnum, ContractInfoBO contractInfoBO) {
        FileInfoBo fileInfoBo = new FileInfoBo();
        fileInfoBo.setFileTypeEnum(fileTypeEnum);
        fileInfoBo.setOriginalFilePath(filePath);
        fileInfoBo.setContractInfo(contractInfoBO);
        return fileInfoBo;
    }

    public void sftpToOss(List<FileInfoBo> fileInfoBoList, ChannelConfigBo configBo) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return;
        }
        fileInfoBoList.forEach(file -> this.sftpToOss(file, configBo));
    }

    private void sftpToOss(FileInfoBo fileInfoBo, ChannelConfigBo configBo) {
        FileInfo fileInfo = sftpToOss(fileInfoBo.getOriginalFilePath(), fileInfoBo.getFileTypeEnum().getRecordFileTypeEnum(), configBo);
        String filePath = fileInfo.getFilePath() + fileInfo.getFileName();
        fileInfoBo.setFilePath(filePath);
        fileInfoBo.setFileInfo(fileInfo);
    }

    public List<FileInfoBo> getContractInfoList(String channel, List<ContractInfoBO> contractSnapshotsBos) {
        if (CollectionUtils.isEmpty(contractSnapshotsBos)) {
            return Collections.emptyList();
        }
        return contractSnapshotsBos.stream().map(e -> convertFileInfoBo(e.getFilePath(), FileTypeEnum.CONTRACT, e)).collect(Collectors.toList());
    }

    /**
     * 获取身份证信息
     * @param channel 渠道
     * @param identificationInfo 身份证信息
     * @return 文件信息
     */
    public List<FileInfoBo> getIdentificationInfoList(String channel, UserIdentificationInfoBO identificationInfo) {
        List<FileInfoBo> lists = Lists.newArrayList();
        FileInfoBo frontIdentificationInfoBo = Optional.ofNullable(identificationInfo).map(UserIdentificationInfoBO::getIdCardFront).map(e -> convertFileInfoBo(e, FileTypeEnum.IDCARD_FRONT, null)).orElse(null);
        if (frontIdentificationInfoBo != null) {
            lists.add(frontIdentificationInfoBo);
        }
        FileInfoBo backIdentificationInfoBo = Optional.ofNullable(identificationInfo).map(UserIdentificationInfoBO::getIdCardBack).map(e -> convertFileInfoBo(e, FileTypeEnum.IDCARD_BACK, null)).orElse(null);
        if (backIdentificationInfoBo != null) {
            lists.add(backIdentificationInfoBo);
        }
        return lists;
    }

    public List<FileInfoBo> getFaceInfoList(String channel, List<UserFaceInfoBO> faceInfoList) {

        if (CollectionUtils.isEmpty(faceInfoList)) {
            return Collections.emptyList();
        }
        return faceInfoList.stream()
                .map(e -> convertFileInfoBo(e.getFilePath(), FileTypeEnum.FACE01, null))
                .collect(Collectors.toList());
    }


    public void sftpToOss(String channel, String uid, String openId, String bizSerial, List<FileInfoBo> fileList, ChannelConfigBo configBo) {
        // 下载上传
        sftpToOss(fileList, configBo);
        // 保存文件到数据库
        FileInfoExtBo fileInfoExtBo = fileConverter.convertFileInfoExtBo(channel, uid, openId, bizSerial);
        fileDbService.saveFiles(fileInfoExtBo, fileList);
    }

    /**
     * 文件同步
     * @param bizBo 业务对象
     * @return bizBo
     */
    public FileSyncBO syncFile(FileSyncBO bizBo) {
        // 保存文件请求到数据库
        fileDbService.saveFile(bizBo);
        return bizBo;
    }
}
