package cn.caijiajia.channelcoreapi.common.file;


import cn.caijiajia.channelcoreapi.common.file.bean.*;
import cn.caijiajia.channelcoreapi.common.sftp.FtpSupport;
import cn.caijiajia.channelcoreapi.common.sftp.SftpSupportService;
import cn.caijiajia.channelcoreapi.config.SftpConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import cn.caijiajia.channelcoreapi.domain.file.FileInfoBo;
import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.file.IFileSyncDelegator;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.FileSyncRepo;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.repository.po.FileSyncRequest;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.UUID;


/**
 * @author xiayu
 */
@Service
@Slf4j
public class FileSyncService {
    @Autowired
    private FileSyncRepo fileSyncRepo;

    @Autowired
    private UserService userService;

    @Autowired
    private CreditApplyRepository creditApplyRepository;

    @Autowired
    private LendRecordService lendRecordService;

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private DelegatorFactory delegatorFactory;

    @Autowired
    private OssDelegator ossDelegator;
    @Autowired
    private FileRecordRepository fileRecordRepository;



    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    public void handleSyncFile(FileSyncBO fileSyncBO) {
        // 设置为processing
        int updated = fileSyncRepo.updateBySerial(fileSyncBO.getRequestSerial(), fileSyncBO.getChannel(), FileHandleStatus.INIT.name(), FileHandleStatus.PROCESSING.name());
        if (updated == 0) {
            return;
        }
        try {
            enhanceFileSyncBO(fileSyncBO);
            IFileSyncDelegator fileSyncDelegator = delegatorFactory.getDelegator(IFileSyncDelegator.class);
            if (SyncFileTypeEnum.NORMAL == fileSyncBO.getFileType()) {
                SftpConfig sftpConfig = channelConfigService.getSftpConfig(fileSyncBO.getChannel());
                sftpToOss(fileSyncBO, sftpConfig);
            }
            // 下载文件并转存到oss
            // 同步文件
            FileSyncBO currentSyncFileBO  = fileSyncDelegator.syncFile(fileSyncBO);
            if (currentSyncFileBO.getSyncStatus() == FileHandleStatus.SUCCESS) {
                fileSyncRepo.updateBySerial(fileSyncBO.getRequestSerial(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.SUCCESS.name());
            }else {
                log.info("处理失败, fileSyncRequest{}", fileSyncBO.getBizSerialNo());
                fileSyncRepo.updateStatusAndRetryCount(fileSyncBO.getRequestSerial(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.INIT.name());
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "文件同步失败");
            }
        } catch (Exception e) {
            log.info("处理失败, fileSyncRequest{}", fileSyncBO.getBizSerialNo(), e);
            // 设置为init 执行次数加1
            if (SyncFileTypeEnum.NORMAL == fileSyncBO.getFileType()) {
                fileSyncRepo.updateStatusAndRetryCount(fileSyncBO.getRequestSerial(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.INIT.name());
            } else {
                fileSyncRepo.updateStatusAndRetryCount(fileSyncBO.getRequestSerial(), fileSyncBO.getChannel(), FileHandleStatus.PROCESSING.name(), FileHandleStatus.FAILED.name());
            }
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, e.getMessage());
        }
    }

    private void enhanceFileSyncBO(FileSyncBO fileSyncBO) {
        String uid = userService.getUidWithClosedOrThrow(fileSyncBO.getChannel(), fileSyncBO.getCuid(), null);
        fileSyncBO.setUid(uid);
        fileSyncBO.setLawId(fileSyncBO.getBizSerialNo());
        if (SceneEnum.CREDIT_SCENE.contains(fileSyncBO.getScene()) ) {
            final CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerialWithoutNull(fileSyncBO.getChannel(), fileSyncBO.getBizSerialNo());
            ValidateUtil.checkArgument(creditApplyRecord != null, ResponseEnum.LEND_RECORD_NOT_EXIST);
            fileSyncBO.setLawId(creditApplyRecord.getLawId());
        }
        if (SceneEnum.LEND_SCENE.contains(fileSyncBO.getScene())) {
            LendRecord lendRecord = lendRecordService.queryByChannelParam(fileSyncBO.getChannel(), fileSyncBO.getBizSerialNo(), null);
            ValidateUtil.checkArgument(lendRecord != null && lendRecord != null, ResponseEnum.LEND_RECORD_NOT_EXIST);
            fileSyncBO.setLawId(lendRecord.getOrderNo());
        }
    }

    public void saveFile(FileSyncBO fileSyncBO) {
        FileSyncRequest fileSyncRequest = new FileSyncRequest();
        fileSyncRequest.setSerial(fileSyncBO.getRequestSerial());
        fileSyncRequest.setBizSerial(fileSyncBO.getBizSerialNo());
        fileSyncRequest.setChannel(fileSyncBO.getChannel());
        fileSyncRequest.setEntryScene(fileSyncBO.getScene().name());
        fileSyncRequest.setStatus(FileHandleStatus.INIT.name());
        fileSyncRequest.setFileInfo(JSON.toJSONString(fileSyncBO));
        fileSyncRepo.save(fileSyncRequest);
    }


    public FileInfo sftpToOss(String thirdUrl, SftpConfig sftpConfig) {
        ValidateUtil.checkArgument(StringUtils.isNotBlank(thirdUrl), "图片不能为空");

        InputStream is = null;
        FtpSupport ftpSupport = new SftpSupportService();
        try {
            is = downThirdFile(sftpConfig.getHost(), sftpConfig.getPort(), sftpConfig.getUsername(), sftpConfig.getPassword(), thirdUrl, ftpSupport);
            String fileName = UUID.randomUUID().toString();
            String filePath = "channelcore/" + sftpConfig.getChannel() + "/transfer";
            // 上传文件
            ossDelegator.uploadFile(is, bucketName, filePath, fileName);
            return FileInfo.builder()
                    .bucketName(bucketName)
                    .fileName(fileName)
                    .filePath(filePath)
                    .build();
        } finally {
            log.info("sftpToOss close ftp");
            ftpSupport.disconnect();
        }

    }


    public void sftpToOss(List<FileInfoBo> fileInfoBoList, SftpConfig sftpConfig) {
        if (CollectionUtils.isEmpty(fileInfoBoList)) {
            return;
        }
        fileInfoBoList.forEach(file -> this.sftpToOss(file, sftpConfig));
    }

    private void sftpToOss(FileInfoBo fileInfoBo, SftpConfig sftpConfig) {
        // sftp转存到oss
        FileInfo fileInfo = sftpToOss(fileInfoBo.getOriginalFilePath(),sftpConfig);
        fileInfoBo.setFileInfo(fileInfo);
    }

    public void sftpToOss(FileSyncBO fileSyncBO, SftpConfig sftpConfig) {
        // 下载上传
        sftpToOss(fileSyncBO.getFileInfoList(), sftpConfig);
        // 保存文件到数据库
        saveFileRecord(fileSyncBO);

    }

    private void saveFileRecord(FileSyncBO fileSyncBO) {
        for (FileInfoBo fileInfoBo : fileSyncBO.getFileInfoList()) {
            FileInfo fileInfo = fileInfoBo.getFileInfo();
            if (fileInfo != null) {
                FileRecord fileRecord = new FileRecord();
                fileRecord.setRequestSerial(fileSyncBO.getBizSerialNo());
                fileRecord.setChannel(fileSyncBO.getChannel());
                fileRecord.setCuid(fileSyncBO.getCuid());
                fileRecord.setUid(fileSyncBO.getUid());
                fileRecord.setFileScene(ImageScene.APPLY);
                fileRecord.setFileType(fileInfoBo.getFileTypeEnum());
                fileRecord.setSupplier(fileInfoBo.getSupplier());
                fileRecord.setFilePath(fileInfo.getFilePath() + "/" + fileInfo.getFileName());
                fileRecord.setFileBucketName(bucketName);
                fileRecordRepository.save(fileRecord);
            }
        }
    }

    /**
     * 下载文件
     *
     * @param serviceIp   IP
     * @param servicePort 端口
     * @param user        user
     * @param password    password
     * @param path        路径
     * @param ftpSupport ftpSupport
     * @return InputStream
     * @throws ApiBizException Exception
     */
    public InputStream downThirdFile(String serviceIp, int servicePort, String user, String password, String path, FtpSupport ftpSupport){
        ////// SFTP 连接 ..
        try {
            ftpSupport.connect(serviceIp, servicePort, user, password);
            log.info("打开sftp成功！");
            return ftpSupport.get(path);
        } catch (RuntimeException e) {
            log.error("打开sftp异常", e);
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "sftp获取文件异常，path：" + path);
        }
    }
}
