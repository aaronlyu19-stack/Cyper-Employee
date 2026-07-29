package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongDownImgRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongImageRequest;
import cn.caijiajia.channelcore.difference.bairong.enums.ImgTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.req.CheckPhotoValidReq;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 图片处理-新流程
 */
@Service
@Slf4j
public class BairongUserImageNewService {

    @Resource
    private CommonService commonService;
    @Autowired
    private FileService fileService;
    @Autowired
    private ImageDataService imageDataService;

    //获取图片
    public List<ImgInfoResp> getUserImages(Integer applyId, String uid) {
        List<BairongImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(BairongImageRequest.build(applyId, ImgTypeEnum.FACE.getValue(), PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(BairongImageRequest.build(applyId, ImgTypeEnum.ID_CARD_FRONT.getValue(), PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(BairongImageRequest.build(applyId, ImgTypeEnum.ID_CARD_BACK.getValue(), PhotoTypeEnum.IDCARDPHOTO));
        String channel = StringUtils.defaultString(HttpReqContextLocal.getChannel(), BairongSystemConstant.RouteName_Code);
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        imgUrls.forEach(img -> {
            try {
                ImageInfoReq infoReq = conventPhoto(img.getApplyId(), img.getType(), channel);
                images.put(img.getType(), infoReq);

                ImgTypeEnum imgTypeEnum = ImgTypeEnum.resolve(img.getType());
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
                log.error("转换百融图片异常.", e);
            }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }

        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }


    private ImageInfoReq conventPhoto(Integer applyId, String type, String channel) {
        InputStream is = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            BairongDownImgRequest imgRequest = new BairongDownImgRequest();
            imgRequest.setApplyId(applyId);
            imgRequest.setType(type);

            //下载文件
            feign.Response response = commonService.egressPostDownload(channel, "downloadImgUri", header, imgRequest);
            if (response == null || response.body() == null) {
                log.error("BRYC下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            feign.Response.Body body = response.body();
            is = body.asInputStream();
            String baseimg = org.apache.commons.io.IOUtils.toString(is, "UTF-8");
            log.info("下载图片长度为：{}", baseimg.length());
            JSONObject jsonObject = JSONObject.parseObject(baseimg);
            JSONObject message = JSONObject.parseObject(jsonObject.getString("data"));
            Set<String> keys = message.keySet();
            Iterator<String> iterator = keys.iterator();
            String base64 = message.getString(iterator.next());

            // 文件校验
            CheckPhotoValidReq checkPhotoValidReq = new CheckPhotoValidReq();
            checkPhotoValidReq.setBase64(base64);
            final Boolean checkPhotoValid = imageDataService.checkPhotoValid(checkPhotoValidReq);
            if (!checkPhotoValid) {
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO.getCode(), "image check error");
            }

            ImageInfoReq imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(base64);
            return imageInfoReq;
        } catch (Exception e) {
            log.error("下载文件失败..applyId:" + applyId + ";type:" + type, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }
}
