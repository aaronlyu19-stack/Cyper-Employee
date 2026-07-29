package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfDownImgRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 翼支付图片下载-新流程
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class YzfUserImageNewService {

    /**
     * 人脸识别图片
     */
    private static final String FACE_RECON_IMAGE_ID = "faceReconImageId";
    /**
     * 身份证正面照片
     */
    private static final String CERT_FRONT_IMAGE_ID = "certFrontImageId";
    /**
     * 身份证背面照片
     */
    private static final String CERT_BACK_IMAGE_ID = "certBackImageId";

    @Autowired
    private ImageDataService imageDataService;

    @Resource
    private CommonService commonService;

    /**
     * 根据用户提供的照片ID和用户ID获取用户的相关图片信息
     * 此方法主要负责从多个来源收集用户的图像信息，包括面部照片和身份证正反面照片，并将其处理为所需的格式
     *
     * @param facePhotoId 人脸照片ID
     * @param idCardFrontId 身份证正面照片ID
     * @param idCardBackId 身份证背面照片ID
     * @param uid 用户ID
     * @param channel 渠道信息，用于区分不同的服务渠道
     * @return 返回一个包含用户图像信息的列表如果无法获取或处理图像信息，则抛出服务异常
     *
     * 此方法首先创建了一个包含所有图像请求的列表，然后遍历每个图像请求，将其转换为所需的格式
     * 它特别处理了人脸照片和身份证照片，将它们分别存储在不同的映射中
     * 如果在处理图像时遇到任何错误，它将记录错误信息
     * 最后，如果处理的图像数量与预期不符，它将抛出服务异常，否则将处理过的图像信息返回给调用者
     */
    public List<ImgInfoResp> getUserImages(String facePhotoId, String idCardFrontId,
                                           String idCardBackId, String uid,String channel) {
        List<YzfImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(YzfImageRequest.build(FACE_RECON_IMAGE_ID, facePhotoId, PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(YzfImageRequest.build(CERT_FRONT_IMAGE_ID, idCardFrontId, PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(YzfImageRequest.build(CERT_BACK_IMAGE_ID, idCardBackId, PhotoTypeEnum.IDCARDPHOTO));
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        imgUrls.forEach(img -> {
            try {
                String imgKey = img.getImgKey();
                ImageInfoReq infoReq = conventPhoto(imgKey, img.getImgId(), channel, img.getPhotoTypeEnum());
                images.put(imgKey, infoReq);
                // 人脸
                if (FACE_RECON_IMAGE_ID.equals(imgKey)) {
                    faceImages.put(ImageTypeEnum.FACE01.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE02.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE03.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE04.name(), infoReq.getImgBase64());
                }
                // 身份证正面
                if (CERT_FRONT_IMAGE_ID.equals(imgKey)) {
                    idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), infoReq.getImgBase64());
                }
                // 身份证反面
                if (CERT_BACK_IMAGE_ID.equals(imgKey)) {
                    idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), infoReq.getImgBase64());
                }
            } catch (Exception e) {
                log.error("转TCJR图片异常.", e);
            }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "TCJR下载用户照片异常");
        }
        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }

    private ImageInfoReq conventPhoto(String imgKey, String imgId, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        ByteArrayInputStream byteArrayIs = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            header.put("businessType", "01");
            header.put("Content-Type", "application/json;charset=UTF-8");
            YzfDownImgRequest imgRequest = new YzfDownImgRequest();
            if ("faceReconImageId".equals(imgKey)) {
                imgRequest.setFaceReconImageId(imgId);
            }
            if ("certFrontImageId".equals(imgKey)) {
                imgRequest.setCertFrontImageId(imgId);
            }
            if ("certBackImageId".equals(imgKey)) {
                imgRequest.setCertBackImageId(imgId);
            }
            //下载文件
            Response response = commonService.egressPostDownload(channel, "downloadImgUri", header, imgRequest);
            if(response==null || response.body()==null){
                log.error("YZF下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            Response.Body body = response.body();
            is = body.asInputStream();
            String baseimg = org.apache.commons.io.IOUtils.toString(is, StandardCharsets.UTF_8);
            log.info("下载图片长度为：{}",baseimg.length());
            JSONObject jsonObject = JSONObject.parseObject(baseimg);
            JSONObject message = jsonObject.getJSONObject("result").getJSONObject("message");
            Set<String> keys = message.keySet();
            Iterator<String> iterator = keys.iterator();
            byte[] img = Base64.decodeBase64(message.getString(iterator.next()));
            byteArrayIs = new ByteArrayInputStream(img);
            //上传文件
            String imgBase64 = Base64Utils.inputStream2Base64(byteArrayIs);
            ImageInfoReq imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
            return imageInfoReq;
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..imageKey:" + imgKey + ";imgId:" + imgId, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArrayIs);
        }
    }
}
