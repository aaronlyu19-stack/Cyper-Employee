package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.difference.jingdong.config.JingdongFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongImageRequest;
import cn.caijiajia.channelcore.difference.jingdong.enums.ImgTypeEnum;
import cn.caijiajia.channelcore.difference.jingdong.web.filter.util.DesSecurityManager;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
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
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * 用户照片处理-新流程
 */
@Service
@Slf4j
public class JingdongUserImageNewService {

    @Autowired
    private FileService fileService;
    @Autowired
    private JingdongFilePushPropertiesConfig jingdongFilePushPropertiesConfig;
    @Resource
    private Configs configs;
    @Autowired
    private ImageDataService imageDataService;

    private static final String UTF8 = "UTF-8";

    //获取图片
    public List<ImgInfoResp> getUserImages(String userId, String applyDate, String channel, String uid, SceneCodeEnum sceneCode) {
        List<JingdongImageRequest> imgUrls = Lists.newArrayList();
        //借款环节没有活体图片
        if(!SceneCodeEnum.LOAN_STEP.equals(sceneCode)){
            imgUrls.add(JingdongImageRequest.build(userId, applyDate, ImgTypeEnum.FACE.getValue(), PhotoTypeEnum.FACEPHOTO));
        }
        imgUrls.add(JingdongImageRequest.build(userId, applyDate, ImgTypeEnum.ID_CARD_FRONT.getValue(), PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(JingdongImageRequest.build(userId, applyDate, ImgTypeEnum.ID_CARD_BACK.getValue(), PhotoTypeEnum.IDCARDPHOTO));
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        FtpSupport ftpSupport = new SftpCommons();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        try {
            ////// SFTP 连接 ..
            //私钥必须先获取绝对路径
            ClassPathResource resource = new ClassPathResource(jingdongFilePushPropertiesConfig.getPrivateKeyFile());
            InputStream inputStream = resource.getInputStream();
            File tempFile = File.createTempFile("id_rsa_crplv2_huanbei", ".tmp");
            try {
                FileUtils.copyInputStreamToFile(inputStream, tempFile);
            } finally {
                IOUtils.close(inputStream);
            }
            ftpSupport.connectUsePrivateKey(jingdongFilePushPropertiesConfig.getServiceIp(), jingdongFilePushPropertiesConfig.getServicePort(),
                    jingdongFilePushPropertiesConfig.getUser(), tempFile.getAbsolutePath());
            log.info("JDJQ打开sftp成功！");
            imgUrls.forEach(img -> {
                String type = img.getType();
                ImgTypeEnum imgTypeEnum = ImgTypeEnum.resolve(type);
                ImageInfoReq infoReq = conventPhoto(ftpSupport, img.getUserId(), img.getApplyDate(),
                        type, channel);
                images.put(type, infoReq);
                // 人脸
                if (ImgTypeEnum.FACE.equals(imgTypeEnum)) {
                    faceImages.put(ImageTypeEnum.FACE01.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE02.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE03.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE04.name(), infoReq.getImgBase64());
                }
                // 身份证正面
                if (ImgTypeEnum.ID_CARD_FRONT.equals(imgTypeEnum)) {
                    idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), infoReq.getImgBase64());
                }
                // 身份证反面
                if (ImgTypeEnum.ID_CARD_BACK.equals(imgTypeEnum)) {
                    idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), infoReq.getImgBase64());
                }
            });
        } catch (Exception e) {
            log.error("转换京东图片异常.", e);
        } finally {
            ftpSupport.disconnect();
        }
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }

    private ImageInfoReq conventPhoto(FtpSupport ftpSupport, String userId, String applyDate,
                                      String type, String channel) {
        InputStream byteArrayIs = null;
        try {
            JSONObject channelParams = configs.getChannelParams().get(channel);
            //下载文件
            String ftpPath = String.format("/upload/%s/%s/ocr/%s/%s.txt", channelParams.getString("appId").toLowerCase(), applyDate, userId, type);
            byteArrayIs = ftpSupport.get(ftpPath);
            //对于下载的文本进行des解密
            byte[] bytes = org.apache.commons.io.IOUtils.toByteArray(byteArrayIs);
            //加密文本
            String txt = new String(bytes, UTF8);
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] buf = decoder.decode(txt);
            byte[] bt = DesSecurityManager.decrypt(buf, DesSecurityManager.format(channelParams.getString("desKey")));
            InputStream input = new ByteArrayInputStream(bt);

            String imgBase64 = Base64Utils.inputStream2Base64(input);
            ImageInfoReq imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
            return imageInfoReq;
        } catch (Exception e) {
            log.error("下载文件失败..userId:" + userId + ";type:" + type, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(byteArrayIs);
        }
    }
}
