package cn.caijiajia.channelcore.difference.zhongan.service;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ZhonganUserImageService {

    @Autowired
    private ZhongAnResourceService zhongAnResourceService;


    public Map<String, ImageInfoReq> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl) {
        List<ZhonganImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(ZhonganImageRequest.build("faceReconImageId", facePhotoId, PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(ZhonganImageRequest.build("certFrontImageId", idCardFrontId, PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(ZhonganImageRequest.build("certBackImageId", idCardBackUrl, PhotoTypeEnum.IDCARDPHOTO));
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        imgUrls.forEach(img -> {
                try {
                    ImageInfoReq infoReq = this.conventPhoto( img.getImgId(), img.getPhotoTypeEnum());
                    images.put(img.getImgKey(), infoReq == null ? new ImageInfoReq() : infoReq);
                } catch (Exception e) {
                    log.error("转换众安图片异常.", e);
                }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(),"众安下载用户照片异常");
        }
        return images;
    }


    private ImageInfoReq conventPhoto( String imgId, PhotoTypeEnum photoTypeEnum) {
        //下载(图片)文件
        ImageInfoReq imageInfoReq = zhongAnResourceService.conventPhoto(imgId,photoTypeEnum);
        if(imageInfoReq==null){
            log.error("众安下载图片内容为空.");
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
        return imageInfoReq;
    }


}
