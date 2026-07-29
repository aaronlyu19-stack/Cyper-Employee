package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.components.config.FilePushRuleConfigs;
import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.components.integration.file.OssFileService;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.constants.channelfront.Constants;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.repository.entity.ReconFileConfig;
import cn.caijiajia.channelcore.repository.entity.TradeBatchDetailFile;
import cn.caijiajia.channelcore.repository.entity.TradeBatchFile;
import cn.caijiajia.channelcore.repository.settlerule.ReconFileConfigRepo;
import cn.caijiajia.channelcore.repository.settlerule.TradeBatchDetailFileRepo;
import cn.caijiajia.channelcore.repository.settlerule.TradeBatchFileRepo;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 快手钱包对账文件推送
 *
 * @author wuxiaoxing
 * @date 2023/8/13 0:16
 */
@Service
@Slf4j
public class BaseFilePushService {

    protected Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ReconFileConfigRepo reconFileConfigRepo;

    @Autowired
    private TradeBatchFileRepo tradeBatchFileRepo;

    @Autowired
    private OssService ossService;
    @Autowired
    private ConfigFilePushDataService configFilePushDataService;
    @Autowired
    private TradeBatchDetailFileRepo tradeBatchDetailFileRepo;
    @Autowired
    @Qualifier("fileHandleServiceMap")
    private Map<String, IFileHandleService> fileHandleServiceMap;

    @Autowired
    private OssFileService ossFileService;

    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    @Autowired
    private FilePushRuleConfigs filePushRuleConfigs;

    /**
     * 文件推送函数。
     * 用于根据渠道、批次号和文件类型将文件推送到指定位置。
     * 在推送前，会检查是否已有相同渠道、批次号和文件类型的文件存在，如果存在则忽略推送。
     * 推送过程包括：初始化文件信息、生成文件、上传文件。
     *
     * @param channel  渠道标识，用于区分不同的数据来源。
     * @param batchNo  批次号，用于标识一批数据。
     * @param fileType 文件类型，用于区分不同格式的数据文件。
     * @throws Exception 如果文件生成或上传过程中发生错误，则抛出异常。
     */
    public void filePush(String channel, String batchNo, String fileType) throws Exception {
        // 根据渠道和文件类型查询文件配置信息
        ReconFileConfig reconFileConfig = reconFileConfigRepo.queryByChannelAndFileType(channel, fileType);
        // 幂等检查
        TradeBatchFile tradeBatchFile = null;
        List<TradeBatchFile> batchList = tradeBatchFileRepo.findAllByChannelAndFileTypeAndBatchNo(channel, fileType, batchNo);
        if (CollectionUtils.isNotEmpty(batchList)) {
            final boolean match = batchList.stream()
                    .anyMatch(batchFile -> !TradeBatchProcessStatusEnum.F.name().equals(batchFile.getProcessStatus()));
            if (match) {
                logger.info(">>>{} 检测到 {},{} 已存在,忽略!", channel, fileType, batchNo);
                return;
            }
            tradeBatchFile = batchList.stream()
                    .filter(batchFile -> TradeBatchProcessStatusEnum.F.name().equals(batchFile.getProcessStatus()))
                    .findFirst().orElse(null);
        }
        if (tradeBatchFile == null) {
            // 初始化文件批次信息
            tradeBatchFile = this.initBatchFile(channel, batchNo, fileType, reconFileConfig);
        }

        try {
            // 生成文件内容
            String localFilePath = this.generateFile(reconFileConfig, batchNo, tradeBatchFile);
            // 上传文件
            ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(Constants.HB_ROUTENAME);
            String interfaceCode = channelConfigBo.getInterfaceCodeMap().get(reconFileConfig.getFileType());
            if (StringUtils.isNotBlank(interfaceCode)) {
                logger.info("{} {} filePush by fileGw", channel, fileType);
                this.uploadReconFileByFileGw(channel, batchNo, localFilePath, reconFileConfig);
            } else {
                this.uploadReconFile(channel, batchNo, localFilePath, reconFileConfig);
            }
            // 更新文件批次信息
            this.updateTradeBatchFile(tradeBatchFile, TradeBatchProcessStatusEnum.S);
        } catch (Exception e) {
            // 更新文件批次信息
            updateTradeBatchFile(tradeBatchFile, TradeBatchProcessStatusEnum.F);
            logger.error("{} {} filePush error", channel, fileType, e);
            throw e;
        }

    }

    /**
     * 更新交易批次文件的状态。
     * <p>
     * 该方法用于将交易批次文件的状态更新为指定的处理状态。它首先更新批次文件的更新时间，
     * 然后设置新的处理状态，最后通过主键选择性地更新数据库中的批次文件记录。
     * </p>
     *
     * @param tradeBatchFile              交易批次文件对象，包含需要更新的数据。
     * @param tradeBatchProcessStatusEnum 交易批次的处理状态枚举，用于指定新的处理状态。
     * @see TradeBatchFile
     * @see TradeBatchProcessStatusEnum
     */
    private void updateTradeBatchFile(TradeBatchFile tradeBatchFile, TradeBatchProcessStatusEnum tradeBatchProcessStatusEnum) {
        tradeBatchFile.setUpdatedAt(new Date());
        tradeBatchFile.setProcessStatus(tradeBatchProcessStatusEnum.name());
        tradeBatchFileRepo.updateByPrimaryKey(tradeBatchFile);
    }

    /**
     * 初始化交易批量文件信息。
     * <p>
     * 本方法用于在处理批量交易文件前，初始化文件的相关信息并存储到数据库中。
     * 这些信息包括批次号、渠道、文件名、文件类型等，为后续的文件处理提供了必要的元数据。
     * 使用UUID作为文件的唯一标识，确保每个文件在系统中的唯一性。
     * 根据配置的内部OSS桶名称和文件地址，构造文件的存储路径，为文件的存储和检索提供便利。
     *
     * @param channel         文件的渠道来源，用于区分不同渠道的交易文件。
     * @param batchNo         批次号，用于标识同一渠道同一时间点的批量文件。
     * @param fileType        文件类型，用于区分不同类型的交易文件，如入账文件、对账文件等。
     * @param reconFileConfig 对比文件的配置信息，包含文件名、内部OSS桶名称和文件地址等。
     * @return 初始化后的交易批量文件对象，包含所有必要的文件信息。
     */
    private TradeBatchFile initBatchFile(String channel, String batchNo, String fileType, ReconFileConfig reconFileConfig) {
        TradeBatchFile batchFile = new TradeBatchFile();
        batchFile.setBatchNo(batchNo);
        batchFile.setChannel(channel);
        batchFile.setCreatedAt(new Date());
        batchFile.setUpdatedAt(new Date());
        batchFile.setFileName(reconFileConfig.getFileName());
        batchFile.setFileType(fileType);
        batchFile.setFileUuid(UUID.randomUUID().toString());
        batchFile.setProcessStatus(TradeBatchProcessStatusEnum.P.name());
        batchFile.setFileTransfer(TradeBatchFileTransfer.O.name());
        batchFile.setSuperiorNo(batchFile.getFileUuid());
        batchFile.setAddress(Joiner.on("/").join(reconFileConfig.getInnerOssBucketName(), reconFileConfig.getInnerFileAdress()));
        tradeBatchFileRepo.save(batchFile);
        return batchFile;
    }


    /**
     * 通过SFTP上传对账文件。
     *
     * @param channel         通道标识，用于记录和区分不同的上传通道。
     * @param batchNo         批次号，用于标识文件的批次，通常与文件日期一起用于文件的命名和管理。
     * @param localFilePath   本地文件路径，指定待上传文件在本地的存储路径。
     * @param reconFileConfig 对账文件上传的配置信息，包括SFTP服务器的地址、端口、用户名和密码等。
     * @throws RuntimeException 当SFTP连接失败或文件上传过程中出现异常时抛出。
     */
    private void uploadReconFile(String channel, String batchNo, String localFilePath, ReconFileConfig reconFileConfig) {
        // 连接SFTP服务器
        FtpSupport ftpSupport = ftpConnect(reconFileConfig);
        FileInputStream stpPutInp = null;
        File file = new File(localFilePath);
        if (!file.exists()) {
            log.error("{} 文件不存在,本地文件:{}", channel, localFilePath);
            throw new RuntimeException("文件不存在");
        }
        try {
            log.info("{} 开始上传文件,本地文件:{}", channel, localFilePath);
            // 根据批次号获取文件日期，用于构建服务器上的文件目录
            String fileDate = DateUtil.getDateAddN(batchNo, -1);
            // 在SFTP服务器上创建文件目录
            String fileDirectory = String.format(reconFileConfig.getFileDirectory(), fileDate);
            ftpSupport.mkdirsFiles(fileDirectory);

            // 打开本地文件的输入流，准备上传
            final Optional<IFileHandleService> fileHandleService = this.getFileHandleService(reconFileConfig.getChannel(), reconFileConfig.getFileType());
            String context = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
            if (StringUtils.isNotBlank(context) && fileHandleService.isPresent() && fileHandleService.get().isEncrypt()) {
                FileUtils.writeByteArrayToFile(file, fileHandleService.get().encrypt(context), false);
            }
            // 根据通道、文件类型和批次号获取文件名，用于在服务器上命名文件
            final String fileName = String.format(reconFileConfig.getFilePreFix(), fileDate);
            stpPutInp = new FileInputStream(localFilePath);
            String dst = Joiner.on("/").join(fileDirectory, fileName);
            log.info("{} file push ftpPath={},dst={}", channel, fileDate, dst);
            // 上传文件到SFTP服务器
            ftpSupport.put(stpPutInp, dst);
            log.info("{} 上传文件成功 dst:{}", channel, dst);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("操作文件异常", e);
        } finally {
            // 关闭文件输入流，删除本地文件，断开 SFTP 连接
            try {
                if (stpPutInp != null) {
                    stpPutInp.close();
                }
            } catch (IOException e) {
                // 记录关闭流过程中出现的异常信息
                log.error("关闭流异常", e);
            }
            // 删除本地的临时文件，避免占用磁盘空间
            FileUtils.deleteQuietly(file);
            // 断开与SFTP服务器的连接，释放网络资源
            ftpSupport.disconnect();
        }
    }

    /**
     * 通过SFTP上传对账文件。
     *
     * @param channel         通道标识，用于记录和区分不同的上传通道。
     * @param batchNo         批次号，用于标识文件的批次，通常与文件日期一起用于文件的命名和管理。
     * @param localFilePath   本地文件路径，指定待上传文件在本地的存储路径。
     * @param reconFileConfig 对账文件上传的配置信息，包括SFTP服务器的地址、端口、用户名和密码等。
     * @throws RuntimeException 当SFTP连接失败或文件上传过程中出现异常时抛出。
     */
    private void uploadReconFileByFileGw(String channel, String batchNo, String localFilePath, ReconFileConfig reconFileConfig) {
        File file = new File(localFilePath);
        if (!file.exists()) {
            log.error("{} 文件不存在,本地文件:{}", channel, localFilePath);
            throw new RuntimeException("文件不存在");
        }
        try {
            log.info("{} 开始上传文件,本地文件:{}", channel, localFilePath);
            ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(Constants.HB_ROUTENAME);
            String interfaceCode = channelConfigBo.getInterfaceCodeMap().get(reconFileConfig.getFileType());
            Checker.checkTrueThrowSeverException(interfaceCode != null, ChannelBusinessErrorEnum.SERVICE_ERROR, "没有配置文件接口编号");
            String ossFilePath = upToOss(channel, localFilePath, reconFileConfig);
            upToSftpFromOssByFileGw(channel, batchNo, reconFileConfig, ossFilePath, interfaceCode);
        } catch (Exception e) {
            throw new RuntimeException("操作文件异常", e);
        } finally {
            // 删除本地的临时文件，避免占用磁盘空间
            FileUtils.deleteQuietly(file);

        }
    }

    private void upToSftpFromOssByFileGw(String channel, String batchNo, ReconFileConfig reconFileConfig, String ossFilePath, String interfaceCode) throws Exception {
        // 根据批次号获取文件日期，用于构建服务器上的文件目录
        String fileDate = DateUtil.getDateAddN(batchNo, -1);
        // 在SFTP服务器上创建文件目录
        String fileDirectory = String.format(reconFileConfig.getFileDirectory(), fileDate);
        // 根据通道、文件类型和批次号获取文件名，用于在服务器上命名文件
        final String fileName = String.format(reconFileConfig.getFilePreFix(), fileDate);
        String dst = Joiner.on("/").join(fileDirectory, fileName);
        log.info("{} file push ftpPath={},dst={}", channel, fileDate, dst);
        fileIntegrationService.ossToSftpByFileGw(ossFilePath, dst, interfaceCode);
        // 上传文件到SFTP服务器
        log.info("{} 上传文件成功 dst:{}", channel, dst);
    }

    private String upToOss(String channel, String localFilePath, ReconFileConfig reconFileConfig) throws IOException {
        AliyunVaultContext.removeAccount();
        String folderName = "xdchannelcore/reconfile/" + channel + "/" + reconFileConfig.getFileType();
        String ossFileName = java.util.UUID.randomUUID().toString();
        String ossFilePath = Joiner.on("/").join(folderName, ossFileName);

        try (InputStream inputStream = Files.newInputStream(Paths.get(localFilePath))) {
            // 上传文件
            log.info("{} 开始上传文件,本地文件 {}, oss文件 {}", channel, localFilePath, ossFilePath);
            ossFileService.uploadFile(inputStream, bucketName, folderName, ossFileName);
            log.info("{} 上传文件成功,本地文件 {}, oss文件 {}", channel, localFilePath, ossFilePath);
        } catch (Exception e) {
            throw new ServiceException(String.format("%s %s 操作文件异常", channel, reconFileConfig.getFileType()), e);
        }
        // 上传文件
        return ossFilePath;
    }

    /**
     * 连接到FTP服务器。
     * <p>
     * 通过提供的ReconFileConfig配置信息，初始化并连接到一个SFTP服务器。此方法尝试建立一个SFTP连接，
     * 并在成功连接后返回一个FtpSupport实例，用于后续的文件操作。如果连接失败，将记录错误信息。
     *
     * @param reconFileConfig 配置对象，包含连接SFTP服务器所需的URL、端口、用户名和密码。
     * @return FtpSupport 实例，用于SFTP文件操作。
     */
    private FtpSupport ftpConnect(ReconFileConfig reconFileConfig) {
        // 初始化并连接 SFTP 客户端
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ftpSupport.connect(reconFileConfig.getUrl(), reconFileConfig.getPort(), reconFileConfig.getUserName(),
                    reconFileConfig.getUserPws());
            log.info("{} 打开sftp成功！", reconFileConfig.getChannel());
        } catch (RuntimeException e) {
            log.error("{} 打开sftp异常", reconFileConfig.getChannel(), e);
        }
        return ftpSupport;
    }


    /**
     * 根据给定的配置生成文件。该方法主要负责从OSS服务中下载指定路径下的文件，解析这些文件，并将解析结果写入本地文件。
     *
     * @param reconFileConfig 重建文件的配置，包含文件类型、OSS桶名称、文件地址等信息。
     * @param batchNo         批次号，用于标识数据的批次。
     * @param tradeBatchFile  文件批次信息
     */
    private String generateFile(ReconFileConfig reconFileConfig, String batchNo, TradeBatchFile tradeBatchFile) throws Exception {
        // 记录开始解析的日志信息
        final String channel = reconFileConfig.getChannel();
        final String fileType = reconFileConfig.getFileType();
        final String innerOssBucketName = reconFileConfig.getInnerOssBucketName();
        final String innerFileAdress = reconFileConfig.getInnerFileAdress();
        logger.info(">>> {} 开始解析 fileType:{}, buketName:{}, ossAddress:{}, ", channel, fileType, innerOssBucketName, innerFileAdress);

        // 用于存储解析结果的数据列表
        List<FileInfo> dataList = new ArrayList<>();
        // 列出指定桶和地址下的所有对象
        ObjectListing listing = ossService.listObjects(innerOssBucketName, innerFileAdress);
        List<OSSObjectSummary> ossObjectSummaries = Lists.newArrayList();
        if (listing != null && CollectionUtils.isNotEmpty(listing.getObjectSummaries())) {
            // 过滤掉地址相同的对象，并收集剩余的对象概要
            ossObjectSummaries = listing.getObjectSummaries().stream()
                    .filter(ossObjectSummary -> !innerFileAdress.equals(ossObjectSummary.getKey()))
                    .distinct()
                    .collect(Collectors.toList());
        }
        if (filePushRuleConfigs.getCheckFileName()) {
            checkModifyDate(batchNo, ossObjectSummaries, channel);
        }
        // 再次检查收集到的对象概要列表是否为空，如果为空，则写入空数据到本地文件并返回
        if (CollectionUtils.isEmpty(ossObjectSummaries)) {
            logger.warn(">>>{} 检测到 {},{} 内容为空!", channel, innerOssBucketName, innerFileAdress);
        } else {
            // 记录文件数量和文件类型的日志信息
            logger.info("{} 文件对账文件数量.size={},fileType={}", channel, ossObjectSummaries.size(), fileType);

            for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
                try (
                        InputStream inputStream = ossService.downloadFile(innerOssBucketName, ossObjectSummary.getKey());
                        Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                ) {
                    // 下载指定的OSS对象并打开输入流
                    logger.info(">>>>>{} 开始下载OSS桶 , bucketName:{},key:{}", channel, ossObjectSummary.getBucketName(), ossObjectSummary.getKey());

                    @SuppressWarnings("resource") CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                    logger.info("{} csvParser.getRecordNumbe={},fileType={}", channel, csvParser.getRecordNumber(), fileType);
                    // 处理文件
                    this.getFileHandleService(channel, fileType).ifPresent(iFileHandleService -> iFileHandleService.handleFileData(csvParser, batchNo, reconFileConfig, dataList));
                    // 文件批处理明细保存
                    this.saveTradeBatchDetail(tradeBatchFile, ossObjectSummary);
                } catch (Exception e) {
                    // 记录解析文件异常的日志
                    logger.warn("{} 解析文件异常", channel, e);
                    throw new RuntimeException("解析文件异常", e);
                }
            }
        }
        // 将解析结果写入本地文件
        return this.writeFileLocal(batchNo, fileType, dataList, reconFileConfig);
    }

    /**
     * 检查文件名是否匹配批次号。
     * <p>
     * 此方法用于检查OSS对象列表中的文件名是否与给定的批次号匹配。
     * 如果存在不匹配的文件，则记录错误信息并抛出一个异常。
     *
     * @param batchNo         批次号，用于匹配文件名。
     * @param ossObjectSummaries OSS对象列表，包含文件名信息。
     * @param channel         渠道名称，用于记录错误信息。
     */
    private void checkModifyDate(String batchNo, List<OSSObjectSummary> ossObjectSummaries, String channel) throws Exception{
        // 判断是否所有文件都为当前批次的文件
        boolean anyFileDoesNotMatch = ossObjectSummaries.stream()
                .anyMatch(obj -> {
                    String fileModifiedDate = DateFormatUtils.format(obj.getLastModified(), "yyyyMMdd");
                    logger.info("文件更新时间：{}, 当前批次号：{}", fileModifiedDate, batchNo);
                    return !fileModifiedDate.equals(batchNo);
                });
        if (anyFileDoesNotMatch) {
            logger.error("存在非本批次的文件: channel:{}, batchNo:{}", channel, batchNo);
            throw new RuntimeException("存在非本批次的文件");
        }
    }

    /**
     * 保存交易批次的详细信息。
     * <p>
     * 此方法用于将交易批次文件的详细信息保存到数据库中。它通过提取交易批次文件和OSS对象摘要的信息，
     * 创建一个新的交易批次详细文件对象，并将其插入到数据库中。
     * 这样做的目的是为了记录每个交易批次文件在OSS中的存储位置和其他相关信息，以便于后续的查询和处理。
     *
     * @param tradeBatchFile   交易批次文件对象，包含批次号、UUID、渠道等信息。
     * @param ossObjectSummary OSS对象摘要，包含存储桶名称和对象键，用于定位文件在OSS中的位置。
     */
    private void saveTradeBatchDetail(TradeBatchFile tradeBatchFile, OSSObjectSummary ossObjectSummary) {
        TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
        batchDetail.setBatchNo(tradeBatchFile.getBatchNo());
        batchDetail.setBatchUuid(tradeBatchFile.getFileUuid());
        batchDetail.setChannel(tradeBatchFile.getChannel());
        batchDetail.setCreatedAt(tradeBatchFile.getCreatedAt());
        batchDetail.setUpdatedAt(tradeBatchFile.getCreatedAt());
        batchDetail.setContext(StrUtil.format("{}:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey()));
        tradeBatchDetailFileRepo.save(batchDetail);
    }

    /**
     * 根据渠道和文件类型获取文件处理服务。
     * <p>
     * 此方法通过合并渠道和文件类型字符串，并使用下划线连接，来从文件处理服务映射中检索相应的文件处理服务实例。
     * 这种方式允许灵活地根据渠道和文件类型的组合来定位特定的文件处理逻辑。
     *
     * @param channel  渠道标识，用于区分不同的渠道来源。
     * @param fileType 文件类型标识，用于区分不同类型的文件。
     * @return 返回对应的文件处理服务接口实例，用于执行特定渠道和文件类型的处理操作。
     */
    private Optional<IFileHandleService> getFileHandleService(String channel, String fileType) {
        return Optional.ofNullable(fileHandleServiceMap.get(Joiner.on("_").join(channel, fileType)));
    }


    /**
     * 将数据写入本地文件。
     * 此方法用于根据给定的数据列表和配置信息，生成特定格式的文件并保存到本地。
     *
     * @param batchNo         批次号，用于标识本次数据的批次。
     * @param fileType        文件类型，用于指定生成的文件类型。
     * @param dataList        数据列表，包含需要写入文件的具体数据信息。
     * @param reconFileConfig 重建文件的配置信息，包含文件名前缀、通道、文件类型等配置。
     * @throws Exception 如果写文件过程中发生异常，则抛出。
     */
    private String writeFileLocal(String batchNo, String fileType, List<FileInfo> dataList, ReconFileConfig reconFileConfig) throws Exception {
        // 根据数据列表和配置信息构建文件内容的列表
        List<String> contextList = configFilePushDataService.buildContext(dataList, reconFileConfig.getChannel(), reconFileConfig.getFileType());
        // 根据批次号、文件类型和配置信息生成文件名和文件路径
        String fileDate = DateUtil.getDateAddN(batchNo, -1);
        String localFileName = String.format(reconFileConfig.getFilePreFix(), fileDate);
        String localFile = String.format("/Users/xiayu/Desktop/%s/%s/%s", reconFileConfig.getChannel(), fileType, localFileName);
        if (CollectionUtils.isNotEmpty(contextList)) {
            try {
                for (String context : contextList) {
                    FileUtils.writeByteArrayToFile(new File(localFile), (context + "\n").getBytes(StandardCharsets.UTF_8), true);
                }
            } catch (Exception e) {
                logger.error(reconFileConfig.getChannel() + "生成文件异常.", e);
                throw new RuntimeException("生成文件异常.", e);
            }
        } else {
            FileUtils.writeByteArrayToFile(new File(localFile), "".getBytes(StandardCharsets.UTF_8), true);
        }
        return localFile;
    }

}
