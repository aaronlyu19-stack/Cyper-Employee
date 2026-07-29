package cn.caijiajia.channelcoreapi.service.file;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.contract.ContractDetailFileCode;
import cn.caijiajia.channelcoreapi.constants.contract.ContractPostbackScene;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.contract.ContractDetailFileExtendInfo;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.ContractDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.filegw.FileGwService;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.esign.common.bo.SnapshotResponse;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.contract.ContractScene.*;


/**
 * 协议对账文件处理
 *
 * @author liuchenglong
 * @date 2025-05-08 20:23
 */
@Slf4j
@Service("apiContractReconFileService")
public class ContractReconFileService {
    /**
     * OSS账号
     */
    private static final String OSS_ACCOUNT = "bigdata";

    /**
     * 虚拟协议模版code，用户初始化协议明细占位使用
     */
    private static final String VIRTUAL_TEMPLATE = "virtual_template";
    /**
     * 上传协议文件接口格式
     */
    private static final String UPLOAD_CONTRACT_INTERFACE_FORMAT = "u.channelcore.%s.signed.contract";

    /**
     * csv每行字段格式样例:channel,uid,cuid,授信渠道流水号,lawId,授信申请日期,渠道订单号,渠道放款流水号,orderNo,lendSerial,借款成功日期
     */
    private static final List<String> FIELD_FORMAT_SAMPLE_LIST =
            Arrays.asList(
                    "channel",
                    "uid",
                    "cuid",
                    "channelCreditApplySerial",
                    "lawId",
                    "creditApplyDate",
                    "channelLoanId",
                    "channelLendSerial",
                    "orderNo",
                    "lendSerial",
                    "lentDate",
                    "bindCardIdentifier"
            );

    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;
    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;

    @Autowired
    private OssDelegator ossDelegator;

    @Autowired
    private FileGwService fileGwService;

    @Autowired
    private EsignFeignDelegator esignFeignDelegator;
    @Autowired
    @Qualifier("reconFileSubmitExecutor")
    private ThreadPoolTaskExecutor reconFileSubmitExecutor;
    @Autowired
    private LockService lockService;
    @Autowired
    private OssService ossService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ContractDetailFileRepository contractDetailFileRepository;

    /**
     * 批量文件处理
     *
     * @param reconFileBO 对账文件业务对象
     */
    public void handleContractTradeBatchFile(ReconFileBO reconFileBO) {
        TradeBatchFileType fileType = reconFileBO.getFileType();
        final TradeBatchFile tradeBatchFile = this.addTradeBatchFileTask(reconFileBO);
        if (tradeBatchFile == null || TradeBatchFileStatus.F.equals(tradeBatchFile.getProcessStatus())) {
            log.warn("{} 协议对账文件处理忽略,fileType={}", reconFileBO.getChannel(), fileType);
            return;
        }
        String superiorNo = tradeBatchFile.getSuperiorNo();
        ThreadUtil.execute(reconFileSubmitExecutor,
                () -> this.initContractPostbackDetail(superiorNo, reconFileBO, tradeBatchFile), fileType.name());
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
        return lockService.lock(lockKey, () -> this.initTradeBatchFile(reconFileBO));
    }

    public TradeBatchFile initTradeBatchFile(ReconFileBO reconFileBO) {
        final String channel = reconFileBO.getChannel();
        final TradeBatchFileType fileType = reconFileBO.getFileType();
        final String batchNo = reconFileBO.getBatchNo();
        final boolean isFixScene = Indicator.isTrue(reconFileBO.getFixScene());
        // 获取当前期次对应的 文件记录
        List<TradeBatchFile> tradeBatchFileList = tradeBatchFileRepository.findByChannelAndTypeAndBatch(channel, fileType, batchNo, TradeBatchFileTransfer.O);
        boolean hasProcess = tradeBatchFileList.stream()
                .anyMatch(it -> TradeBatchFileStatus.P.equals(it.getProcessStatus())
                        || TradeBatchFileStatus.INIT.equals(it.getProcessStatus()));
        // 检查是否存在处理中任务
        if (hasProcess) {
            log.warn("{} 文件对账文件处理中,fileType={}", channel, fileType);
            return null;
        }
        // 检查是否存在处理完成的任务
        if (CollectionUtils.isNotEmpty(tradeBatchFileList) && !isFixScene) {
            log.warn("{} 文件对账文件处理完成,fileType={}", channel, fileType);
            return null;
        }
        String superiorNo = batchNo;
        if (isFixScene) {
            // 手工修复
            superiorNo = getSuperiorNo(batchNo, tradeBatchFileList);
        }
        // 读取oss文件列表
        final String bucketName = reconFileBO.getBucketName();
        final List<String> fileNames = reconFileBO.getFileNames();
        final List<OSSObjectSummary> ossFileData = Lists.newArrayList();
        for (String fileName : fileNames) {
            ossFileData.addAll(ossService.getOssFileData(bucketName, fileName));
        }
        log.info("{} 文件对账文件数量.size={},fileType={}", channel, ossFileData.size(), fileType);
        if (CollectionUtils.isEmpty(ossFileData)) {
            return this.saveTradeBatchFile(channel, fileType, batchNo, superiorNo, null, TradeBatchFileStatus.F);
        }
        // 拼接文件地址
        final String address = fileNames.stream().map(item -> bucketName + "/" + item).collect(Collectors.joining(","));
        // 初始化批处理任务
        TradeBatchFile tradeBatchFile = this.saveTradeBatchFile(channel, fileType, batchNo, superiorNo, address, TradeBatchFileStatus.INIT);
        if (CollectionUtils.isNotEmpty(ossFileData)) {
            for (OSSObjectSummary ossFileDatum : ossFileData) {
                // 文件批处理明细保存
                TradeBatchDetailFile batchDetail = new TradeBatchDetailFile();
                batchDetail.setBatchNo(tradeBatchFile.getBatchNo());
                batchDetail.setBatchUuid(tradeBatchFile.getFileUuid());
                batchDetail.setChannel(tradeBatchFile.getChannel());
                batchDetail.setContext(String.format("%s:%s", ossFileDatum.getBucketName(), ossFileDatum.getKey()));
                tradeBatchDetailFileRepository.save(batchDetail);
            }
        }
        return tradeBatchFile;
    }

    private String getSuperiorNo(String batchNo, List<TradeBatchFile> tradeBatchFileList) {
        if (CollectionUtils.isEmpty(tradeBatchFileList)) {
            return batchNo;
        }
        int currentIndex = tradeBatchFileList.stream()
                .filter(file -> StringUtils.isNotBlank(file.getSuperiorNo())).map(file -> {
                    String[] arr = file.getSuperiorNo().split("-");
                    Integer index = null;
                    if (arr.length > 1) {
                        String indexString = arr[arr.length - 1];
                        index = NumberUtil.isInteger(indexString) ? Integer.parseInt(indexString) : null;
                    }
                    return index == null ? 0 : index;
                }).max(Comparator.comparingInt(o -> o)).orElse(0);
        return batchNo + "-" + (currentIndex + 1);
    }


    /**
     * 保存批处理任务
     *
     * @param channel              渠道
     * @param fileType             文件类型
     * @param batchNo              批次号
     * @param superiorNo           上级批次号：默认为批次号，如果多次人工补跑后，则为批次号依次递增1拼接得到的字符
     * @param address              文件地址
     * @param tradeBatchFileStatus 批处理任务状态
     * @return TradeBatchFile
     */
    private TradeBatchFile saveTradeBatchFile(String channel,
                                              TradeBatchFileType fileType,
                                              String batchNo,
                                              String superiorNo,
                                              String address,
                                              TradeBatchFileStatus tradeBatchFileStatus) {
        String fileUuid = RandomUtil.uuid();
        TradeBatchFile tradeBatchFile = new TradeBatchFile()
                .setChannel(channel)
                .setFileType(fileType)
                .setFileUuid(fileUuid)
                .setBatchNo(batchNo)
                .setSuperiorNo(superiorNo)
                .setFileTransfer(TradeBatchFileTransfer.O)
                .setProcessStatus(tradeBatchFileStatus)
                .setFileName(fileType.getFileName())
                .setAddress(address);
        tradeBatchFileRepository.save(tradeBatchFile);
        return tradeBatchFile;
    }

    /**
     * 初始化协议回传文件明细
     *
     * @param superiorNo     上级批次号：默认为批次号，如果多次人工补跑后，则为批次号依次递增1拼接得到的字符
     * @param reconFileBO    对账文件业务对象
     * @param tradeBatchFile 批次文件
     */
    public void initContractPostbackDetail(String superiorNo, ReconFileBO reconFileBO, TradeBatchFile tradeBatchFile) {
        try {
            final String channel = reconFileBO.getChannel();
            // 查询文件批处理明细
            final List<TradeBatchDetailFile> tradeBatchDetailFileList =
                    tradeBatchDetailFileRepository.findListByChannelAndUuid(channel, tradeBatchFile.getFileUuid());
            if (CollectionUtils.isEmpty(tradeBatchDetailFileList)) {
                log.info("initContractPostbackDetail tradeBatchDetailFileList is empty");
                return;
            }
            // 读取oss源文件,多个文件处理
            for (TradeBatchDetailFile tradeBatchDetailFile : tradeBatchDetailFileList) {
                this.readOssFileAndInitContractDetail(superiorNo, reconFileBO, tradeBatchDetailFile);
            }
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.P);
            tradeBatchFileRepository.update(tradeBatchFile);
        } catch (Exception e) {
            log.error("contract initContractPostbackDetail error", e);
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.F);
            tradeBatchFileRepository.update(tradeBatchFile);
        }
    }

    private void readOssFileAndInitContractDetail(String superiorNo,
                                                  ReconFileBO reconFileBO,
                                                  TradeBatchDetailFile tradeBatchDetailFile) {
        final String context = tradeBatchDetailFile.getContext();
        final String[] split = StringUtils.split(context, ":");
        if (split.length != 2) {
            throw new IllegalArgumentException("Invalid context format: " + context);
        }
        String bucketName = split[0];
        String address = split[1];
        AliyunVaultContext.setAccount(OSS_ACCOUNT);
        try (
                InputStream inputStream = ossDelegator.downloadFile(bucketName, address);
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
        ) {
            // 遍历csv文件，将文件中的每行数据，转换成Map
            for (CSVRecord csvRecord : csvParser) {
                Map<String, String> csvRecordFieldMap = this.csvRecordFieldToMap(csvRecord);
                // 提交任务，初始化ContractDetailFile，添加虚拟占位模版
                intiContractDetailFile(superiorNo, reconFileBO, csvRecordFieldMap);
            }
        } catch (Exception e) {
            throw new ServiceException("readOssFileAndInit read source csv file error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    private void intiContractDetailFile(String superiorNo,
                                        ReconFileBO reconFileBO,
                                        Map<String, String> csvRecordFieldMap) {
        TradeBatchFileType fileType = reconFileBO.getFileType();
        ContractScene sceneType = getContractScene(fileType);
        String bizSerial = getContractDetailFileBizSerial(fileType, csvRecordFieldMap);
        String applyDate = getApplyDate(fileType, csvRecordFieldMap);
        ContractDetailFileExtendInfo extendInfo = JSON.parseObject(JSON.toJSONString(csvRecordFieldMap), ContractDetailFileExtendInfo.class);
        if (extendInfo == null) {
            extendInfo = new ContractDetailFileExtendInfo();
        }
        extendInfo.setApplyDate(applyDate);

        ContractDetailFile contractDetailFile = new ContractDetailFile();
        contractDetailFile.setBatchNo(superiorNo);
        contractDetailFile.setSceneType(sceneType);
        contractDetailFile.setBizSerial(bizSerial);
        contractDetailFile.setTemplateCode(VIRTUAL_TEMPLATE);
        contractDetailFile.setContractPath(StringUtils.EMPTY);
        contractDetailFile.setBucketName(StringUtils.EMPTY);
        contractDetailFile.setUid(csvRecordFieldMap.get("uid"));
        contractDetailFile.setLineNo(0);
        contractDetailFile.setChannel(reconFileBO.getChannel());
        contractDetailFile.setCode(ContractDetailFileCode.INIT.name());
        contractDetailFile.setExtendInfo(JSON.toJSONString(extendInfo));
        LocalDateTime now = LocalDateTime.now();
        contractDetailFile.setCreatedAt(now);
        contractDetailFile.setUpdatedAt(now);
        contractDetailFileRepository.batchSaveOrUpdate(Collections.singletonList(contractDetailFile));
    }

    /**
     * 获取并传输协议（使用分片处理）
     *
     * @param batchNos        批次号
     * @param reconFileBO     对账文件业务对象
     * @param shardingContext 分片上下文
     */
    public void obtainAndTransferContract(List<String> batchNos, ReconFileBO reconFileBO, ShardingContext shardingContext) {
        String channel = reconFileBO.getChannel();
        int limit = reconFileBO.getLimit();
        TradeBatchFileType fileType = reconFileBO.getFileType();
        List<String> processCodes = ContractDetailFileCode.getProcessCodeNameList();
        Integer shardingTotal = shardingContext.getShardingTotal();
        Integer shardingItem = shardingContext.getShardingItem();
        ContractScene sceneType = getContractScene(fileType);

        // 查询待处理的虚拟占位协议文件
        List<ContractDetailFile> processVirtualContractList = contractDetailFileRepository.queryVirtualTemplateWithSharding(
                batchNos, channel, sceneType.name(), processCodes,
                shardingTotal, shardingItem, limit
        );
        if (CollectionUtils.isEmpty(processVirtualContractList)) {
            return;
        }
        for (ContractDetailFile processVirtualContract : processVirtualContractList) {
            ThreadUtil.execute(
                    reconFileSubmitExecutor,
                    () -> queryContractAndTransferByFileGw(processVirtualContract),
                    "obtainAndTransferContract"
            );
        }
    }

    private List<String> getPostbackTemplateCodes(String channel, ContractScene contractScene) {
        if (StringUtils.isBlank(channel) || contractScene == null) {
            return Collections.emptyList();
        }
        Map<String, Map<String, List<String>>> contractPostbackTemplateCodeMap = channelApiConfigs.getContractPostbackTemplateCodeMap();
        if (MapUtils.isEmpty(contractPostbackTemplateCodeMap) || !contractPostbackTemplateCodeMap.containsKey(channel)) {
            return Collections.emptyList();
        }
        Map<String, List<String>> templateCodeMap = contractPostbackTemplateCodeMap.get(channel);
        if (MapUtils.isEmpty(templateCodeMap)) {
            return Collections.emptyList();
        }
        switch (contractScene) {
            case APPLY_STEP:
                return templateCodeMap.getOrDefault(ContractPostbackScene.AFTER_CREDIT_SUCCESS.name(), Collections.emptyList());
            case LOAN_STEP:
                return templateCodeMap.getOrDefault(ContractPostbackScene.AFTER_LEND_SUCCESS.name(), Collections.emptyList());
            default:
                return Collections.emptyList();
        }
    }

    /**
     * 查询协议，并通过filegw转移协议文件
     *
     * @param processVirtualContract 待处理的虚拟占位协议
     */
    public void queryContractAndTransferByFileGw(ContractDetailFile processVirtualContract) {
        if (processVirtualContract == null) {
            return;
        }

        String channel = processVirtualContract.getChannel();
        String batchNo = processVirtualContract.getBatchNo();
        String bizSerial = processVirtualContract.getBizSerial();
        ContractScene contractScene = processVirtualContract.getSceneType();
        String sceneType = contractScene.name();
        Long processVirtualContractId = processVirtualContract.getId();

        // 查询指定流水对应的协议明细
        List<ContractDetailFile> contractDetailFiles = contractDetailFileRepository.findContractDetailFile(batchNo, channel, sceneType, bizSerial);
        // 获取实际协议明细（排除了占位的虚拟协议）
        List<ContractDetailFile> actualContractDetailFiles = contractDetailFiles.stream()
                .filter(it -> !VIRTUAL_TEMPLATE.equals(it.getTemplateCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(actualContractDetailFiles)) {
            // 协议存在，默认已经查询过协议系统，本次只做传输
            onlyTransferContract(processVirtualContractId, actualContractDetailFiles);
            return;
        }
        // 协议不存在，默认还未处理；开始查询协议并传输
        queryAndTransferByVirtualContract(processVirtualContract);
    }

    private void queryAndTransferByVirtualContract(ContractDetailFile processVirtualContract) {
        String channel = processVirtualContract.getChannel();
        ContractScene contractScene = processVirtualContract.getSceneType();
        String sceneType = contractScene.name();

        List<String> postbackTemplateCodes = getPostbackTemplateCodes(channel, contractScene);
        if (CollectionUtils.isEmpty(postbackTemplateCodes)) {
            log.warn("未获取到需要处理的协议模版配置，channel:{}, sceneType:{}", channel, sceneType);
            return;
        }

        List<ContractDetailFile> newContractDetailFiles = new ArrayList<>();
        AtomicInteger lineCounter = new AtomicInteger(0);

        List<SnapshotResponse> contractList = new ArrayList<>();
        contractList.addAll(obtainContractInfo(APPLY_STEP, processVirtualContract));
        contractList.addAll(obtainContractInfo(BIND_CARD, processVirtualContract));
        contractList.addAll(obtainContractInfo(LOAN_STEP, processVirtualContract));
        contractList = contractList.stream()
                .filter(contract -> contract != null && postbackTemplateCodes.contains(contract.getTemplateCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(contractList)) {
            log.warn("根据需要处理的协议模版配置过滤后，协议列表为空，无法处理，channel:{}, sceneType:{}", channel, sceneType);
            return;
        }
        // 操作失败的
        AtomicInteger failCount = new AtomicInteger(0);
        for (SnapshotResponse contract : contractList) {
            if (contract == null) {
                continue;
            }
            // 构建协议明细
            ContractDetailFile newContractDetailFile = createContractDetailFileFromVirtual(lineCounter.incrementAndGet(), processVirtualContract);
            updateContractDetailFile(newContractDetailFile, contract);
            // 传输协议
            boolean transferSuccess = transferContractFile(newContractDetailFile);
            if (!transferSuccess) {
                // 失败的，计数+1
                failCount.incrementAndGet();
            }
            // 设置处理结果
            newContractDetailFile.setCode(transferSuccess ? ContractDetailFileCode.SUCCESS.name() : ContractDetailFileCode.TARGET_PROCESS.name());
            newContractDetailFiles.add(newContractDetailFile);
        }
        if (CollectionUtils.isNotEmpty(newContractDetailFiles)) {
            contractDetailFileRepository.batchSaveOrUpdate(newContractDetailFiles);
            // 无失败的，将虚拟协议置为成功
            if (failCount.get() == 0) {
                updateContractDetailFileToSuccess(processVirtualContract.getId());
            }
        }
    }

    private void onlyTransferContract(Long processVirtualContractId, List<ContractDetailFile> existContractDetailFileList) {
        if (processVirtualContractId == null || CollectionUtils.isEmpty(existContractDetailFileList)) {
            return;
        }

        // 操作失败的
        AtomicInteger failCount = new AtomicInteger(0);
        for (ContractDetailFile existContractDetailFile : existContractDetailFileList) {
            if (existContractDetailFile == null || !ContractDetailFileCode.TARGET_PROCESS.name().equals(existContractDetailFile.getCode())) {
                log.warn("contractDetailFile is null or code is not TARGET_PROCESS");
                continue;
            }
            // 传输协议
            boolean transferSuccess = transferContractFile(existContractDetailFile);
            // 传输成功
            if (transferSuccess) {
                existContractDetailFile.setCode(ContractDetailFileCode.SUCCESS.name());
            } else {
                // 失败，计数+1
                failCount.incrementAndGet();
            }
            contractDetailFileRepository.updateById(existContractDetailFile);
        }
        // 无失败的，将虚拟协议置为成功
        if (failCount.get() == 0) {
            updateContractDetailFileToSuccess(processVirtualContractId);
        }
    }

    private void updateContractDetailFileToSuccess(Long id) {
        if (id == null) {
            return;
        }
        ContractDetailFile updateContractDetailFile = new ContractDetailFile();
        updateContractDetailFile.setId(id);
        updateContractDetailFile.setCode(ContractDetailFileCode.SUCCESS.name());
        updateContractDetailFile.setUpdatedAt(LocalDateTime.now());
        contractDetailFileRepository.updateById(updateContractDetailFile);
    }

    private ContractDetailFile createContractDetailFileFromVirtual(Integer lineNo, ContractDetailFile virtualContractDetailFile) {
        ContractDetailFile contractDetailFile = new ContractDetailFile();
        contractDetailFile.setBatchNo(virtualContractDetailFile.getBatchNo());
        contractDetailFile.setSceneType(virtualContractDetailFile.getSceneType());
        contractDetailFile.setBizSerial(virtualContractDetailFile.getBizSerial());
        contractDetailFile.setUid(virtualContractDetailFile.getUid());
        contractDetailFile.setLineNo(lineNo);
        contractDetailFile.setChannel(virtualContractDetailFile.getChannel());
        contractDetailFile.setCode(virtualContractDetailFile.getCode());
        contractDetailFile.setMessage(virtualContractDetailFile.getMessage());
        contractDetailFile.setExtendInfo(virtualContractDetailFile.getExtendInfo());
        LocalDateTime now = LocalDateTime.now();
        contractDetailFile.setCreatedAt(now);
        contractDetailFile.setUpdatedAt(now);
        return contractDetailFile;
    }


    /**
     * 获取协议场景
     * 默认：LOAN_STEP
     *
     * @param fileType 文件类型
     * @return 协议场景
     */
    private ContractScene getContractScene(TradeBatchFileType fileType) {
        if (fileType == null) {
            return LOAN_STEP;
        }
        if (TradeBatchFileType.CREDIT_CONTRACT_FILE.equals(fileType)) {
            return APPLY_STEP;
        }
        return LOAN_STEP;
    }

    /**
     * 获取协议明细所需要的流水号
     * 默认：渠道订单号
     *
     * @param fileType          文件类型
     * @param csvRecordFieldMap oss文件字段映射
     * @return 协议明细所需要的流水号
     */
    private String getContractDetailFileBizSerial(TradeBatchFileType fileType, Map<String, String> csvRecordFieldMap) {
        String channelLoanId = csvRecordFieldMap.get("channelLoanId");
        String channelCreditApplySerial = csvRecordFieldMap.get("channelCreditApplySerial");
        if (fileType == null) {
            return channelLoanId;
        }
        if (TradeBatchFileType.CREDIT_CONTRACT_FILE.equals(fileType)) {
            return channelCreditApplySerial;
        }
        return channelLoanId;
    }

    /**
     * 获取协议明细对应授信或借款的申请日期
     * 默认：借款对应日期
     *
     * @param fileType          文件类型
     * @param csvRecordFieldMap oss文件字段映射
     * @return 协议明细对应授信或借款的申请日期
     */
    private String getApplyDate(TradeBatchFileType fileType, Map<String, String> csvRecordFieldMap) {
        String lentDate = csvRecordFieldMap.get("lentDate");
        String creditApplyDate = csvRecordFieldMap.get("creditApplyDate");
        if (fileType == null) {
            return lentDate;
        }
        if (TradeBatchFileType.CREDIT_CONTRACT_FILE.equals(fileType)) {
            return creditApplyDate;
        }
        return lentDate;
    }


    /**
     * 判断是否有处理中的协议文件
     * 查询的是虚拟占位的协议
     *
     * @param channel 渠道
     * @param batchNo 批次号
     * @return true:有处理中的协议文件
     */
    public boolean hasProcessContractDetailFile(String channel, String batchNo) {
        Condition<ContractDetailFile> queryCondition = new Condition<>(ContractDetailFile.class);
        queryCondition.and()
                .andEqual(ContractDetailFile::getChannel, channel)
                .andEqual(ContractDetailFile::getBatchNo, batchNo)
                .andEqual(ContractDetailFile::getTemplateCode, VIRTUAL_TEMPLATE)
                .andEqual(ContractDetailFile::getCode, TradeBatchFileStatus.INIT.name());
        List<String> templateCodeList = Collections.singletonList(VIRTUAL_TEMPLATE);
        List<String> processCodeList = ContractDetailFileCode.getProcessCodeNameList();
        long processingCount = contractDetailFileRepository.countContractDetailFile(channel, batchNo, templateCodeList, processCodeList);
        return processingCount > 0;
    }

    /**
     * 获取协议信息
     *
     * @param contractScene      协议场景
     * @param contractDetailFile 协议明细
     * @return 协议信息
     */
    public List<SnapshotResponse> obtainContractInfo(ContractScene contractScene, ContractDetailFile contractDetailFile) {
        if (contractScene == null) {
            log.warn("obtainContractInfo 协议场景为空 batchNo:{}, channel:{}, bizSerial:{}",
                    contractDetailFile.getBatchNo(), contractDetailFile.getChannel(), contractDetailFile.getBizSerial());
            return Collections.emptyList();
        }
        ContractDetailFileExtendInfo extendInfo = ContractDetailFileExtendInfo.getContractDetailFileExtendInfo(contractDetailFile);
        if (extendInfo == null) {
            log.warn("obtainContractInfo is null, batchNo:{}, channel:{}, bizSerial:{}",
                    contractDetailFile.getBatchNo(), contractDetailFile.getChannel(), contractDetailFile.getBizSerial());
            return Collections.emptyList();
        }
        String batchNo = contractDetailFile.getBatchNo();
        String channel = extendInfo.getChannel();
        String uid = extendInfo.getUid();
        String orderNo = extendInfo.getOrderNo();
        String lawId = extendInfo.getLawId();
        switch (contractScene) {
            case APPLY_STEP:
                return obtainCreditContract(channel, uid, lawId, batchNo);
            case BINDCARD_STEP:
                return obtainBindCardContract(channel, uid, batchNo);
            case LOAN_STEP:
                return obtainLendContract(channel, uid, orderNo, batchNo);
            default:
                return Collections.emptyList();
        }
    }


    private void updateContractDetailFile(ContractDetailFile contractDetailFile, SnapshotResponse snapshotResponse) {
        if (contractDetailFile == null || snapshotResponse == null) {
            return;
        }
        ContractDetailFileExtendInfo extendInfo = ContractDetailFileExtendInfo.getContractDetailFileExtendInfo(contractDetailFile);
        if (extendInfo == null) {
            extendInfo = new ContractDetailFileExtendInfo();
        }
        extendInfo.setContractName(snapshotResponse.getName());
        contractDetailFile.setExtendInfo(JSON.toJSONString(extendInfo));
        contractDetailFile.setContractPath(snapshotResponse.getFilePath());
        contractDetailFile.setTemplateCode(snapshotResponse.getTemplateCode());
        contractDetailFile.setBucketName(snapshotResponse.getBucketName());
    }


    /**
     * 传输协议文件
     *
     * @param contractDetailFile 协议明细
     */
    public boolean transferContractFile(ContractDetailFile contractDetailFile) {
        String channel = contractDetailFile.getChannel();
        String uid = contractDetailFile.getUid();
        String bizSerial = contractDetailFile.getBizSerial();
        String batchNo = contractDetailFile.getBatchNo();
        String templateCode = contractDetailFile.getTemplateCode();
        String sceneType = contractDetailFile.getSceneType().name();

        ContractDetailFileExtendInfo extendInfo = ContractDetailFileExtendInfo.getContractDetailFileExtendInfo(contractDetailFile);
        if (extendInfo == null) {
            log.warn("transferContractFile contractDetailFileExtendInfo is null, batchNo:{}, channel:{}, bizSerial:{}",
                    batchNo, channel, bizSerial);
            return false;
        }

        String contractName = extendInfo.getContractName();
        Map<String, String> extendInfoMap = convertExtendInfoToMap(extendInfo);

        try {
            String interfaceId = String.format(UPLOAD_CONTRACT_INTERFACE_FORMAT, channel.toLowerCase());
            String filePath = contractDetailFile.getContractPath();
            Map<String, Object> extField = new HashMap<>(32);
            extField.put("templateCode", templateCode);
            extField.put("contractName", contractName);
            extField.put("uuid", UUID.randomUUID().toString());
            extField.put("bizSerial", bizSerial);
            extField.put("sceneType", sceneType);
            extField.putAll(extendInfoMap);

            FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
            fileGwTransferBO.setBizSerial(bizSerial);
            fileGwTransferBO.setInterfaceId(interfaceId);
            fileGwTransferBO.setSrcPath(filePath);
            fileGwTransferBO.setExtField(extField);
            fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());
            FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);
            if (fileGwTransferResponseBO == null || !Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE)) {
                log.warn("协议文件传输失败，channel:{},uid:{},templateCode:{},contractName:{}",
                        channel, uid, templateCode, contractName);
                return false;
            }
            return true;
        } catch (Exception e) {
            log.error("协议文件传输异常，channel:{},uid:{},templateCode:{}", channel, uid, templateCode, e);
            return false;
        }
    }

    /**
     * 将ContractDetailFileExtendInfo对象转换为Map<String, String>
     *
     * @param extendInfo ContractDetailFileExtendInfo对象
     * @return Map<String, String>
     */
    private Map<String, String> convertExtendInfoToMap(ContractDetailFileExtendInfo extendInfo) {
        if (extendInfo == null) {
            return new HashMap<>();
        }

        String json = JSON.toJSONString(extendInfo);
        return JSON.parseObject(json, new TypeReference<Map<String, String>>() {
        });
    }

    /**
     * 执行对账文件批处理任务
     * 1. 下载OSS文件，读取文件内容
     * 2. 根据文件内容，捞取协议文件oss信息
     * 3. 调用文件网关，上传协议文件到指定目标地址
     *
     * @param reconFileBO    对账文件业务对象
     * @param tradeBatchFile 批处理文件
     */
    public void executeTradeBatchFileTask(ReconFileBO reconFileBO, TradeBatchFile tradeBatchFile) {
        try {
            final String channel = reconFileBO.getChannel();
            // 查询文件批处理明细
            final List<TradeBatchDetailFile> tradeBatchDetailFileList =
                    tradeBatchDetailFileRepository.findListByChannelAndUuid(channel, tradeBatchFile.getFileUuid());
            // 传输转移协议对账文件
            this.transferContractReconFile(reconFileBO, tradeBatchDetailFileList);
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.S);
            tradeBatchFileRepository.update(tradeBatchFile);
        } catch (Exception e) {
            log.error("contract executeTradeBatchFileTask error", e);
            // 更新TradeBatchFile
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.F);
            tradeBatchFileRepository.update(tradeBatchFile);
        }
    }

    /**
     * 传输转移协议对账文件
     * 通过filegw，将协议文件上传到目标地址
     *
     * @param reconFileBO              对账文件业务对象
     * @param tradeBatchDetailFileList 文件批处理明细
     */
    public void transferContractReconFile(ReconFileBO reconFileBO, List<TradeBatchDetailFile> tradeBatchDetailFileList) {
        if (CollectionUtils.isEmpty(tradeBatchDetailFileList)) {
            log.info("协议对账文件传输暂无数据：{}-{}", reconFileBO.getChannel(), reconFileBO.getBatchNo());
            return;
        }
        // 读取oss源文件,多个文件依次传输
        for (TradeBatchDetailFile tradeBatchDetailFile : tradeBatchDetailFileList) {
            this.transferTradeBatchDetailFile(tradeBatchDetailFile);
        }
    }

    /**
     * 根据文件批处理详情，传输协议文件
     *
     * @param tradeBatchDetailFile 文件批处理详情
     */
    public void transferTradeBatchDetailFile(TradeBatchDetailFile tradeBatchDetailFile) {
        if (tradeBatchDetailFile == null) {
            throw new IllegalArgumentException("contract tradeBatchDetailFile cannot be null");
        }
        final String context = tradeBatchDetailFile.getContext();
        final String[] split = StringUtils.split(context, ":");
        if (split.length != 2) {
            throw new IllegalArgumentException("Invalid context format: " + context);
        }
        String bucketName = split[0];
        String address = split[1];
        AliyunVaultContext.setAccount(OSS_ACCOUNT);
        List<Map<String, String>> csvRecordFieldList = new ArrayList<>();
        try (
                InputStream inputStream = ossDelegator.downloadFile(bucketName, address);
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
        ) {
            // 遍历csv文件，将文件中的每行数据，转换成Map
            for (CSVRecord csvRecord : csvParser) {
                csvRecordFieldList.add(this.csvRecordFieldToMap(csvRecord));
            }
        } catch (Exception e) {
            throw new ServiceException("read source csv file error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        // 遍历文件中的数据，获取协议信息，并传输
        for (Map<String, String> csvRecordFieldMap : csvRecordFieldList) {
            this.obtainContractInfoAndTransfer(tradeBatchDetailFile.getBatchNo(), csvRecordFieldMap);
        }
    }

    /**
     * 获取协议信息，并传输
     *
     * @param batchNo           批次号，yyyyMMdd
     * @param csvRecordFieldMap csv 每行数据 Map
     */
    public void obtainContractInfoAndTransfer(String batchNo, Map<String, String> csvRecordFieldMap) {
        String channel = csvRecordFieldMap.get("channel");
        String uid = csvRecordFieldMap.get("uid");
        String orderNo = csvRecordFieldMap.get("orderNo");
        String lawId = csvRecordFieldMap.get("lawId");
        List<SnapshotResponse> creditContractList = obtainCreditContract(channel, uid, lawId, batchNo);
        if (CollectionUtils.isNotEmpty(creditContractList)) {
            transferContractFile(APPLY_STEP.name(), csvRecordFieldMap, creditContractList);
        }
        List<SnapshotResponse> bindCardContractList = obtainBindCardContract(channel, uid, batchNo);
        if (CollectionUtils.isNotEmpty(bindCardContractList)) {
            transferContractFile(BINDCARD_STEP.name(), csvRecordFieldMap, bindCardContractList);
        }
        List<SnapshotResponse> lendContractList = obtainLendContract(channel, uid, orderNo, batchNo);
        if (CollectionUtils.isNotEmpty(lendContractList)) {
            transferContractFile(LOAN_STEP.name(), csvRecordFieldMap, lendContractList);
        }
    }

    /**
     * 传输协议文件
     *
     * @param sceneCode            协议场景
     * @param csvRecordFieldMap    csv 每行数据 Map
     * @param snapshotResponseList 协议列表
     */
    public void transferContractFile(String sceneCode,
                                     Map<String, String> csvRecordFieldMap,
                                     List<SnapshotResponse> snapshotResponseList) {
        String channel = csvRecordFieldMap.get("channel");
        String uid = csvRecordFieldMap.get("uid");
        String interfaceId = String.format(UPLOAD_CONTRACT_INTERFACE_FORMAT, channel.toLowerCase());
        for (SnapshotResponse snapshotResponse : snapshotResponseList) {
            String filePath = snapshotResponse.getFilePath();
            Map<String, Object> extField = new HashMap<>(32);
            extField.put("templateCode", snapshotResponse.getTemplateCode());
            extField.put("contractName", snapshotResponse.getName());
            extField.put("uuid", UUID.randomUUID().toString());
            extField.put("sceneCode", sceneCode);
            extField.putAll(csvRecordFieldMap);

            FileGwTransferBO fileGwTransferBO = new FileGwTransferBO();
            fileGwTransferBO.setBizSerial(uid);
            fileGwTransferBO.setInterfaceId(interfaceId);
            fileGwTransferBO.setSrcPath(filePath);
            fileGwTransferBO.setExtField(extField);
            fileGwTransferBO.setSubFileTransferReqs(new ArrayList<>());
            FileGwTransferResponseBO fileGwTransferResponseBO = fileGwService.transfer(fileGwTransferBO);
            if (fileGwTransferResponseBO == null || !Objects.equals(fileGwTransferResponseBO.getTransferSuccess(), Boolean.TRUE)) {
                log.warn("协议文件传输失败，channel:{}, uid:{}, sceneCode:{}, templateCode:{}, contractName:{}",
                        channel, uid, sceneCode, snapshotResponse.getTemplateCode(), snapshotResponse.getName());
            }
        }
    }


    /**
     * 获取协议文件 oss 信息
     *
     * @param source       业务来源
     * @param serial       业务流水
     * @param templateCode 模板编号
     * @param uid          用户ID
     * @param sceneCode    场景编号
     * @param fromApp      来源应用
     * @param channel      渠道
     * @return 文件信息
     */
    public List<SnapshotResponse> getSnapshotsByScene(String source, String serial, String templateCode,
                                                      String uid, String sceneCode, String fromApp, String channel) {
        return esignFeignDelegator.querySnapShotsByScene(source, serial,
                templateCode, uid, sceneCode, fromApp, channel);
    }


    /**
     * csvRecord 转 map
     *
     * @param csvRecord csv 每行数据
     * @return csv 每行数据，按csv每行字段格式样例设置Key，Value
     */
    private Map<String, String> csvRecordFieldToMap(CSVRecord csvRecord) {
        Map<String, String> fieldMap = new HashMap<>(32);
        int csvRecordSize = csvRecord.size();
        // 如需扩展，请添加字段，修改FIELD_FORMAT_SAMPLE_LIST
        for (int i = 0; i < FIELD_FORMAT_SAMPLE_LIST.size(); i++) {
            String key = FIELD_FORMAT_SAMPLE_LIST.get(i);
            if (csvRecordSize > i) {
                fieldMap.put(key, csvRecord.get(i));
                continue;
            }
            long recordNumber = csvRecord.getRecordNumber();
            log.warn("csvRecord 参数缺失，请确认第{}行第{}列参数完整，预期的字段为：{}", recordNumber, i + 1, key);
        }
        return fieldMap;
    }

    /**
     * 获取授信协议
     *
     * @param channel 渠道
     * @param uid     用户 uid
     * @param lawId   授信纪录 lawId
     * @param batchNo 批次号，yyyyMMdd
     * @return 授信协议列表
     */
    private List<SnapshotResponse> obtainCreditContract(String channel, String uid, String lawId, String batchNo) {
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, uid, APPLY_STEP.name(), "api", channel);
        if (CollectionUtils.isEmpty(snapshotResponseList)) {
            log.warn("未查询到用户授信协议！channel:{}, uid:{}, lawId:{}, batchNo:{}", channel, uid, lawId, batchNo);
            return new ArrayList<>();
        }
        // 匹配对应lawId，且协议创建时间为对应批次号时间
        return snapshotResponseList.stream()
                .filter(snapshotResponse -> APPLY_STEP.name().equals(snapshotResponse.getUseStep()))
                .filter(snapshotResponse -> lawId.equals(snapshotResponse.getBizSerial()))
                .collect(Collectors.toList());
    }

    /**
     * 获取绑卡协议
     *
     * @param channel 渠道
     * @param uid     用户 uid
     * @param batchNo 批次号，yyyyMMdd
     * @return 绑卡协议列表
     */
    private List<SnapshotResponse> obtainBindCardContract(String channel, String uid, String batchNo) {
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, uid, BINDCARD_STEP.name(), "api", channel);
        if (CollectionUtils.isEmpty(snapshotResponseList)) {
            log.warn("未查询到用户绑卡协议！channel:{}, uid:{}, batchNo:{}", channel, uid, batchNo);
            return new ArrayList<>();
        }
        return snapshotResponseList.stream()
                .filter(snapshotResponse -> BINDCARD_STEP.name().equals(snapshotResponse.getUseStep()))
                .collect(Collectors.toList());
    }

    /**
     * 获取放款协议
     *
     * @param channel 渠道
     * @param uid     用户 uid
     * @param orderNo 订单号
     * @param batchNo 批次号，yyyyMMdd
     * @return 放款协议列表
     */
    private List<SnapshotResponse> obtainLendContract(String channel, String uid, String orderNo, String batchNo) {
        List<SnapshotResponse> snapshotResponseList = this.getSnapshotsByScene("hb", null, null, uid, LOAN_STEP.name(), "api", channel);
        if (CollectionUtils.isEmpty(snapshotResponseList)) {
            log.warn("未查询到用户放款协议！channel:{}, uid:{}, orderNo:{}, batchNo:{}", channel, uid, orderNo, batchNo);
            return new ArrayList<>();
        }
        List<SnapshotResponse> lendSnapshotResponseList = new ArrayList<>();
        for (SnapshotResponse snapshotResponse : snapshotResponseList) {
            Map<String, Object> paramsMap = StringUtils.isBlank(snapshotResponse.getParams())
                    ? Maps.newHashMap() : JSON.parseObject(snapshotResponse.getParams(), new TypeReference<Map<String, Object>>() {
            });
            boolean notMatch = !Objects.equals(snapshotResponse.getUseStep(), LOAN_STEP.name()) ||
                    (!Objects.equals(orderNo, snapshotResponse.getBizSerial())
                            && (MapUtils.isEmpty(paramsMap) || !orderNo.equals(paramsMap.get("contractNoNew"))));
            if (notMatch) {
                continue;
            }
            lendSnapshotResponseList.add(snapshotResponse);
        }
        return lendSnapshotResponseList;
    }
}
