package cn.caijiajia.channelcore.service.file;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchDetailFile;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.google.common.base.Joiner;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * oss文件处理类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/24
 */
@Slf4j
@Service
public class OssFileService {

    private static final String OSS_ACCOUNT = "bigdata";

    @Autowired
    private OssService ossService;

    /**
     * 扫描制定文件目录下数据
     *
     * @param channel          渠道
     * @param fileType         文件类型
     * @param fileOssBuketName 文件桶名
     * @param ossAddress       文件地址
     * @return List<OSSObjectSummary>
     */
    public List<OSSObjectSummary> getOssFileData(String channel, String fileType, String fileOssBuketName, String ossAddress) {
        try {
            AliyunVaultContext.setAccount(OSS_ACCOUNT);
            List<OSSObjectSummary> ossObjectSummaries = new ArrayList<>();
            ObjectListing listing = ossService.listObjects(fileOssBuketName, ossAddress);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn(">>>{} 检测到文件路径下为空 {},{} 内容为空!", channel, fileOssBuketName, ossAddress);
                return ossObjectSummaries;
            }
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                if (ossAddress.equals(ossObjectSummary.getKey())) {
                    log.warn("{} 非文件路径舍弃,path={}", channel, ossObjectSummary.getKey());
                    continue;
                }
                ossObjectSummaries.add(ossObjectSummary);
            }
            if (CollectionUtils.isEmpty(ossObjectSummaries)) {
                log.warn(">>>{} 检测到 {},{} 内容为空!", channel, fileOssBuketName, ossAddress);
            }
            log.info("{} 文件对账文件数量.size={},fileType={}", channel, ossObjectSummaries.size(), fileType);
            return ossObjectSummaries;
        } catch (Exception e) {
            log.error("getOssFileData error", e);
            return Lists.newArrayList();
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 下载文件到本地临时文件
     *
     * @param tradeBatchDetailFile 批处理文件明细
     * @param localTempFilePath    本地临时文件
     * @param delimiter            分割符
     */
    public void downloadFile(TradeBatchDetailFile tradeBatchDetailFile, String localTempFilePath, String delimiter) {
        if (tradeBatchDetailFile == null || localTempFilePath == null) {
            throw new IllegalArgumentException("tradeBatchDetailFile and localTempFilePath cannot be null");
        }
        final String context = tradeBatchDetailFile.getContext();
        final String[] split = StringUtils.split(context, ":");
        if (split.length != 2) {
            throw new IllegalArgumentException("Invalid context format: " + context);
        }
        String bucketName = split[0];
        String address = split[1];
        AliyunVaultContext.setAccount(OSS_ACCOUNT);
        try (
                InputStream inputStream = ossService.downloadFile(bucketName, address);
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT);
                // 创建一个 BufferedWriter 用于写入本地临时文件，若文件不存在则创建，以追加模式写入
                BufferedWriter writer = Files.newBufferedWriter(Paths.get(localTempFilePath), StandardOpenOption.CREATE, StandardOpenOption.APPEND)
        ) {
            delimiter = StringUtils.defaultIfBlank(delimiter, ",");
            for (CSVRecord csvRecord : csvParser) {
                String line = Joiner.on(delimiter).join(csvRecord);
                writer.write(line);
                writer.newLine();
            }
        } catch (Exception e) {
            throw new ServiceException("writeTempFile error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }
}
