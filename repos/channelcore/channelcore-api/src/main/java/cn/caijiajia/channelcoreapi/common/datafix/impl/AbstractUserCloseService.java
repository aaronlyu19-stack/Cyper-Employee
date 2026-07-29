package cn.caijiajia.channelcoreapi.common.datafix.impl;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.channelcoreapi.common.datafix.IUserCloseService;
import cn.caijiajia.channelcoreapi.common.datafix.bo.UserCloseFixBO;
import cn.caijiajia.channelcoreapi.constants.datafix.DealStatus;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.repository.DataRepairRecordRepository;
import cn.caijiajia.channelcoreapi.repository.UserRepository;
import cn.caijiajia.channelcoreapi.repository.po.DataRepairRecord;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <p>
 * Copyright (C) 2025/11/14 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/11/14
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 用户注销服务抽象基类，提取公共逻辑
 * @datetime 2025/11/14
 **/
@Slf4j
public abstract class AbstractUserCloseService implements IUserCloseService {

    protected static final String OSS_ACCOUNT = "bigdata";
    protected static final String BUCKET_NAME = "lattebank-bigdata-dp-ads-app-recon";
    private static final int FIELD_MAP_INITIAL_CAPACITY = 16;

    @Autowired
    protected DataRepairRecordRepository dataRepairRecordRepository;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected OssService ossService;

    @Autowired
    protected OssDelegator ossDelegator;

    /**
     * 获取业务标识
     *
     * @return 业务标识
     */
    public abstract String getBizKey();

    /**
     * 获取默认文件名
     *
     * @return 默认文件名
     */
    protected abstract String getDefaultFileName();

    /**
     * 获取字段格式列表
     *
     * @return 字段格式列表
     */
    protected abstract List<String> getFieldFormatList();

    /**
     * 注销用户
     *
     * @param uid              用户ID
     * @param channel          渠道
     * @param dataRepairRecord 数据修复记录
     * @param recordNumber     记录行号
     */
    protected abstract void closeUser(String uid, String channel, DataRepairRecord dataRepairRecord, long recordNumber);

    @Override
    public void doClose(UserCloseFixBO userCloseFixBO) {
        String bucketName = Optional.ofNullable(userCloseFixBO.getBucketName()).orElse(BUCKET_NAME);
        String fileName = userCloseFixBO.getFileName();
        SchedulerExt schedulerExt = SchedulerUtils.getSchedulerExt(
                userCloseFixBO.getExecuteThreadNum(),
                userCloseFixBO.getMaxWaitTaskCount()
        );
        downloadAndCloseUser(bucketName, fileName, schedulerExt);
    }

    /**
     * 下载并注销用户
     *
     * @param bucketName   OSS桶名
     * @param fileName     文件名
     * @param schedulerExt 调度扩展
     */
    private void downloadAndCloseUser(String bucketName, String fileName, SchedulerExt schedulerExt) {
        log.info("数禾用户注销任务开始，bucketName:{}, fileName:{}", bucketName, fileName);
        List<OSSObjectSummary> ossFileDataList = ossService.getOssFileData(bucketName, fileName);
        if (CollectionUtils.isEmpty(ossFileDataList)) {
            log.info("数禾用户注销 文件不存在，bucketName:{}, fileName:{}", bucketName, fileName);
            return;
        }
        for (OSSObjectSummary ossFileData : ossFileDataList) {
            handleOssFile(ossFileData, schedulerExt);
        }
    }

    /**
     * 处理OSS文件
     *
     * @param ossFileData  OSS文件数据
     * @param schedulerExt 调度扩展
     */
    protected void handleOssFile(OSSObjectSummary ossFileData, SchedulerExt schedulerExt) {
        String bucketName = ossFileData.getBucketName();
        String address = ossFileData.getKey();
        AliyunVaultContext.setAccount(OSS_ACCOUNT);
        try (
                InputStream inputStream = ossDelegator.downloadFile(bucketName, address);
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT)
        ) {
            for (CSVRecord csvRecord : csvParser) {
                handleCsvRecord(csvRecord, schedulerExt);
            }
        } catch (Exception e) {
            throw new ServiceException("数禾用户注销 read source csv file error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 处理CSV记录
     *
     * @param csvRecord    CSV记录
     * @param schedulerExt 调度扩展
     */
    protected void handleCsvRecord(CSVRecord csvRecord, SchedulerExt schedulerExt) {
        Map<String, String> fieldMap = parseCsvFields(csvRecord);
        long recordNumber = csvRecord.getRecordNumber();
        String uid = fieldMap.get("uid");
        String channel = fieldMap.get("channel");
        if (StringUtils.isAnyBlank(uid, channel)) {
            log.warn("数禾用户注销 uid or channel is null 不处理，recordNumber:{}", recordNumber);
            return;
        }
        final String batchNo = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        DataRepairRecord dataRepairRecord = dataRepairRecordRepository.init(new DataRepairRecord()
                .setChannel(channel)
                .setDealStatus(DealStatus.INIT)
                .setUid(uid)
                .setBizKey(getBizKey())
                .setBatchNo(batchNo));
        try {
            SchedulerUtils.scheduler(schedulerExt, () -> closeUser(uid, channel, dataRepairRecord, recordNumber));
        } catch (InterruptedException e) {
            log.warn("数禾用户注销执行异常", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 解析CSV字段到Map
     *
     * @param csvRecord CSV记录
     * @return 字段Map
     */
    protected Map<String, String> parseCsvFields(CSVRecord csvRecord) {
        Map<String, String> fieldMap = new HashMap<>(FIELD_MAP_INITIAL_CAPACITY);
        int csvRecordSize = csvRecord.size();
        long recordNumber = csvRecord.getRecordNumber();
        List<String> fieldFormatSampleList = getFieldFormatList();
        // 解析CSV字段
        for (int i = 0; i < fieldFormatSampleList.size(); i++) {
            String key = fieldFormatSampleList.get(i);
            if (csvRecordSize > i) {
                fieldMap.put(key, csvRecord.get(i));
                continue;
            }
            log.warn("数禾用户注销 csvRecord 参数缺失，请确认第{}行第{}列参数完整，预期的字段为：{}", recordNumber, i + 1, key);
        }
        return fieldMap;
    }
}