package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjImageRequest;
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

/**
 * 58同城文件下载-老逻辑
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class TckjUserImageService {

    @Autowired
    private TckjResourceService tckjResourceService;


    public Map<String, ImageInfoReq> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl) {
        List<TckjImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(TckjImageRequest.builder().imgKey("faceReconImageId").url(facePhotoId).photoTypeEnum(PhotoTypeEnum.FACEPHOTO).build());
        imgUrls.add(TckjImageRequest.builder().imgKey("certFrontImageId").url(idCardFrontId).photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).build());
        imgUrls.add(TckjImageRequest.builder().imgKey("certBackImageId").url(idCardBackUrl).photoTypeEnum(PhotoTypeEnum.IDCARDPHOTO).build());
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        imgUrls.forEach(img -> {
            try {
                ImageInfoReq infoReq = this.conventPhoto(img.getUrl(), img.getPhotoTypeEnum());
                images.put(img.getImgKey(), infoReq);
            } catch (Exception e) {
                log.error("转换58图片异常.", e);
            }
        });
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "58同城下载用户照片异常");
        }
        return images;
    }


    private ImageInfoReq conventPhoto(String imgId, PhotoTypeEnum photoTypeEnum) {
        //下载(图片)文件
        ImageInfoReq imageInfoReq = tckjResourceService.conventPhoto(imgId, photoTypeEnum);
        if (imageInfoReq == null) {
            log.error("58下载图片内容为空.");
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
        return imageInfoReq;
    }


}
