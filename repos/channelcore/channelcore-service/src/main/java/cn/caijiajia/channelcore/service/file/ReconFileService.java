package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.ReconFileConfigWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchDetailFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.ReconFileConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.batchfile.ITradeBatchFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchDetailFileService;
import cn.caijiajia.channelcore.service.localized.TradeBatchFileService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <pre>
 * 对账文件服务类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/24
 */
@Slf4j
@Service
public class ReconFileService {

    private static final Pattern DATE_PATTERN = Pattern.compile("\\{yyyyMMdd\\}");

    @Autowired
    private OssFileService ossFileService;
    @Autowired
    private ReconFileConfigWrapMapper reconFileConfigWrapMapper;
    @Autowired
    private TradeBatchFileService tradeBatchFileRepository;
    @Autowired
    private TradeBatchDetailFileService tradeBatchDetailFileRepository;
    @Autowired
    private TradeBatchDetailFileWrapMapper tradeBatchDetailFileWrapMapper;
    @Autowired
    private ITradeBatchFileService tradeBatchFileService;

    /**
     * 对账文件批处理
     *
     * @param batchNo          批次号
     * @param channel          渠道
     * @param tradeFileType    对账文件类型
     * @param supportEmptyFile 渠道是否支持空文件
     * @param delimiter        分隔符
     */
    public void handleTradeBatchFile(String batchNo, String channel, String tradeFileType, Indicator supportEmptyFile, String delimiter) {
        // 读取配置
        final ReconFileConfig reconFileConfig = reconFileConfigWrapMapper.queryByChannelAndFileType(channel, tradeFileType);
        if (reconFileConfig == null) {
            throw new ServiceException("channel:{} fileType:{} reconFileConfig is null", channel, tradeFileType);
        }
        // 读取对账文件并生成批处理任务
        final TradeBatchFile tradeBatchFile = this.addTradeBatchFileTask(batchNo, channel, tradeFileType, supportEmptyFile, reconFileConfig);
        if (tradeBatchFile != null) {
            // 执行批处理任务
            this.executeTradeBatchFileTask(batchNo, channel, tradeFileType, reconFileConfig, tradeBatchFile, delimiter);
        }
    }

    /**
     * 读取对账文件并生成批处理任务
     * 1. 通过对账文件配置读取文件列表,支持配置多个文件地址
     * 2. 如果渠道支持上传空文件,则读不到文件也会成功批处理任务,不过明细为空
     * 3. 如果渠道不支持上传空文件,则不会生成批处理任务
     *
     * @param batchNo          批次号
     * @param channel          渠道
     * @param tradeFileType    文件类型
     * @param supportEmptyFile 是否支持空文件
     * @param reconFileConfig  对账文件配置
     * @return TradeBatchFile
     */
    public TradeBatchFile addTradeBatchFileTask(String batchNo, String channel, String tradeFileType, Indicator supportEmptyFile, ReconFileConfig reconFileConfig) {
        // 幂等
        List<TradeBatchFile> batchList = tradeBatchFileService.findAllByChannelAndFileTypeAndBatchNo(channel, tradeFileType, batchNo);
        if (CollectionUtils.isNotEmpty(batchList) && batchList.stream().anyMatch(file -> TradeBatchProcessStatusEnum.P.name().equals(file.getProcessStatus()) || TradeBatchProcessStatusEnum.S.name().equals(file.getProcessStatus()))) {
            log.warn(">>>{} 检测到 {} {} 任务已存在! 忽略.", channel, tradeFileType, batchNo);
            return null;
        }
        // 读取文件列表
        final String fileName = reconFileConfig.getFileName();
        final String innerOssBucketName = reconFileConfig.getInnerOssBucketName();
        final String innerFileAddress = reconFileConfig.getInnerFileAdress();
        final List<OSSObjectSummary> ossFileData = Lists.newArrayList();
        final String[] split = StringUtils.split(innerFileAddress, ",");
        List<String> addressList = Lists.newArrayList();
        for (String fileAddress : split) {
            addressList.add(innerOssBucketName + "/" + fileAddress);
            ossFileData.addAll(ossFileService.getOssFileData(channel, tradeFileType, innerOssBucketName, fileAddress));
        }
        if (CollectionUtils.isEmpty(ossFileData) && !Indicator.Y.equals(supportEmptyFile)) {
            log.warn("channel:{} fileType:{} 对账文件为空,忽略", channel, batchNo);
            return null;
        }

        // 文件批处理保存
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setAddress(Joiner.on(",").join(addressList));
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(channel);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(new Date());
        batchFile.setFileName(fileName);
        batchFile.setFileType(tradeFileType);
        batchFile.setFileUuid(UuidUtil.uuid());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        tradeBatchFileRepository.insert(batchFile);
        if (CollectionUtils.isNotEmpty(ossFileData)) {
            for (OSSObjectSummary ossFileDatum : ossFileData) {
                // 文件批处理明细保存
                TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
                batchDetail.setBatchNo(batchFile.getBatchNo());
                batchDetail.setBatchUuid(batchFile.getFileUuid());
                batchDetail.setChannel(batchFile.getChannel());
                batchDetail.setCreatedAt(batchFile.getCreatedAt());
                batchDetail.setUpdatedAt(batchFile.getUpdatedAt());
                batchDetail.setContext(StrUtil.format("{}:{}", ossFileDatum.getBucketName(), ossFileDatum.getKey()));
                tradeBatchDetailFileRepository.insert(batchDetail);
            }
        }
        return batchFile;
    }

    /**
     * 执行对账文件批处理任务
     * 1. 下载OSS文件到本地临时目录
     * 2. 上传本地临时文件到FTP
     *
     * @param batchNo         批次
     * @param channel         渠道
     * @param tradeFileType   对账文件类型
     * @param reconFileConfig 对账文件配置
     * @param tradeBatchFile  批处理文件
     * @param delimiter       分隔符
     */
    public void executeTradeBatchFileTask(String batchNo, String channel, String tradeFileType, ReconFileConfig reconFileConfig, TradeBatchFile tradeBatchFile, String delimiter) {
        try {
            // 查询文件批处理明细
            final List<TradeBatchDetailFile> tradeBatchDetailFileList = tradeBatchDetailFileWrapMapper.findAllByChannelAndBatchUuid(channel, tradeBatchFile.getFileUuid());
            // 下载OSS文件到本地临时目录
            final String localFilePath = this.downloadOssFile(channel, batchNo, tradeFileType, tradeBatchDetailFileList, delimiter);
            // 上传本地临时文件到FTP
            this.uploadFileToFTP(channel, batchNo, tradeFileType, localFilePath, reconFileConfig);
            // 更新TradeBatchFile
            tradeBatchFileRepository.updatebatchFileById(tradeBatchFile.getId(), TradeBatchProcessStatusEnum.S.name());
        } catch (Exception e) {
            log.error("executeTradeBatchFileTask error", e);
            // 更新TradeBatchFile
            tradeBatchFileRepository.updatebatchFileById(tradeBatchFile.getId(), TradeBatchProcessStatusEnum.F.name());
        }
    }

    /**
     * 下载OSS文件到本地临时目录
     * 1. 如果文件批处理明细为空,则下载空文件到本地临时目录
     * 2. 如果文件批处理明细不为空,则下载文件到本地临时目录
     *
     * @param channel                  渠道
     * @param batchNo                  批次号
     * @param tradeFileType            文件类型
     * @param tradeBatchDetailFileList 文件批处理明细
     * @param delimiter                分隔符
     * @return 本地临时文件路径
     */
    public String downloadOssFile(String channel, String batchNo, String tradeFileType, List<TradeBatchDetailFile> tradeBatchDetailFileList, String delimiter) {
        // 创建临时文件
        String localFilePath = String.format("/temp/%s/%s/%s.txt", channel, batchNo, tradeFileType);
        Path temporaryPath = Paths.get(localFilePath);
        Path parentDir = temporaryPath.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            try {
                Files.createDirectories(parentDir);
            } catch (IOException e) {
                throw new ServiceException(String.format("创建临时文件目录异常,channel:%s", channel), e);
            }
        }
        try {
            if (CollectionUtils.isEmpty(tradeBatchDetailFileList)) {
                // 写入空文件
                try {
                    FileUtils.writeByteArrayToFile(new File(localFilePath), "".getBytes(StandardCharsets.UTF_8), true);
                } catch (IOException e) {
                    throw new ServiceException("{} 写入空文件异常", channel);
                }
            } else {
                // 下载oss并写入临时文件,多个文件追加写入
                for (TradeBatchDetailFile tradeBatchDetailFile : tradeBatchDetailFileList) {
                    ossFileService.downloadFile(tradeBatchDetailFile, localFilePath, delimiter);
                }
            }
        } catch (Exception e) {
            final boolean deleteQuietly = FileUtils.deleteQuietly(new File(localFilePath));
            log.info("{}-{} 删除临时文件结果 {}！", channel, localFilePath, deleteQuietly);
            throw e;
        }

        return localFilePath;
    }

    /**
     * 上传本地临时文件到FTP
     *
     * @param channel         渠道
     * @param batchNo         批次号
     * @param tradeFileType   文件类型
     * @param localFilePath   文件路径
     * @param reconFileConfig 对账文件配置
     */
    public void uploadFileToFTP(String channel, String batchNo, String tradeFileType, String localFilePath, ReconFileConfig reconFileConfig) {
        // 初始化并连接 SFTP 客户端
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());
            log.info("{} 打开sftp成功！", channel);
        } catch (RuntimeException e) {
            throw new ServiceException(String.format("%s 打开sftp异常", channel), e);
        }
        // 上传文件
        File file = new File(localFilePath);
        try (FileInputStream stpPutInp = new FileInputStream(file)) {
            // 创建FTP文件目录
            String filePath = reconFileConfig.getFileDirectory();
            Matcher matcher = DATE_PATTERN.matcher(filePath);
            filePath = matcher.replaceAll(batchNo);
            Path temporaryPath = Paths.get(filePath);
            Path parentDir = temporaryPath.getParent();
            ftpSupport.mkdirs(parentDir.toString());
            // 上传文件
            log.info("{} 开始上传文件,本地文件 {}, ftp文件 {}", channel, localFilePath, filePath);
            ftpSupport.put(stpPutInp, filePath);
            log.info("{} 上传文件成功,本地文件 {}, ftp文件 {}", channel, localFilePath, filePath);
        } catch (Exception e) {
            throw new ServiceException(String.format("%s %s 操作文件异常", channel, tradeFileType), e);
        } finally {
            final boolean deleteQuietly = FileUtils.deleteQuietly(file);
            log.info("{}-{} 删除临时文件结果 {}！", channel, localFilePath, deleteQuietly);
            ftpSupport.disconnect();
            log.info("{} ftp链接关闭成功", channel);
        }
    }

}
