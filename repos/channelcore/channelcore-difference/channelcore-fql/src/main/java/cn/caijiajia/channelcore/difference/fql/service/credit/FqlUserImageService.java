package cn.caijiajia.channelcore.difference.fql.service.credit;

import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 文件下载
 */
@Service
@Slf4j
public class FqlUserImageService {

    @Autowired
    private FileService fileService;
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private ConfigsUtil configsUtil;

    /**
     * 人脸
     */
    private static final String FACE_RECON_IMAGE_ID = "faceReconImageId";
    /**
     * 身份证正面
     */
    private static final String CERT_FRONT_IMAGE_ID = "certFrontImageId";
    /**
     * 身份证反面
     */
    private static final String CERT_BACK_IMAGE_ID = "certBackImageId";


    public List<ImgInfoResp> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl,
                                           String uid, String channel) {
        List<FqlImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(FqlImageRequest.builder().imgKey(FACE_RECON_IMAGE_ID).url(facePhotoId).photoTypeEnum(PhotoTypeEnum.FACEPHOTO).build());
        imgUrls.add(FqlImageRequest.builder().imgKey(CERT_FRONT_IMAGE_ID).url(idCardFrontId).photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).build());
        imgUrls.add(FqlImageRequest.builder().imgKey(CERT_BACK_IMAGE_ID).url(idCardBackUrl).photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).build());
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        imgUrls.forEach(img -> {
            try {
                String imgKey = img.getImgKey();

                ImageInfoReq infoReq = this.conventPhoto(img.getUrl());
                images.put(img.getImgKey(), infoReq);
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
                log.error("转换图片异常.", e);
            }
        });
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }

        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }


    private ImageInfoReq conventPhoto(String imgId) {
        InputStream is = null;
        ImageInfoReq imageInfoReq = null;

        try {
            // 下载文件
            is = fileService.downThirdFile(imgId);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
        } catch (Exception e) {
            log.error(StrUtil.format("分期乐图片无法下载 url:{}", imgId), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
        return imageInfoReq;
    }
}
