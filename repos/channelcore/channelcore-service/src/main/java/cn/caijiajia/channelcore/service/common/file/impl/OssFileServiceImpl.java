package cn.caijiajia.channelcore.service.common.file.impl;

import brave.Tracing;
import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.service.common.file.IOssFileService;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * <pre>
 * oss文件相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/15
 */
@Slf4j
@Service
public class OssFileServiceImpl implements IOssFileService {

    @Autowired
    private OssService ossService;

    @Override
    public void readFile(String bucketName, String filePath, String ossAccount, String fieldList, String ossFileDelimiter, Consumer<Map<String, String>> consumer, SchedulerExt schedulerExt) {
        try {
            final List<OSSObjectSummary> ossFileData = this.getOssFileData(bucketName, filePath, ossAccount);
            AliyunVaultContext.setAccount(ossAccount);
            for (OSSObjectSummary ossFileDatum : ossFileData) {
                try (
                        InputStream inputStream = ossService.downloadFile(bucketName, ossFileDatum.getKey());
                        InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                        BufferedReader reader = new BufferedReader(isr);
                ) {
                    final String ossDelimiter = StringUtils.defaultIfBlank(ossFileDelimiter, ",");
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (schedulerExt != null) {
                            String l = line;
                            SchedulerUtils.scheduler(schedulerExt, Tracing.current().currentTraceContext().wrap(() -> handleLine(fieldList, consumer, ossDelimiter, l)));
                        } else {
                            handleLine(fieldList, consumer, ossDelimiter, line);
                        }
                    }
                } catch (Exception e) {
                    log.info("readOssFile error", e);
                }
            }
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 扫描制定文件目录下数据
     *
     * @param fileOssBuketName 文件桶名
     * @param ossAddress       文件地址
     * @param ossAccount       oss账户
     * @return
     */
    public List<OSSObjectSummary> getOssFileData(String fileOssBuketName, String ossAddress, String ossAccount) {
        try {
            AliyunVaultContext.setAccount(ossAccount);
            List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
            ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn(">>>检测到文件路径下为空 {},{} 内容为空!", fileOssBuketName, ossAddress);
                return ossObjectSummaries;
            }
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                if (ossAddress.equals(ossObjectSummary.getKey())) {
                    log.warn("非文件路径舍弃,path={}", ossObjectSummary.getKey());
                    continue;
                }
                ossObjectSummaries.add(ossObjectSummary);
            }

            if (CollectionUtils.isEmpty(ossObjectSummaries)) {
                log.warn(">>>检测到文件路径下 {},{} 内容为空!", fileOssBuketName, ossAddress);
            }
            log.info("文件路径 {},{} ,文件数量.size={}", fileOssBuketName, ossAddress, ossObjectSummaries.size());
            return ossObjectSummaries;
        } catch (Exception e) {
            log.error("getOssFileData error", e);
            return Lists.newArrayList();
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 处理每行数据
     * @param fieldList
     * @param consumer
     * @param ossDelimiter
     * @param line
     */
    private void handleLine(String fieldList, Consumer<Map<String, String>> consumer, String ossDelimiter, String line) {
        String[] item = line.split(ossDelimiter);
        Map<String, String> map = Maps.newLinkedHashMap();
        int i = 0;
        for (String field : fieldList.split(",")) {
            if (item.length <= i) {
                break;
            }
            String value = item[i];
            map.put(field, value);
            i++;
        }
        // 每读一行数据消费一次
        consumer.accept(map);
    }
}
