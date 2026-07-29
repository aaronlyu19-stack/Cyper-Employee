package cn.caijiajia.channelcoreapi.service.file.impl;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileStatus;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.convertor.ReconFileMapping;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO.FileGwTransConfigur;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.TradeBatchDetailFileRepository;
import cn.caijiajia.channelcoreapi.repository.TradeBatchFileRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LoanTermFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchDetailFile;
import cn.caijiajia.channelcoreapi.repository.po.TradeBatchFile;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.service.file.ReconTradeFileActuator;
import cn.caijiajia.channelcoreapi.util.ShardingUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.map.MapBuilder;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author shaowei.duan
 * @date 2025-06-22
 */
public abstract class AbstractReconTradeFileProceActuator implements ReconTradeFileActuator {
    protected final Logger log = LoggerFactory.getLogger(this.getClass());

    /** BigDecimal 常量：100，用于百分比转换 */
    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    /** 利率计算精度：6位小数 */
    private static final int FEE_RATE_SCALE = 6;

    @Autowired
    private TradeBatchDetailFileRepository tradeBatchDetailFileRepository;
    @Autowired
    private TradeBatchFileRepository tradeBatchFileRepository;
    @Autowired
    private ReconFileService reconFileService;
    @Autowired
    private OssDelegator ossDelegator;
    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;

    @Override
    public void reconTradeBatchExecPreNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        if (rechargeRecordFileBO.getFileTransfer() != TradeBatchFileTransfer.I) {
            return;
        }
        // 预标准文件状态等于INIT才执行
        if (TradeBatchFileStatus.INIT != tradeBatchFile.getProcessStatus()) {
            return;
        }

        final FileGwTransConfigur fileGwTrans = Optional.ofNullable(rechargeRecordFileBO.getFileGwTransConfigur()).map(conf -> {
            return conf.get(tradeBatchFile.getFileType());
        }).orElse(new FileGwTransConfigur());
        Map<String, Object> transferExtField = null;
        if ("RD_BXYH".equals(rechargeRecordFileBO.getChannel())) {
            LocalDateTime StartDate = rechargeRecordFileBO.getStartDate();
            StartDate = StartDate.plusDays(1);
            String startDateYYYYMMDD = DateUtil.format(StartDate, "yyyyMMdd");
            transferExtField = MapBuilder.<String, Object>create()
                    .put("srcPathDate", startDateYYYYMMDD)
                    .build();
        }
        FileGwTransferResponseBO fileGwTransResp = reconFileService.transfer(rechargeRecordFileBO, tradeBatchFile, fileGwTrans, transferExtField);
        if (fileGwTransResp != null
                && Objects.equals(fileGwTransResp.getTransferSuccess(), Boolean.FALSE)) {
            log.info("文件网关加工预标准文件异常等待下次执行 channel={},batchNo={},interfaceId={},code={},desc={},fileType={} "
                    , rechargeRecordFileBO.getChannel(), rechargeRecordFileBO.getBatchNo(),
                    fileGwTrans.getInterfaceId(), fileGwTransResp.getCode(), fileGwTransResp.getDesc(), tradeBatchFile.getFileName());
            return;

        }
        tradeBatchFile.setMessage(TradeBatchFileStatus.ORIGIN_PROCESSING.getMessage())
                .setProcessStatus(TradeBatchFileStatus.ORIGIN_PROCESSING)
                .setAddress(fileGwTransResp.getDstPath())
        ;
        tradeBatchFileRepository.update(tradeBatchFile);
    }

    @Override
    public void reconTradeBatchExecPreNormalPersis(RechargeReconFileBO rechargeRecordFileBO,
                                                   TradeBatchFile tradeBatchFile) {
        // 预标准文件落表状态等于ORIGIN_PROCESSING才执行
        if (TradeBatchFileStatus.ORIGIN_PROCESSING != tradeBatchFile.getProcessStatus()) {
            return;
        }
        if (!(tradeBatchFile.getFileTransfer() == TradeBatchFileTransfer.I)) {
            return;
        }
        if (StrUtil.isBlankIfStr(tradeBatchFile.getAddress())) {
            tradeBatchFile.setCode(ResponseEnum.FILE_PARAM_ERROR)
                    .setMessage(ResponseEnum.FILE_PARAM_ERROR.getMsg())
                    .setProcessStatus(TradeBatchFileStatus.F);
            tradeBatchFileRepository.update(tradeBatchFile);
        } else {
            // 防止重跑 , address:{行数}
            tradeBatchFile.setAddress(StrUtil.split(tradeBatchFile.getAddress(), ":").get(0));
        }
        int totalSize = TradeBatchFileType.isReconLoanFile(tradeBatchFile.getFileType()) ?
                reconTradeFileReadOssPersis(rechargeRecordFileBO, tradeBatchFile)
                :
                contractTradeFileReadOssPersis(rechargeRecordFileBO, tradeBatchFile);
        // 授信文件只落表
        if (tradeBatchFile.getFileType() == TradeBatchFileType.CREDIT_FILE) {
            tradeBatchFile.setMessage(TradeBatchFileStatus.S.getMessage())
                    .setProcessStatus(TradeBatchFileStatus.S)
                    .setAddress(StrUtil.format("{}:{}", tradeBatchFile.getAddress(), totalSize));
        } else {
            tradeBatchFile.setMessage(TradeBatchFileStatus.GOAL_PROCESSING.getMessage())
                    .setProcessStatus(TradeBatchFileStatus.GOAL_PROCESSING)
                    .setAddress(StrUtil.format("{}:{}", tradeBatchFile.getAddress(), totalSize));
        }
        tradeBatchFileRepository.update(tradeBatchFile);
    }

    @Override
    public void reconTradeBatchSharding(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        String totalSize = CollUtil.getLast(StrUtil.split(tradeBatchFile.getAddress(), ":"));
        if (!NumberUtil.isInteger(totalSize)) {
            log.info("分片任务检查到参数不合法 address={}", tradeBatchFile.getAddress());
            return;
        }
        // 更新总分片数
        tradeBatchFile.setShardingTotal(rechargeRecordFileBO.getShardingTotal());
        tradeBatchFileRepository.update(tradeBatchFile);
        List<TradeBatchDetailFile> detail = tradeBatchDetailFileRepository.findListByChannelAndUuidAndBatchNo(tradeBatchFile.getChannel(), tradeBatchFile.getFileUuid()
                , String.valueOf(rechargeRecordFileBO.getShardingIndex()));
        TradeBatchDetailFile sharding = null;
        if (CollectionUtils.isEmpty(detail)) {
            sharding = tradeBatchDetailFileRepository.save(new TradeBatchDetailFile()
                    .setBatchNo(String.valueOf(rechargeRecordFileBO.getShardingIndex()))
                    .setBatchUuid(tradeBatchFile.getFileUuid())
                    .setChannel(tradeBatchFile.getChannel())
                    .setContext(TradeBatchFileStatus.INIT.name()));
        } else {
            sharding = detail.get(0);
        }
        // 分片当前状态等于INIT才执行 
        if (!TradeBatchFileStatus.INIT.name().equals(sharding.getContext())) {
            return;
        }
        int shardingRange[] = ShardingUtil.getChunkRange(Integer.valueOf(totalSize), rechargeRecordFileBO.getShardingTotal(),
                rechargeRecordFileBO.getShardingIndex() + 1);
        if (shardingRange == null) {
            log.info("当前需要执行的数小于1不执行 分片号={} 总分片数={}", rechargeRecordFileBO.getShardingIndex()
                    , rechargeRecordFileBO.getShardingTotal());
            sharding.setContext(ResponseEnum.SUCCESS.name());
            tradeBatchDetailFileRepository.update(sharding);
            return;
        }
        int startLine = shardingRange[0];
        int endLine = shardingRange[1];
        this.converPreNormalDataToNormal(rechargeRecordFileBO, sharding, tradeBatchFile, startLine, endLine);
    }

    @Override
    public void reconTradeBatchShardingMerge(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile, List<TradeBatchDetailFile> detail) {
        final Integer shardingTotal = tradeBatchFile.getShardingTotal();
        final long successSharding = detail.stream()
                .filter(batchDetailFile -> ResponseEnum.SUCCESS.name().equals(batchDetailFile.getContext()))
                .count();
        boolean isShardingReady = successSharding == shardingTotal;
        log.info("分片合并检查分片是否就绪={} fileName={}, 总分片数={}, 执行成功分片数={}", isShardingReady, tradeBatchFile.getFileName(), shardingTotal, successSharding);
        if (TradeBatchFileType.isReconLoanFile(tradeBatchFile.getFileType())
                && tradeBatchFile.getFileTransfer() == TradeBatchFileTransfer.I
                && isShardingReady) {
            String fileAddress = StrUtil.format("zhxchannelcore/loan/{}/{}",
                    DateUtil.format(DateUtil.yesterday(), "yyyyMMdd"),
                    tradeBatchFile.getBatchNo()
            );
            List<String> fileAddreeObj = StrUtil.split(tradeBatchFile.getAddress(), ":");
            tradeBatchFile.setAddress(fileAddreeObj.get(0));
            String fileName = FileUtil.getName(tradeBatchFile.getAddress());
            //先删除OSS文件
            ossDelegator.deleteObjects(bucketName, StrUtil.format("{}/{}", fileAddress, fileName));
            // 账务文件上传到OSS
            uploadReconLoanFileNormalToOss(tradeBatchFile, fileAddress, fileName);
        }
        log.info("文件上传OSS成功 fileName={}", tradeBatchFile.getFileName());
        if (isShardingReady) {
            tradeBatchFile.setProcessStatus(TradeBatchFileStatus.S)
                    .setMessage(TradeBatchFileStatus.S.getMessage());
            tradeBatchFileRepository.update(tradeBatchFile);
        }
    }


    /**
     * 账务文件读取OSS持久化
     *
     * @param rechargeRecordFileBO rechargeRecordFileBO
     * @param tradeBatchFile       tradeBatchFile
     * @return 数量
     */
    protected int reconTradeFileReadOssPersis(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        final List<String> fileHeader = rechargeRecordFileBO.getFileHeader().get(tradeBatchFile.getFileType());
        int totalSize = 0;
        try (
                InputStream inputStream = ossDelegator.downloadFile(bucketName, tradeBatchFile.getAddress());
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);//默认8kb缓存区
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
        ) {
            List<Object> buffList = new ArrayList<Object>(1001);
            // 流式处理，不落磁盘提高效率
            for (CSVRecord csvRecord : csvParser) {
                Map<String, String> fieldMap = new HashMap<>(32);
                int csvRecordSize = csvRecord.size();
                for (int i = 0; i < fileHeader.size(); i++) {
                    String key = fileHeader.get(i);
                    if (csvRecordSize > i) {
                        fieldMap.put(key, csvRecord.get(i));
                        continue;
                    }
                }
                totalSize++;
                buffList.add(ReconFileMapping.INSTANCE.convertReconFileMapToPo(fieldMap, tradeBatchFile.getFileType()
                        , tradeBatchFile.getBatchNo(), tradeBatchFile.getChannel(), totalSize));
                if (buffList.size() >= 1000) {
                    insertOrUpd(buffList);
                    buffList.clear();
                }
            }
            if (!buffList.isEmpty()) {
                insertOrUpd(buffList);
                buffList.clear();
            }
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "读取oss文件写入表异常", e);
        }
        return totalSize;
    }

    /**
     * 协议文件读取OSS持久化
     *
     * @param rechargeRecordFileBO
     * @param tradeBatchFile
     * @return
     */
    protected int contractTradeFileReadOssPersis(RechargeReconFileBO rechargeRecordFileBO, TradeBatchFile tradeBatchFile) {
        List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
        ObjectListing listing = ossDelegator.listObjects(bucketName, tradeBatchFile.getAddress(), null, null, 1000);
        if (listing == null || listing.getObjectSummaries().isEmpty()) {
            return 0;
        }
        for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
            if (!FileNameUtil.isType(FileUtil.getName(ossObjectSummary.getKey()), "pdf")) {
                log.warn("非pdf文件路径舍弃,path={}", ossObjectSummary.getKey());
                continue;
            }
            ossObjectSummaries.add(ossObjectSummary);
        }
        // OSS读取目录最大 1000 * 30条，需要判断 isTruncated=false
        int maxListNum = rechargeRecordFileBO.getOssMaxPageKeys();
        while (listing.isTruncated() && maxListNum > 0 && StrUtil.isNotBlank(listing.getNextMarker())) {
            listing = ossDelegator.listObjects(bucketName, tradeBatchFile.getAddress()
                    , listing.getNextMarker(), null, 1000);
            if (listing == null || listing.getObjectSummaries().isEmpty()) {
                break;
            }
            listing.getObjectSummaries().forEach(ossObjectSummar -> {
                if (!FileNameUtil.isType(FileUtil.getName(ossObjectSummar.getKey()), "pdf")) {
                    log.warn("非pdf文件路径舍弃,path={}", ossObjectSummar.getKey());
                } else {
                    ossObjectSummaries.add(ossObjectSummar);
                }
            });
            maxListNum--;
        }

        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(ossObjectSummaries)
                , StrUtil.format("OSS文件为空,address={}", tradeBatchFile.getAddress()));
        List<Object> buffList = new ArrayList<Object>(1001);
        int totalSize = ossObjectSummaries.size();
        int lineNo = 0;
        for (OSSObjectSummary ossObjectSummary : ossObjectSummaries) {
            final String ossKey = ossObjectSummary.getKey();
            List<String> fileName = StrUtil.split(FileUtil.mainName(ossKey), "+");
            if (fileName.size() < 3) {
                log.info("文件加工命名不规范,address={}", ossKey);
                continue;
            }
            Map<String, String> fieldMap = MapBuilder.<String, String>create()
                    .put("sceneType", fileName.get(0))
                    .put("templateCode", fileName.get(1))
                    .put("bizSerial", fileName.get(2))
                    .put("contractPath", ossKey)
                    .put("bucketName", bucketName)
                    .put("lineNo", String.valueOf(++lineNo))
                    .put("channel", tradeBatchFile.getChannel()).build();
            buffList.add(ReconFileMapping.INSTANCE.convertReconFileMapToPo(fieldMap, tradeBatchFile.getFileType(), tradeBatchFile.getBatchNo(),
                    tradeBatchFile.getChannel(), lineNo));
            totalSize--;
            if (buffList.size() >= 1000 || totalSize <= 0) {
                this.insertOrUpd(buffList);
                buffList.clear();
            }
        }
        return ossObjectSummaries.size();
    }

    /**
     * 从借款记录中提取利率信息
     * <p>
     * 从借款记录的lendInfo字段（JSON格式）中解析出LendSubmitBO对象，
     * 并提取客户风险定价费率(lendFeeRate)作为利率返回。
     * </p>
     * <p>
     * <strong>百分比转换规则：</strong><br>
     * - 如果 lendFeeRate > 1，则认为是百分比格式（如 5.5 表示 5.5%），需要除以100转换为小数<br>
     * - 如果 lendFeeRate <= 1，则认为已经是小数格式（如 0.055 表示 5.5%），直接使用
     * </p>
     *
     * @param lendR 借款记录，包含JSON格式的借款信息
     * @return 利率（小数格式，保留6位小数），如果无法获取则返回null
     */
    protected BigDecimal getLendFeeRateFromRecord(LendRecord lendR) {
        if (lendR == null) {
            return null;
        }

        // 从lendInfo字段解析LendSubmitBO对象
        return Optional.ofNullable(lendR.getLendInfo())
                .map(lendInfo -> JSON.parseObject(lendInfo, LendSubmitBO.class))
                .map(LendSubmitBO::getLendFeeRate)
                .map(this::convertFeeRateToDecimal)
                .orElse(null);
    }

    /**
     * 将费率转换为小数格式
     * <p>
     * 如果费率大于1，认为是百分比格式，需要除以100；
     * 否则直接返回原值。
     * </p>
     *
     * @param feeRate 原始费率
     * @return 小数格式的费率（保留6位小数）
     */
    public BigDecimal convertFeeRateToDecimal(BigDecimal feeRate) {
        if (feeRate.compareTo(BigDecimal.ONE) > 0) {
            // 百分比格式，需要除以100转换为小数
            return cn.caijiajia.channelcoreapi.util.NumberUtil.divide(feeRate, ONE_HUNDRED, FEE_RATE_SCALE);
        }
        // 已经是小数格式，直接返回
        return feeRate;
    }

    /**
     * 批量插入或修改
     *
     * @param buffList 批量数据
     * @return 数量
     */
    protected abstract int insertOrUpd(List<?> buffList);

    /**
     * 换预标准数据转标准数据
     *
     * @param rechargeRecordFileBO rechargeRecordFileBO
     * @param sharding             分片对象
     * @param tradeBatchFile       tradeBatchFile
     * @param startLine            开始行
     * @param endLine              结束行
     */
    protected abstract void converPreNormalDataToNormal(RechargeReconFileBO rechargeRecordFileBO, TradeBatchDetailFile sharding, TradeBatchFile tradeBatchFile, int startLine, int endLine);

    /**
     * 标准数据上传OSS文件
     *
     * @param tradeBatchFile 文件任务
     * @param fileAddress    文件地址
     * @param fileName       文件名
     */
    protected abstract void uploadReconLoanFileNormalToOss(TradeBatchFile tradeBatchFile, String fileAddress, String fileName);

}
