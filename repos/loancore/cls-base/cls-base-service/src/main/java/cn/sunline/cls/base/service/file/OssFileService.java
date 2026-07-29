package cn.sunline.cls.base.service.file;

import brave.Tracing;
import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.service.file.bo.OssFileReadBO;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
@Service
public class OssFileService {

    /**
     * 日志
     */
    private final Logger log = LoggerFactory.getLogger(getClass());
    /**
     * 默认列分隔符
     */
    private static final String DEFAULT_FILE_DELIMITER = ",";

    @Autowired
    private OssService ossService;

    /**
     * 从oss文件读取数据处理
     *
     * @param ossFileReadBO 文件读取业务对象
     * @param consumer      执行防范
     */
    public void handle(OssFileReadBO ossFileReadBO, Consumer<Map<String, String>> consumer) {
        final SchedulerExt schedulerExt = this.getSchedulerExt(ossFileReadBO.getnThread(), ossFileReadBO.getMaxWaitTaskCount());
        this.readFromOssFile(ossFileReadBO.getBucketName(), ossFileReadBO.getFilePath(), ossFileReadBO.getOssAccount(), ossFileReadBO.getFieldList(),
                ossFileReadBO.getOssFileDelimiter(), consumer, schedulerExt);
    }

    /**
     * 从oss文件读取数据并执行
     *
     * @param bucketName       文件桶名
     * @param filePath         文件地址
     * @param ossAccount       oss账户
     * @param fieldList        列
     * @param ossFileDelimiter 列分隔符
     * @param consumer         消费者
     * @param schedulerExt     异步执行器
     */
    public void readFromOssFile(String bucketName, String filePath, String ossAccount, String fieldList, String ossFileDelimiter, Consumer<Map<String, String>> consumer, SchedulerExt schedulerExt) {
        try {
            final List<OSSObjectSummary> ossFileData = this.getOssFileData(bucketName, filePath, ossAccount);
            AliyunVaultContext.setAccount(ossAccount);
            for (OSSObjectSummary ossFileDatum : ossFileData) {
                try (
                        InputStream inputStream = ossService.downloadFile(bucketName, ossFileDatum.getKey());
                        InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                        BufferedReader reader = new BufferedReader(isr)
                ) {
                    final String ossDelimiter = StringUtils.defaultIfBlank(ossFileDelimiter, DEFAULT_FILE_DELIMITER);
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (schedulerExt != null) {
                            String l = line;
                            this.scheduler(schedulerExt, Tracing.current().currentTraceContext().wrap(() -> handleLine(fieldList, consumer, ossDelimiter, l)));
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
     * @return List<OSSObjectSummary>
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
     *
     * @param fieldList    列
     * @param consumer     执行方法
     * @param ossDelimiter 列分隔符
     * @param line         行数据
     */
    private void handleLine(String fieldList, Consumer<Map<String, String>> consumer, String ossDelimiter, String line) {
        String[] item = line.split(ossDelimiter);
        Map<String, String> map = Maps.newLinkedHashMap();
        int i = 0;
        for (String field : fieldList.split(DEFAULT_FILE_DELIMITER)) {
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

    /**
     * 调度执行job
     *
     * @param scheduler 调度器
     * @param runnable  执行线程
     * @throws InterruptedException 中断异常
     */
    public void scheduler(SchedulerExt scheduler, Runnable runnable) throws InterruptedException {
        if (scheduler != null) {
            scheduler.sched(runnable);
        } else {
            runnable.run();
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread          执行线程数
     * @param maxWaitTaskCount 并发线程数
     * @return SchedulerExt
     */
    public SchedulerExt getSchedulerExt(Integer nThread, Integer maxWaitTaskCount) {
        return new SchedulerExt(ObjectUtils.defaultIfNull(nThread, 10), ObjectUtils.defaultIfNull(maxWaitTaskCount, 1000));
    }
}
