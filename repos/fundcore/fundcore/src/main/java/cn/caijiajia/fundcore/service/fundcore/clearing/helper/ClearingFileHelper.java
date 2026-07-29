package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @author MJC
 * @create 2022/3/12
 * @desc 二清 文件 助手
 **/
@Slf4j
@Component
public class ClearingFileHelper {

    @Autowired
    private S3Service s3Service;

    public static final String LINE_SEPARATOR = System.getProperty("line.separator");


    public List<String> readFile(String bucket, String path) {
        // 可能会存在多个文件
        try {
            log.info("开始解析二清数据文件,{} ,{}", bucket, path);
            if (bucket.contains("bigdata")) {
                AliyunVaultContext.setAccount("bigdata");
            }
            ObjectListing listing = s3Service.listObjects(bucket, path);
            if (listing.getObjectSummaries().isEmpty()) {
                return null;
            }

            List<String> result = new ArrayList<>();
            for (OSSObjectSummary ossObjectSummary : listing.getObjectSummaries()) {
                try {
                    log.info("二清历史数据文件,bucketName:{},key:{}", ossObjectSummary.getBucketName(), ossObjectSummary.getKey());
                    String fileStr = findFileStr(bucket, ossObjectSummary.getKey());
                    List<String> contentList = parseBatchFile(fileStr);
                    result.addAll(contentList);
                } catch (Exception e) {
                    log.warn("二清数据文件.通过桶下载解析文件异常", e);
                }
            }
            return result;
        } catch (Exception e) {
            log.warn("二清数据文件,通过桶下载解析文件异常", e);
            throw e;
        } finally {
            if (bucket.contains("bigdata")) {
                AliyunVaultContext.removeAccount();
            }
        }

    }

    private String findFileStr(String bucketName, String key) throws IOException {
        try (InputStream in = s3Service.downloadFile(bucketName, key);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(LINE_SEPARATOR);
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("二清数据文件:", e);
            throw e;
        }
    }

    private List<String> parseBatchFile(String fileStr) {
        if (Strings.isNullOrEmpty(fileStr)) {
            log.info("二清数据文件,解析下载的文件为空");
            return new ArrayList<>();
        }
        log.info("二清数据文件,下载的还款计划变更文件为{}", fileStr);
        Scanner in = null;
        try {
            List<String> list = new ArrayList<>();
            in = new Scanner(fileStr.trim());
            while (in.hasNextLine()) {
                String str = in.nextLine();
                list.add(str);
            }

            return list;
        } catch (Exception e) {
            log.warn("二清数据文件:", e);
            throw e;
        } finally {
            if (in != null) {
                in.close();
            }
        }
    }

}
