package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.difference.jingdong.config.JingdongFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongImageRequest;
import cn.caijiajia.channelcore.difference.jingdong.web.filter.util.DesSecurityManager;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Base64;


/**
 * 用户照片处理-老流程
 */
@Service
@Slf4j
public class JingdongUserImageService {

    @Autowired
    private FileService fileService;
    @Autowired
    private JingdongFilePushPropertiesConfig jingdongFilePushPropertiesConfig;
    @Resource
    private Configs configs;
    private static final String UTF8 = "UTF-8";

    //获取图片
    public Map<String, ImageInfoReq> getUserImages(String userId, String applyDate, String channel) {
        List<JingdongImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(JingdongImageRequest.build(userId, applyDate, "3", PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(JingdongImageRequest.build(userId, applyDate, "1", PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(JingdongImageRequest.build(userId, applyDate, "2", PhotoTypeEnum.IDCARDPHOTO));
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ////// SFTP 连接 ..
            //私钥必须先获取绝对路径
            ClassPathResource resource =new ClassPathResource(jingdongFilePushPropertiesConfig.getPrivateKeyFile());
            InputStream inputStream=resource.getInputStream();
            File tempFile=File.createTempFile("id_rsa_crplv2_huanbei",".tmp");
            try{
                FileUtils.copyInputStreamToFile(inputStream,tempFile);
            }finally {
                IOUtils.close(inputStream);
            }
            ftpSupport.connectUsePrivateKey(jingdongFilePushPropertiesConfig.getServiceIp(), jingdongFilePushPropertiesConfig.getServicePort(),
                    jingdongFilePushPropertiesConfig.getUser(), tempFile.getAbsolutePath());
            log.info("JDJQ打开sftp成功！");
            imgUrls.forEach(img -> {
                ImageInfoReq infoReq = conventPhoto(ftpSupport, img.getUserId(), img.getApplyDate(), img.getType(), channel, img.getPhotoTypeEnum());
                images.put(img.getType(), infoReq == null ? new ImageInfoReq() : infoReq);
            });
        } catch (Exception e) {
            log.error("转换京东图片异常.", e);
        } finally {
            ftpSupport.disconnect();
        }
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
        return images;
    }

    private ImageInfoReq conventPhoto(FtpSupport ftpSupport, String userId, String applyDate, String type, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        InputStream byteArray_is = null;
        try {
            JSONObject channelParams = configs.getChannelParams().get(channel);
            //下载文件
            String ftpPath = String.format("/upload/%s/%s/ocr/%s/%s.txt", channelParams.getString("appId").toLowerCase(), applyDate, userId, type);
            byteArray_is = ftpSupport.get(ftpPath);
            //对于下载的文本进行des解密
            byte[] bytes = org.apache.commons.io.IOUtils.toByteArray(byteArray_is);
            //加密文本
            String txt = new String(bytes, UTF8);
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] buf = decoder.decode(txt);
            byte[] bt = DesSecurityManager.decrypt(buf, DesSecurityManager.format(channelParams.getString("desKey")));
            InputStream input = new ByteArrayInputStream(bt);
            //上传文件
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(input, channel, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..userId:" + userId + ";type:" + type, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArray_is);
        }
    }
}
