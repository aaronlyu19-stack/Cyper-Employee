package cn.caijiajia.channelcore.service.common;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.egressgateway.EgressgatewayFeignClient;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.Mimetypes;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

/**
 * Created by lizhongbao on 19/5/27.
 */
@Service
@Slf4j
public class FileService {
    static final Splitter.MapSplitter mapSplitter = Splitter.on("&").withKeyValueSeparator("=");


    @Value("${caijiajia.aliyun.oss.objStore.bucketName}")
    private String bucketName;
    @Resource
    private OssService ossService;
    @Autowired
    private EgressgatewayFeignClient egressgatewayFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    public ImageInfoReq uploadFile(String picFtpPath, String channel, PhotoTypeEnum photoTypeEnum) {
        if (StringUtils.isEmpty(picFtpPath)) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "图片不存在");
        }
        ByteArrayInputStream inputStream = null;
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] bytes1 = decoder.decode(picFtpPath);
            inputStream = new ByteArrayInputStream(bytes1);
            String fileName = UUID.randomUUID().toString();
            String folderName = "channelcore/" + channel + photoTypeEnum.getPath();
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            return ImageInfoReq.builder()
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

    public InputStream downThirdFile(String fileUrl) throws IOException {

        Map<String, String> egressMapping = configsUtil.getEgressMapping();
        String path = "";
        String egressAlias = "";

        int idx = fileUrl.indexOf("?");

        for (Map.Entry<String, String> mapping : egressMapping.entrySet()) {
            String key = mapping.getKey();
            int keyIdx = fileUrl.indexOf(key);
            if (keyIdx > -1) {
                egressAlias = mapping.getValue();
                if (idx > -1) {
                    //如果有?则截取到问号
                    path = fileUrl.substring(keyIdx + key.length() + 1, idx);
                } else {
                    path = fileUrl.substring(keyIdx + key.length() + 1);
                }
            }
        }
        if (StringUtils.isBlank(egressAlias)) {
            log.error("外部链接：{}未配置egressgateway..", fileUrl);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "服务异常");
        }

        Map<String, String> params = Maps.newHashMap();
        if (idx > -1) {
            String paramStr = fileUrl.substring(idx + 1);
            params = mapSplitter.split(paramStr);
        }
        Map<String, String> paramEncoding = Maps.newHashMap();
        for (Map.Entry<String, String> item : params.entrySet()) {
            String key = URLDecoder.decode(item.getKey(), StandardCharsets.UTF_8.name());
            String value = URLDecoder.decode(item.getValue(), StandardCharsets.UTF_8.name());
            paramEncoding.put(key, value);
        }

        log.info("egressgateway下载文件alias:{} path:{} params:{}", egressAlias, path, paramEncoding);
        Response response = egressgatewayFeignClient.downloadFile(egressAlias, path, paramEncoding);
        Response.Body body = response.body();
        InputStream is = body.asInputStream();
        return is;
    }

    public ImageInfoReq convertToOss(String thirdUrl, String channel, PhotoTypeEnum photoTypeEnum) {
        if (StringUtils.isEmpty(thirdUrl)) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "图片不能为空");
        }

        InputStream is = null;
        try {
            is = downThirdFile(thirdUrl);

            String fileName = UUID.randomUUID().toString();
            String folderName = "channelcore/" + channel + photoTypeEnum.getPath();
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, is, Mimetypes.MIMETYPE_OCTET_STREAM);

            return ImageInfoReq.builder()
                    .bucketName(bucketName)
                    .fileName(fileName)
                    .filePath(folderName)
                    .build();
        } catch (Exception e) {
            log.error("upload file to aliOSS fail", e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream
     * @param channel
     * @param fileName
     * @param photoTypeEnum
     * @return
     */
    public ImageInfoReq uploadFile(InputStream inputStream, String channel, String fileName, PhotoTypeEnum photoTypeEnum) {

        try {
            String folderName = "channelcore/" + channel + photoTypeEnum.getPath();
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            return ImageInfoReq.builder()
                    .bucketName(bucketName)
                    .fileName(fileName)
                    .filePath(folderName)
                    .build();
        } catch (Exception e) {
            log.error("upload file to aliOSS fail", e);
            throw new RuntimeException("上传授信图片到OSS异常", e);
        } finally {
            IOUtils.close(inputStream);
        }
    }

    /**
     * 上传文件
     *
     * @param inputStream
     * @param channel
     * @param fileName
     * @return
     */
    public ImageInfoReq uploadTransferFile(InputStream inputStream, String channel, String fileName, String transferPath) {

        try {
            String folderName = "channelcore/" + channel + transferPath;
            //上传文件
            ossService.uploadFile(bucketName, folderName, fileName, inputStream, Mimetypes.MIMETYPE_OCTET_STREAM);
            return ImageInfoReq.builder()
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

    /*
     * 从oss下载文件
     * */
    public InputStream downOssFile(ImageInfoReq imageInfoReq) throws IOException {
        return ossService.downloadFile(imageInfoReq.getBucketName(), imageInfoReq.getFilePath(), imageInfoReq.getFileName());
    }
    
    /**
     * <strong> 下载OSS图片文件 </strong>
     * 注意：读取的一定是图片，且存在OSS桶的是base64字符串
     * @param buckName 为空的话用默认桶
     * @param filePath
     * @param fileName
     * @return 
     */
    public String downloanOssImgFileToBase64(String buckName , String filePath , String fileName) {
    	InputStream inputS = ossService.downloadFile(StringUtils.defaultString(buckName, bucketName), 
    			filePath, fileName);
    	try {
			return new String(org.apache.commons.codec.binary.Base64.encodeBase64(org.apache.commons.io.IOUtils.toByteArray(inputS)));
		} catch (Exception e) {
			log.error("downloan Oss fail", e);
			return null;
		} finally {
            IOUtils.close(inputS);
        }
    }
}
