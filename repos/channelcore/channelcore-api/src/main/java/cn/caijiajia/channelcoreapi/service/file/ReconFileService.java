package cn.caijiajia.channelcoreapi.service.file;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO.FileGwTransConfigur;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.loancore.common.req.FileIncomeNoticeReq.FileIncomeItem;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 对账文件服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/4/22
 */
@Slf4j
@Service("apiReconFileService")
public class ReconFileService {
    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Autowired
    private OssService ossService;
    @Autowired
    private LockService lockService;
    @Autowired
    @Qualifier("reconFileSubmitExecutor")
    private ThreadPoolTaskExecutor reconFileSubmitExecutor;
    @Autowired
    private ContractReconFileService contractReconFileService;
    @Autowired
    private FileGwService fileGwService;
    @Value("${spring.application.name}")
    private String appName;
    @Autowired
    private DelegatorFactory delegatorFactory;
    
    /**
     * 单个对账文件处理
     * 场景: 除签章协议外其他
     *
     * @param reconFileBO 对账文件业务对象
     */
    public void handleSingleTradeBatchFile(ReconFileBO reconFileBO) {
        final TradeBatchFile tradeBatchFile = this.addTradeBatchFileTask(reconFileBO);
        if (tradeBatchFile == null || TradeBatchFileStatus.F.equals(tradeBatchFile.getProcessStatus())) {
            log.warn("{} 文件对账文件处理忽略,fileType={}", reconFileBO.getChannel(), reconFileBO.getFileType());
            return;
        }
        ThreadUtil.execute(reconFileSubmitExecutor,
                () -> this.executeTradeBatchFileTask(reconFileBO, tradeBatchFile), reconFileBO.getFileType().name());
    }

    /**
     * 协议对账文件处理
     * 场景: 除签章协议
     *
     * @param reconFileBO 对账文件业务对象
     */
    public void handleContractTradeBatchFile(ReconFileBO reconFileBO) {
        if (!Indicator.isTrue(reconFileBO.getContractDirectTransfer())) {
            // 添加完任务后，插入协议数据；之后的查询和传输，另起分片job执行
            contractReconFileService.handleContractTradeBatchFile(reconFileBO);
            return;
        }
        // 添加完任务后，直接查询并传输协议
        final TradeBatchFile tradeBatchFile = this.addTradeBatchFileTask(reconFileBO);
        if (tradeBatchFile == null || TradeBatchFileStatus.F.equals(tradeBatchFile.getProcessStatus())) {
            log.warn("{} 协议对账文件处理忽略,fileType={}", reconFileBO.getChannel(), reconFileBO.getFileType());
            return;
        }
        ThreadUtil.execute(reconFileSubmitExecutor,
                () -> contractReconFileService.executeTradeBatchFileTask(reconFileBO, tradeBatchFile), reconFileBO.getFileType().name());
    }


    /**
     * 添加回灌文件任务
     * 
     * @param rechargeRecordFileBO 回灌文件对象
     * @return List<TradeBatchFile>
     */
    public List<TradeBatchFile> addRechargeRecordTradeBatcFileTask(RechargeReconFileBO rechargeRecordFileBO) {
        ValidateUtil.validate(rechargeRecordFileBO);
        final String channel = rechargeRecordFileBO.getChannel();
        final String batchNo = rechargeRecordFileBO.getBatchNo();
        final TradeBatchFileTransfer fileTransfer = rechargeRecordFileBO.getFileTransfer();
        final Indicator isFixScene = rechargeRecordFileBO.getFixScene();
        String lockKey = String.format("addRechargeRecordTradeBatcFileTask_%s_%s_%s", channel, fileTransfer.name(), batchNo);
        return lockService.lock(lockKey, () -> {
            return rechargeRecordFileBO.getFileType().stream().map(fileType -> {
                if (Indicator.Y == isFixScene) {
                    List<TradeBatchFile> tradeBatchFileTodayList = tradeBatchFileRepository
                                  .findByChannelAndTypeAndToday(channel, fileType, rechargeRecordFileBO.getFileTransfer());
                    final String fileUuid = RandomUtil.uuid();
                    // 人工触发序号从2开始
                    String batchNoSerial = StrUtil.format("{}-{}", batchNo,"2");
                    if(!CollectionUtils.isEmpty(tradeBatchFileTodayList)) { 
                        // 当天有多次手动触发序号递增1
                        String serial = CollUtil.getLast(StrUtil.split(tradeBatchFileTodayList.stream().findFirst().map(TradeBatchFile::getBatchNo).orElse(batchNoSerial), "-"));
                        batchNoSerial = NumberUtil.isInteger(serial)?StrUtil.format("{}-{}", batchNo,Integer.valueOf(serial)+1):batchNoSerial;
                    } 
                    return this.submitRechargeRecibFileFile(channel, fileType, batchNoSerial, null, fileUuid, fileUuid, fileTransfer
                            , TradeBatchFileStatus.INIT);
                } 
                // 幂等校验 (系统执行序号只会等于1)
                final String batchNoSerial = StrUtil.format("{}-{}", batchNo, "0");
                List<TradeBatchFile> tradeBatchFileList = tradeBatchFileRepository
                        .findByChannelAndTypeAndBatch(channel, fileType, batchNoSerial, rechargeRecordFileBO.getFileTransfer());
                if (CollectionUtils.isEmpty(tradeBatchFileList)) {
                    final String fileUuid = RandomUtil.uuid();
                    return this.submitRechargeRecibFileFile(channel, fileType, batchNoSerial, null, fileUuid, fileUuid, fileTransfer
                            , TradeBatchFileStatus.INIT);
                }
                return tradeBatchFileList.stream().findFirst().orElse(null);
            }).collect(Collectors.toList());
        });
    }
    
    /**
     * 读取对账文件并生成批处理任务
     *
     * @param reconFileBO 对账文件业务对象
     * @return TradeBatchFile
     */
    public TradeBatchFile addTradeBatchFileTask(ReconFileBO reconFileBO) {
        ValidateUtil.validate(reconFileBO);
        final String channel = reconFileBO.getChannel();
        final TradeBatchFileType fileType = reconFileBO.getFileType();
        final String batchNo = reconFileBO.getBatchNo();
        String lockKey = String.format("addTradeBatchFileTask_%s_%s_%s", channel, fileType, batchNo);
        return lockService.lock(lockKey, () -> {
            // 检查是否存在处理中任务
            final List<TradeBatchFile> processingTradeBatchFileList = tradeBatchFileRepository.findByChannelAndTypeAndBatchAndStatus(channel, fileType, batchNo, TradeBatchFileStatus.P);
            if (CollectionUtils.isNotEmpty(processingTradeBatchFileList)) {
                log.warn("{} 文件对账文件处理中,fileType={}", channel, fileType);
                return null;
            }
            // 检查是否存在成功任务
            final List<TradeBatchFile> successTradeBatchFileList = tradeBatchFileRepository.findByChannelAndTypeAndBatchAndStatus(channel, fileType, batchNo, TradeBatchFileStatus.S);
            if (CollectionUtils.isNotEmpty(successTradeBatchFileList) && !Indicator.Y.equals(reconFileBO.getFixScene())) {
                log.warn("{} 文件对账文件处理成功,fileType={}", channel, fileType);
                return null;
            }
            // 读取oss文件列表
            final String bucketName = reconFileBO.getBucketName();
            final List<String> fileNames = reconFileBO.getFileNames();
            final List<OSSObjectSummary> ossFileData = Lists.newArrayList();
            for (String fileName : fileNames) {
                ossFileData.addAll(ossService.getOssFileData(bucketName, fileName));
            }
            log.info("{} 文件对账文件数量.size={},fileType={}", channel, ossFileData.size(), fileType);
            final Indicator supportEmptyFile = reconFileBO.getSupportEmptyFile();
            if (!Indicator.Y.equals(supportEmptyFile) && CollectionUtils.isEmpty(ossFileData)) {
                return this.saveTradeBatchFile(channel, fileType, batchNo, null, TradeBatchFileStatus.F);
            }
            // 拼接文件地址
            final String address = fileNames.stream().map(item -> bucketName + "/" + item).collect(Collectors.joining(","));
            // 初始化批处理任务
            TradeBatchFile tradeBatchFile = this.saveTradeBatchFile(channel, fileType, batchNo, address, TradeBatchFileStatus.P);
            if (CollectionUtils.isNotEmpty(ossFileData)) {
                for (OSSObjectSummary ossFileDatum : ossFileData) {
                    // 文件批处理明细保存
                    TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
                    batchDetail.setBatchNo(tradeBatchFile.getBatchNo());
                    batchDetail.setBatchUuid(tradeBatchFile.getFileUuid());
                    batchDetail.setChannel(tradeBatchFile.getChannel());
                    batchDetail.setContext(StrUtil.format("{}:{}", ossFileDatum.getBucketName(), ossFileDatum.getKey()));
                    tradeBatchDetailFileRepository.save(batchDetail);
                }
            }
            return tradeBatchFile;
        });
    }

    /**
     * 执行对账文件批处理任务
     * 1. 下载OSS文件到本地临时目录
     * 2. 上传本地临时文件到channelcore-OSS
     *
     * @param reconFileBO    对账文件业务对象
     * @param tradeBatchFile 批处理文件
     */
    public void executeTradeBatchFileTask(ReconFileBO reconFileBO, TradeBatchFile tradeBatchFile) {
        try {
            final String channel = reconFileBO.getChannel();
            // 查询文件批处理明细
            final List<TradeBatchDetailFile> tradeBatchDetailFileList = tradeBatchDetailFileRepository.findListByChannelAndUuid(channel, tradeBatchFile.getFileUuid());
            // 下载OSS文件到本地临时目录
            final String localFilePath = this.downloadOssFile(reconFileBO, tradeBatchDetailFileList);
            // 上传本地临时文件到OSS
            this.uploadFileToOss(reconFileBO, localFilePath);
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.S);
            tradeBatchFileRepository.update(tradeBatchFile);
        } catch (Exception e) {
            log.error("executeTradeBatchFileTask error", e);
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.F);
            tradeBatchFileRepository.update(tradeBatchFile);
        }
    }
    
    
    /**
     * 通知loancore账务文件入账
     * 
     * @param tradeBatchFile rechargeRecordFileBO
     * @param source source
     * @param fileIncomeItems  fileIncomeItems
     * @return 通知状态
     */
    public boolean notifyLoanCoreRecharge(String batchNo, String source, List<FileIncomeItem> fileIncomeItems) {
        ILoanDelegator loancore = delegatorFactory.getDelegator(ILoanDelegator.class);
        return loancore.fileIncomeNotice(batchNo, bucketName, source, fileIncomeItems);
    }
    
    /**
     * 进件文件传输
     *
     * @param rechargeRecordFileBO 回灌文件BO
     * @param tradeBatchFile     回灌文件任务对象
     * @param fileGwTrans    文件网关配置
     * @return 文件传输响应
     */
    public FileGwTransferResponseBO transfer(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile, FileGwTransConfigur fileGwTrans
            , Map<String,Object> transferExtFieid) {
        String channel = rechargeRecordFileBO.getChannel();
        String interfaceId = fileGwTrans.getInterfaceId();
        String srcPath = fileGwTrans.getSrcPath();
        Map<String, Object> extField = new HashMap<>(16);
        extField.put("channel", channel);
        extField.put("fileSerial", tradeBatchFile.getFileUuid());
        extField.put("batchNo", tradeBatchFile.getBatchNo());
        extField.put("fileType", tradeBatchFile.getFileType());
        Date startDate = ObjectUtil.defaultIfNull(DateUtil.toDate(rechargeRecordFileBO.getStartDate()), new Date());
        extField.put("startDateYYYMMDD",cn.hutool.core.date.DateUtil.format(startDate, DateUtil.ID_CARD_VALID_DATE_FORMAT_OCR));
        if (transferExtFieid != null) {
            extField.putAll(transferExtFieid);
        }
        if (StringUtils.isBlank(interfaceId)) {
            interfaceId = "d."+appName+"." + channel.toLowerCase() + "." + rechargeRecordFileBO.getFileTransfer().name().toLowerCase()+
                    "." + tradeBatchFile.getFileType().name().toLowerCase();
        }
        FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
        fileGwTransferBO.setBizSerial(tradeBatchFile.getFileUuid());
        fileGwTransferBO.setInterfaceId(interfaceId);
        if (StringUtils.isNotBlank(srcPath)) {
            fileGwTransferBO.setSrcPath(srcPath);
        }
        fileGwTransferBO.setExtField(extField);
        fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());
        FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);
        return fileGwTransferResponseBO;
    }

    /**
     * 上传本地临时文件到FTP
     *
     * @param reconFileBO   对账文件业务对象
     * @param localFilePath 文件路径
     */
    public void uploadFileToOss(ReconFileBO reconFileBO, String localFilePath) {
        final String channel = reconFileBO.getChannel();
        final String batchNo = reconFileBO.getBatchNo();
        final TradeBatchFileType fileType = reconFileBO.getFileType();
        // 上传文件
        File file = new File(localFilePath);
        try (FileInputStream stpPutInp = new FileInputStream(file)) {
            // 上传文件
            String fileName = String.format("%s.txt", fileType.name());
            String filePath = String.format("channelcore/recon/%s/%s", channel, batchNo);
            String fileFullName = String.format("%s/%s", filePath, fileName);
            log.info("{} 开始上传文件,本地文件 {}, oss文件 {}", channel, localFilePath, fileFullName);
            ossService.uploadTxtFile(fileName, filePath, stpPutInp);
            log.info("{} 上传文件成功,本地文件 {}, oss文件 {}", channel, localFilePath, fileFullName);
        } catch (Exception e) {
            throw new ServiceException(String.format("%s %s 操作文件异常", channel, fileType.name()), e);
        } finally {
            final boolean deleteQuietly = FileUtils.deleteQuietly(file);
            log.info("{}-{} 删除临时文件结果 {}！", channel, localFilePath, deleteQuietly);
        }
    }

    /**
     * 下载OSS文件到本地临时目录
     * 1. 如果文件批处理明细为空,则下载空文件到本地临时目录
     * 2. 如果文件批处理明细不为空,则下载文件到本地临时目录
     *
     * @param reconFileBO              对账文件业务对象
     * @param tradeBatchDetailFileList 文件批处理明细
     * @return 本地临时文件路径
     */
    public String downloadOssFile(ReconFileBO reconFileBO, List<TradeBatchDetailFile> tradeBatchDetailFileList) {
        // 创建临时文件
        final String channel = reconFileBO.getChannel();
        final String batchNo = reconFileBO.getBatchNo();
        final TradeBatchFileType fileType = reconFileBO.getFileType();
        String localFilePath = String.format("/tmp/%s/%s/%s.txt", channel, batchNo, fileType.name());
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
                    ossService.downloadFile(tradeBatchDetailFile, localFilePath, reconFileBO.getDelimiter());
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
     * 保存批处理任务
     *
     * @param channel              渠道
     * @param fileType             文件类型
     * @param batchNo              批次号
     * @param address              文件地址
     * @param tradeBatchFileStatus 批处理任务状态
     * @return TradeBatchFile
     */
    private TradeBatchFile saveTradeBatchFile(String channel, TradeBatchFileType fileType, String batchNo, String address, TradeBatchFileStatus tradeBatchFileStatus) {
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setChannel(channel);
        tradeBatchFile.setFileType(fileType);
        tradeBatchFile.setFileUuid(RandomUtil.uuid());
        tradeBatchFile.setBatchNo(batchNo);
        tradeBatchFile.setSuperiorNo(tradeBatchFile.getFileUuid());
        tradeBatchFile.setFileTransfer(TradeBatchFileTransfer.O);
        tradeBatchFile.setProcessStatus(tradeBatchFileStatus);
        tradeBatchFile.setFileName(fileType.getFileName());
        tradeBatchFile.setAddress(address);
        tradeBatchFileRepository.save(tradeBatchFile);
        return tradeBatchFile;
    }
    
    /**
     * 保存批处理任务
     * @param channel 渠道
     * @param fileType 文件类型
     * @param batchNo 批次号
     * @param address 桶:oss地址
     * @param fileUuid 文件任务UUID
     * @param superiorNo 父任务UUID 。
     *   当文件任务是目录情况下可以拆子任务,子任务对应多条batch_detail_file数据
     * @param transfer 回灌|回传
     * @param tradeBatchFileStatus 状态
     * @return TradeBatchFile
     */
    @Transactional(transactionManager = "transactionManager")
    public TradeBatchFile submitRechargeRecibFileFile(String channel, TradeBatchFileType fileType, String batchNo, String address, 
            String fileUuid, String superiorNo, TradeBatchFileTransfer transfer, TradeBatchFileStatus tradeBatchFileStatus) {
        TradeBatchFile tradeBatchFile = new TradeBatchFile();
        tradeBatchFile.setChannel(channel);
        tradeBatchFile.setFileType(fileType);
        tradeBatchFile.setFileUuid(fileUuid);
        tradeBatchFile.setBatchNo(batchNo);
        tradeBatchFile.setSuperiorNo(superiorNo);
        tradeBatchFile.setFileTransfer(transfer);
        tradeBatchFile.setProcessStatus(tradeBatchFileStatus);
        tradeBatchFile.setFileName(fileType.getFileName());
        tradeBatchFile.setAddress(address);
        tradeBatchFileRepository.save(tradeBatchFile);
        // 分片任务插入一条记录
        TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
        batchDetail.setBatchNo("0"); //默认0分片
        batchDetail.setBatchUuid(tradeBatchFile.getFileUuid());
        batchDetail.setChannel(tradeBatchFile.getChannel());
        batchDetail.setContext(tradeBatchFileStatus.name());
        tradeBatchDetailFileRepository.save(batchDetail);
        return tradeBatchFile;
    }
    
}
