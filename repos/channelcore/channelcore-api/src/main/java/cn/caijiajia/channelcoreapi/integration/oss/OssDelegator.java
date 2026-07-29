package cn.caijiajia.channelcoreapi.integration.oss;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.BaseDelegator;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import com.alibaba.fastjson.util.IOUtils;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * <pre>
 * 调用oss应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component("apiOssDelegator")
public class OssDelegator extends BaseDelegator {

    @Autowired
    private OssService ossService;

    /**
     * 获取文件列表
     *
     * @param bucketName 文件桶名
     * @param prefix     文件key前缀
     * @return ObjectListing
     */
    public ObjectListing listObjects(String bucketName, String prefix) {
        return super.apply(() -> ossService.listObjects(bucketName, prefix));
    }

    /**
     * 获取文件列表
     * @param bucketName 文件桶名
     * @param prefix 文件key前缀
     * @param marker marker
     * @param delimiter delimiter
     * @param maxKeys 默认不传值是100
     * @return
     */
    public ObjectListing listObjects(String bucketName, String prefix, String marker, String delimiter, Integer maxKeys) {
        return super.apply(() -> ossService.listObjects(bucketName, prefix, marker, delimiter, maxKeys));
    }

    /**
     * 文件下载
     *
     * @param bucketName 文件桶名
     * @param keyName    文件key
     * @return InputStream
     */
    public InputStream downloadFile(String bucketName, String keyName) {
        return super.apply(() -> ossService.downloadFile(bucketName, keyName));
    }

    /**
     * 文件上传
     *
     * @param bucketName 文件桶名
     * @param fileName   文件名
     * @param filePath   文件路径
     * @param fileBase64 文件base64
     */
    public void uploadFile(String bucketName, String fileName, String filePath, String fileBase64) {
        super.apply(() -> {
            byte[] bytes = Base64.decodeBase64(fileBase64);
            try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
                ossService.uploadFile(bucketName, filePath, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            } catch (IOException e) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "上传图片到OSS异常");
            }
        });
    }

    /**
     * 上传文件
     * @param inputStream inputStream
     * @param bucketName bucketName
     * @param folderName folderName
     * @param fileName fileName
     * @return FileInfo
     */
    public void uploadFile(InputStream inputStream, String bucketName, String folderName, String fileName) {
        super.apply(() -> {
            try {
                // 上传文件
                ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            } catch (Exception e) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "上传图片到OSS异常");
            } finally {
                IOUtils.close(inputStream);
            }
        });
    }
    
    /**
     * 删除文件
     * 
     * @param bucketName bucketName
     * @param keyName 文件名
     */
    public void deleteObjects(String bucketName, String keyName) {
        super.apply(() -> {
            try {
                ossService.delete(bucketName, keyName);
            } catch (Exception e) {
                throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR, "删除OSS文件异常");
            } 
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_OSS_ERROR.getMsg();
    }
}
