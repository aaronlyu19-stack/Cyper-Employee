package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditApplyRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdDownImgRequest;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * ppd文件下载
 * @author wangtaotao
 */
@Service
@Slf4j
public class PpdUserImageService {

    /**
     * 活体检测图片
     */
    private static final String PHOTO_FACE = "mouth";
    /**
     * 身份证正面照
     */
    private static final String ID_CARD_FRONT = "idCardFront";
    /**
     * 身份证反面照
     */
    private static final String ID_CARD_BACK = "idCardBack";

    @Resource
    private CommonService commonService;
    @Autowired
    private ImageDataService imageDataService;

    /**
     * 获取图片
     * @param photoAssay
     * @param orderNo
     * @param idCardFrontUrl
     * @param idCardBackUrl
     * @return
     */
    public void getUserImages(PPdCreditApplyRequest.PhotoAssayBean  photoAssay, String orderNo, String idCardFrontUrl, String idCardBackUrl, String uid){
        List<PPdImageRequest> imgUrls= Lists.newArrayList();
        //拍拍贷只传递一张活体人脸照片
        imgUrls.add(PPdImageRequest.build(PHOTO_FACE,photoAssay.getMouthFile(),orderNo,PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(PPdImageRequest.build(ID_CARD_FRONT,idCardFrontUrl,orderNo,PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(PPdImageRequest.build(ID_CARD_BACK,idCardBackUrl,orderNo,PhotoTypeEnum.IDCARDPHOTO));
        String channel= HttpReqContextLocal.getChannel();

        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        Map<String,ImageInfoReq> images= Maps.newConcurrentMap();
        imgUrls.forEach(img-> {
            try {
                ImageInfoReq infoReq = conventPhoto(orderNo, img.getImgUrl(), channel, img.getPhotoTypeEnum());
                if (PHOTO_FACE.equals(img.getImgKey())) {
                    faceImages.put(ImageTypeEnum.FACE01.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE02.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE03.name(), infoReq.getImgBase64());
                    faceImages.put(ImageTypeEnum.FACE04.name(), infoReq.getImgBase64());
                }
                if (ID_CARD_FRONT.equals(img.getImgKey())) {
                    idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), infoReq.getImgBase64());
                }
                if (ID_CARD_BACK.equals(img.getImgKey())) {
                    idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), infoReq.getImgBase64());
                }
                images.put(img.getImgKey(), infoReq == null ? new ImageInfoReq() : infoReq);
            } catch (Exception e) {
                log.error("转换拍拍贷图片异常.", e);
            }
        });

        if(images.size()!=imgUrls.size()){
            throw new ServiceException("下载用户照片异常");
        }
        log.info("调用影像件服务...");
        imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }

    /**
     * 图片下载并转为base64
     * @param orderNo
     * @param photoKey
     * @param channel
     * @param photoTypeEnum
     * @return
     */
    private ImageInfoReq conventPhoto(String orderNo ,String photoKey, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is =null;
        try {
            Map<String,String> header=Maps.newHashMap();
            PPdDownImgRequest imgRequest=new PPdDownImgRequest();
            imgRequest.setOrderNo(orderNo);
            String fileName= UUID.randomUUID().toString();
            imgRequest.setFileName(photoKey);
            //下载文件
            feign.Response response=commonService.egressPostDownload(channel,"downloadImgUri",header,imgRequest);
            if(response==null || response.body()==null){
                log.error("PPD下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            feign.Response.Body body = response.body();
            is = body.asInputStream();
            final String imgBase64 = org.apache.commons.io.IOUtils.toString(is, StandardCharsets.UTF_8);
            return ImageInfoReq.builder()
                    .fileName(fileName)
                    .imgBase64(imgBase64)
                    .build();
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..photoKey:"+photoKey+";orderNo:"+orderNo , e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }finally {
            IOUtils.close(is);
        }
    }
}
