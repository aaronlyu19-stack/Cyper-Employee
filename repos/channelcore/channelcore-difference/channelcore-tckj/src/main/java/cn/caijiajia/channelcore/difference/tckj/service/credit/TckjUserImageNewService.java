package cn.caijiajia.channelcore.difference.tckj.service.credit;

/**
 * @description:
 * @author: xiajiyun
 * @createDate: 2023-04-26 7:18 下午
 */

import cn.caijiajia.channelcore.difference.tckj.constants.credit.ImgTypeEnum;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 58同城文件下载-新逻辑
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class TckjUserImageNewService {

    @Autowired
    private TckjResourceNewService tckjResourceNewService;
    @Autowired
    private ImageDataService imageDataService;


    public List<ImgInfoResp> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl,
                                           String channel, String uid) {
        List<TckjImageRequest> imgUrls = Lists.newArrayList();
        // 人脸
        imgUrls.add(TckjImageRequest.builder().imgKey("faceReconImageId").url(facePhotoId)
                .photoTypeEnum(PhotoTypeEnum.FACEPHOTO).imgTypeEnum(ImgTypeEnum.FACE).build());
        // 身份正面
        imgUrls.add(TckjImageRequest.builder().imgKey("certFrontImageId").url(idCardFrontId)
                .photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).imgTypeEnum(ImgTypeEnum.ID_CARD_FRONT).build());
        // 身份反面
        imgUrls.add(TckjImageRequest.builder().imgKey("certBackImageId").url(idCardBackUrl)
                .photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).imgTypeEnum(ImgTypeEnum.ID_CARD_BACK).build());
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        imgUrls.forEach(img -> {
            try {
                ImageInfoReq infoReq = this.conventPhoto(img.getUrl());
                images.put(img.getImgKey(), infoReq);

                ImgTypeEnum imgTypeEnum = img.getImgTypeEnum();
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
            } catch (Exception e) {
                log.error("转换58图片异常.", e);
            }
        });
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "58同城下载用户照片异常");
        }
        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }


    private ImageInfoReq conventPhoto(String imgId) {
        //下载(图片)文件
        ImageInfoReq imageInfoReq = tckjResourceNewService.conventPhoto(imgId);
        if (imageInfoReq == null) {
            log.error("58下载图片内容为空.");
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
        return imageInfoReq;
    }

}
