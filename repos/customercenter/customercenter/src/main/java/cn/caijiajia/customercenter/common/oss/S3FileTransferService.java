package cn.caijiajia.customercenter.common.oss;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static cn.caijiajia.customercenter.base.enums.CodeEnum.S3_DOWNLOAD_FILE_ERROR;

/**
 * 文件服务器上传下载
 *
 * @author 付晓飞
 * @date 2025/2/25 16:20
 */
@Slf4j
@Service
public class S3FileTransferService {

    @Value("${customercenter.s3.bigdata.dp.bucketName}")
    private String dpBucketName;

    @Resource
    private OssService aliOssService;

    // 默认字符集
    public static final String DEFAULT_CHARSET = "UTF-8";

    /**
     * 返回文件内容的List
     *
     * @param fileName    文件名
     * @return
     */
    public List<String> downloadList(String fileName) {
        return downloadList(dpBucketName, fileName, DEFAULT_CHARSET);
    }

    /**
     * 返回文件内容的List
     *
     * @param fileName    文件名
     * @param charsetName 字符集
     * @return
     */
    public List<String> downloadList(String bucketName, String fileName, String charsetName) {
        List<String> readLines = new ArrayList<>();
        log.info("开始下载文件,{}", fileName);
        try {
            AliyunVaultContext.setAccount("bigdata");
            if (aliOssService.doesObjectExist(bucketName, fileName)) {
                try (InputStream inputStream = aliOssService.downloadFile(bucketName, fileName)) {
                    readLines = IOUtils.readLines(inputStream, charsetName);
                    log.info("fileName:{},读取到文件数据,{}", fileName, JSON.toJSONString(readLines));
                } catch (Exception e) {
                    ExceptionUtil.throwExceptionAndPrintLog(S3_DOWNLOAD_FILE_ERROR, "s3downFile", bucketName, fileName);
                }
            }
        } finally {
            AliyunVaultContext.removeAccount();
        }
        log.info("从s3获取到数据总数为,{}", readLines.size());
        return readLines;
    }

    /**
     * 获取文件夹下面所有文件列表
     *
     * @param folderName 文件夹
     * @param predicate  过滤规则
     * @return 文件名列表
     */
    public List<String> getFileListByPredicate(String folderName, Predicate<OSSObjectSummary> predicate) {
        String sep = "/";
        if (StringUtils.isNotBlank(folderName) && !folderName.endsWith(sep)) {
            // 如果不带/，如果是文件会列出改文件
            folderName += "/";
        }
        try {
            AliyunVaultContext.setAccount("bigdata");
            // 获取文件夹下面所有文件
            ObjectListing objectListing = aliOssService.listObjects(dpBucketName, folderName);
            if (Objects.nonNull(objectListing)) {
                if (predicate != null && CollectionUtils.isNotEmpty(objectListing.getObjectSummaries())) {
                    return objectListing.getObjectSummaries().stream().filter(predicate).map(OSSObjectSummary::getKey).collect(Collectors.toList());
                }
                return objectListing.getObjectSummaries().stream().map(OSSObjectSummary::getKey).collect(Collectors.toList());
            }

        } finally {
            AliyunVaultContext.removeAccount();
        }
        return Lists.newArrayList();
    }

}
