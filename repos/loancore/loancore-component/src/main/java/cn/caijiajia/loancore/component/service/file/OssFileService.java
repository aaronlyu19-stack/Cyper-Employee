package cn.caijiajia.loancore.component.service.file;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.component.config.Configs;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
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
public class OssFileService {

    @Autowired
    @Setter
    private OssService ossService;

    @Autowired
    private Configs configs;

    /**
     * 从oss文件读取数据并执行（支持批量处理）
     *
     * @param bucketName       文件桶名
     * @param filePath         文件地址
     * @param keyPrefix        文件前缀
     * @param batchSize        批次大小
     * @param consumer         消费者（接收 Map 列表）
     */
    public void processOssFilesInBatchesWithAccont(String bucketName,
                                                   String filePath,
                                                   String keyPrefix,
                                                   int batchSize,
                                                   Consumer<List<String>> consumer) throws IOException {
        Map<String, String> bucketAccountMappingMap = configs.getBucketAccountMappingMap();
        String account = bucketAccountMappingMap.get(bucketName);
        // 默认账号访问OSS
        if (StringUtils.isBlank(account)){
            processOssFilesInBatches(bucketName, filePath, keyPrefix, batchSize, consumer);
            return;
        }
        // 跨账号访问OSS
        try {
            AliyunVaultContext.setAccount(account);
            processOssFilesInBatches(bucketName, filePath, keyPrefix, batchSize, consumer);
        }finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 从oss文件读取数据并执行（支持批量处理）
     *
     * @param bucketName       文件桶名
     * @param filePath         文件地址
     * @param keyPrefix        文件前缀
     * @param batchSize        批次大小
     * @param consumer         消费者（接收 Map 列表）
     */
    public void processOssFilesInBatches(String bucketName,
                                         String filePath,
                                         String keyPrefix,
                                         int batchSize,
                                         Consumer<List<String>> consumer) throws IOException {
        final List<OSSObjectSummary> ossFileData = this.getOssFileData(bucketName, filePath);

        for (OSSObjectSummary ossFileDatum : ossFileData) {
            // 非指定文件前缀，跳过
            if (StringUtils.isNotBlank(keyPrefix) &&
                    !ossFileDatum.getKey().contains(keyPrefix)){
                continue;
            }
            try (InputStream inputStream = ossService.downloadFile(bucketName, ossFileDatum.getKey());
                 InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                 BufferedReader reader = new BufferedReader(isr)) {

                String line;
                List<String> lines = new ArrayList<>(batchSize);

                while ((line = reader.readLine()) != null) {
                    lines.add(line);

                    // 达到批次大小时消费
                    if (lines.size() >= batchSize) {
                        consumer.accept(lines);
                        lines = new ArrayList<>(batchSize); // 重置批次
                    }
                }

                // 处理剩余不足一个批次的数据
                if (!lines.isEmpty()) {
                    consumer.accept(lines);
                }

            } catch (Exception e) {
                log.error("读取 OSS 文件出错，bucket: {}, key: {}", bucketName, ossFileDatum.getKey(), e);
                throw e;
            }
        }
    }



    /**
     * 扫描制定文件目录下数据
     *
     * @param fileOssBuketName 文件桶名
     * @param filePath       文件地址
     * @return List<OSSObjectSummary>
     */
    public List<OSSObjectSummary> getOssFileData(String fileOssBuketName,
                                                 String filePath) {
        try {
            ObjectListing listing = ossService.listObjects(fileOssBuketName, filePath);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn(">>>检测到文件路径下为空 {},{} 内容为空!", fileOssBuketName, filePath);
                return Collections.emptyList();
            }
            log.info("文件路径 {},{} ,文件数量.size={}", fileOssBuketName, filePath, listing.getObjectSummaries().size());
            return listing.getObjectSummaries();
        } catch (Exception e) {
            log.error("getOssFileData error", e);
            return Collections.emptyList();
        }
    }

}

