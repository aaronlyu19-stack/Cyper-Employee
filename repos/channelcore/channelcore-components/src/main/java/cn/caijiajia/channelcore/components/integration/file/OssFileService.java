package cn.caijiajia.channelcore.components.integration.file;


import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;


@Service
@Slf4j
public class OssFileService {
    static final Splitter.MapSplitter mapSplitter = Splitter.on("&").withKeyValueSeparator("=");

    @Resource
    private OssService ossService;


    public FileInfo uploadFileContent(String bucketName,String picFtpPath, String folderName, String fileName) {
        if (StringUtils.isEmpty(picFtpPath)) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "图片不存在");
        }
        ByteArrayInputStream inputStream = null;
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] bytes1 = decoder.decode(picFtpPath);
            inputStream = new ByteArrayInputStream(bytes1);
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            return FileInfo.builder()
                    .bucketName(bucketName)
                    .fileName(fileName)
                    .filePath(folderName)
                    .build();
        } catch (Exception e) {
            log.error("upload file to aliOSS fail", e);
        } finally {
            IOUtils.close(inputStream);
        }
        return null;
    }


    /**
     * 上传文件
     * @param inputStream inputStream
     * @param bucketName bucketName
     * @param folderName folderName
     * @param fileName fileName
     * @return FileInfo
     */
    public FileInfo uploadFile(InputStream inputStream, String bucketName, String folderName, String fileName) {

        try {
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            return FileInfo.builder()
                    .bucketName(bucketName)
                    .fileName(fileName)
                    .filePath(folderName)
                    .build();
        } catch (Exception e) {
            log.error("upload file to aliOSS fail, folderName{}, fileName{}", folderName, fileName, e);
            Checker.throwSeverException(ChannelBusinessErrorEnum.UNKONW_PHOTO, "上传授信图片到OSS异常");
            return null;
        } finally {
            IOUtils.close(inputStream);
        }
    }


    /*
     * 从oss下载文件
     * */
    public InputStream downOssFile(FileInfo fileInfo) throws IOException {
        return ossService.downloadFile(fileInfo.getBucketName(), fileInfo.getFilePath(), fileInfo.getFileName());
    }


}
