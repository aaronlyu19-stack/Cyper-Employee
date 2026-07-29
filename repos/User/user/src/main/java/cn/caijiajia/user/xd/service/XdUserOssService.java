package cn.caijiajia.user.xd.service;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.alibaba.fastjson.JSON;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OSS服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class XdUserOssService {

    @Autowired
    private OssService ossService;

    /**
     * 读取文件列表
     * @param bucketName bucketName
     * @param filePath 文件路径
     * @param account 账号
     * @return 文件列表
     */
    public List<OSSObjectSummary> listObjects(String bucketName, String filePath, String account) {
        log.info("[Oss] 读取文件列表，文件地址：{}/{} ", bucketName, filePath);
        try {
            AliyunVaultContext.setAccount(account);
            ObjectListing listing = ossService.listObjects(bucketName, filePath);
            log.info("[DDS] 读取文件列表，入参filePath:{},返回值:{}", filePath, JSON.toJSONString(listing));

            if (CollectionUtils.isEmpty(listing.getObjectSummaries())) {
                log.warn("[DDS] 数据文件路径目录为空：{}/{} ", bucketName, filePath);
                return new ArrayList<>();
            }
            List<OSSObjectSummary> summaryList = listing.getObjectSummaries();
            if (summaryList.isEmpty()) {
                log.warn("[DDS] 找不到指定路径文件，路径：{}", filePath);
                return new ArrayList<>();
            }
            log.info("[DDS] 读取到的文件列表 {}", summaryList.stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));
            return summaryList;
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 读取文件内容
     * @param bucketName bucketName
     * @param fileKey 文件Key
     * @param context 账号
     * @param clazz 类型
     * @param <T> 类型
     * @return List
     * @throws IOException IOException
     */
    public <T> List<T> bufferedReader(String bucketName, String fileKey, String context, Class<T> clazz) throws IOException {
        try {
            AliyunVaultContext.setAccount(context);
            try (InputStream fileStream = ossService.downloadFile(bucketName, fileKey);
                 InputStreamReader inputStreamReader = new InputStreamReader(fileStream, StandardCharsets.UTF_8);
                 BufferedReader bufferedReader = new BufferedReader(inputStreamReader)
            ) {
                ColumnPositionMappingStrategy<T> mappingStrategy = new ColumnPositionMappingStrategy<>();
                mappingStrategy.setType(clazz);
                CsvToBean<T> billSyncCsvInfos = new CsvToBeanBuilder<T>(bufferedReader)
                        .withMappingStrategy(mappingStrategy)
                        .withType(clazz)
                        .withSeparator(',')
                        .withEscapeChar('\0') // 禁用反斜杠的转义
                        .build();
                return billSyncCsvInfos.parse();
            }
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }
}