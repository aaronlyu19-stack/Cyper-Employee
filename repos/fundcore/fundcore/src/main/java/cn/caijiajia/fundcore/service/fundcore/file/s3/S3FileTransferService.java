package cn.caijiajia.fundcore.service.fundcore.file.s3;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.ListObjectsRequest;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.util.FileUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.amazonaws.util.StringInputStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.SequenceInputStream;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static java.util.stream.Collectors.toList;

/**
 * @Author wangjingyuan
 * @Date 2019-06-12 16:15
 * @Version 1.0
 **/
@Slf4j
@Service
public class S3FileTransferService {

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private OssService ossService;

    public static final String BIGDATA_FLAG = "bigdata";

    /**
     * 上传字符串到S3服务器
     *
     * @param fileName
     * @param contentType
     * @param fileContent
     * @return
     */
    public boolean uploadStrings(String fileName, String contentType, String fileContent) {
        // 判断文件是否存在，如果存在则删除重建
        clear(fileName);
//        String finalContent = fileContents.stream().collect(Collectors.joining(System.getProperty("line.separator")));
//        finalContent += System.getProperty("line.separator");
        try (InputStream is = new StringInputStream(fileContent)) {
            return s3Service.uploadFile(bucketName, fileName, is, contentType);
        } catch (Exception ex) {
            log.warn("S3文件上传失败", ex);
            return false;
        }
    }

    /**
     * 文件流合并
     *
     * @param beforeMergeNames
     * @param afterMergeName
     * @param contentType
     * @return
     */
    public boolean mergeFiles(List<String> beforeMergeNames, String afterMergeName, String contentType) {
        try {
            // 读取所有文件的流并合并成新的流
            List<InputStream> fileInputStream = beforeMergeNames.stream()
                    .map(fileName -> s3Service.downloadFile(bucketName, fileName))
                    .collect(toList());
            final Iterator<InputStream> itr = fileInputStream.iterator();
            Enumeration<InputStream> en = new Enumeration<InputStream>() {
                @Override
                public boolean hasMoreElements() {
                    return itr.hasNext();
                }

                @Override
                public InputStream nextElement() {
                    return itr.next();
                }
            };

            // 新流上传，是否需要删除子文件？
            // TODO 添加表头
            try (SequenceInputStream finalInputStream = new SequenceInputStream(en)) {
                clear(afterMergeName);
                return s3Service.uploadFile(bucketName, afterMergeName, finalInputStream, contentType);
            }
        } catch (Exception e) {
            log.warn("文件合并失败", e);
            return false;
        }
    }

    /**
     * 删除已存在的文件
     *
     * @param fileName
     */
    private void clear(String fileName) {
        boolean isExists = s3Service.doesObjectExist(bucketName, fileName);
        if (isExists) {
            s3Service.delete(bucketName, fileName);
        }
    }

    /**
     * 返回文件内容的字符串
     *
     * @param fileName
     * @return
     */
    public String downloadString(String fileName, String charsetName) {
        return downloadListFromS3(bucketName, fileName, charsetName);
    }

    /**
     * 返回文件内容的List
     * @param fileName 文件名
     * @param charsetName  字符集
     * @return
     */
    public List<String> downloadList(String fileName, String charsetName){
        List<String> lines = new ArrayList<>();
        if (s3Service.doesObjectExist(bucketName, fileName)) {
            try (InputStream inputStream = s3Service.downloadFile(bucketName, fileName)) {
                List<String> readLines = IOUtils.readLines(inputStream,charsetName);
                lines.addAll(readLines);
            } catch (Exception e) {
                throw new CjjClientException(ErrorResponse.S3_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.S3_DOWNLOAD_FILE_ERR_MSG);
            }
        }
        return lines;
    }

    public boolean isFileExist(String s3Path) {
        return s3Service.doesObjectExist(bucketName, s3Path);
    }

    public String downloadString(String bucketName, String fileName, String chartName) {
        return downloadListFromS3(bucketName, fileName, chartName);
    }

    public String downloadListFromS3(String bucketName, String fileName, String charsetName){
        if (s3Service.doesObjectExist(bucketName, fileName)) {
            try (InputStream inputStream = s3Service.downloadFile(bucketName, fileName);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, charsetName))) {
                StringBuilder sb = new StringBuilder();
                String line = null;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append(CommonConstant.LINE_SEPERATOR);
                }
                return sb.toString();
            } catch (Exception e) {
                throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
            }
        }
        return null;
    }

    /**
     * 批量处理文件
     * @param bucketName 存储桶名称
     * @param ossPath    文件路径
     * @param indexMap   字段索引
     * @param clz        实体类
     * @return 处理结果
     * @param <T> 实体类
     */
    public  <T> List<T> processFiles(String bucketName, String ossPath, Map<String, Integer> indexMap, Class<T> clz) {

        List<T> list = new ArrayList<>();
        try {
            if (bucketName.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.setAccount(BIGDATA_FLAG);
            }

            ListObjectsRequest objectsRequest = new ListObjectsRequest(bucketName);
            objectsRequest.setMaxKeys(1000);
            objectsRequest.setPrefix(ossPath);
            ObjectListing listing = ossService.listObjects(objectsRequest);
            if (listing.getObjectSummaries().isEmpty()) {
                log.warn("数据文件为空，bucketName {}, ossPatch {}", bucketName, ossPath);
            }
            log.info("开始解析数据文件，bucketName:{}，路径信息{}，文件个数{} ", bucketName, ossPath, listing.getObjectSummaries().size());

            // 循环遍历读取每个文件
            listing.getObjectSummaries().forEach(objectSummary -> {
                Optional.of(readOssFileAndParse(bucketName, objectSummary, indexMap, clz)).ifPresent(list::addAll);
            });

            return list;
        } finally {
            if (bucketName.contains(BIGDATA_FLAG)) {
                AliyunVaultContext.removeAccount();
            }
        }

    }

    /**
     * 读取OSS文件并解析
     * @param bucketName OSS桶名称
     * @param ossObjectSummary OSS文件信息
     * @param indexMap  字段索引
     * @param clz   解析的对象类型
     * @return      解析后的对象列表
     * @param <T>   传入的类型
     */
    private <T> List<T> readOssFileAndParse(String bucketName, OSSObjectSummary ossObjectSummary, Map<String, Integer> indexMap, Class<T> clz) {
        // 从OSS下载文件并转为字符串
        String fileStr = FileUtil.readFileByInputStream(ossService.downloadFile(bucketName, ossObjectSummary.getKey()));

        // 解析文件字符串为业务对象列表
        return FileUtil.parseFile(fileStr, "\\|", indexMap, clz);

    }

    public String getChartName() {
        return Charset.defaultCharset().name();
    }
}
