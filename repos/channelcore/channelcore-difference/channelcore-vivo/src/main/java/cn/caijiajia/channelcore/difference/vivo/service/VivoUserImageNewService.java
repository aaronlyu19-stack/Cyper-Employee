package cn.caijiajia.channelcore.difference.vivo.service;


import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.difference.vivo.enums.ImgTypeEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户照片处理-新流程
 */
@Service
@Slf4j
public class VivoUserImageNewService {

    @Resource
    private IFileTransferService fileTransferService;
    @Autowired
    private FileService fileService;
    @Autowired
    private ImageDataService imageDataService;

    public List<ImgInfoResp> getUserImages(String applyNo, String channel, String uid) {
        List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(applyNo, channel);
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        userApplyFiles.forEach(img -> {
            try {
                ImageInfoReq infoReq = conventPhoto(img);
                images.put(img.getType(), infoReq);
                // 枚举转换
                ImgTypeEnum imgTypeEnum = convertToImgType(img.getType());
                if (Objects.nonNull(imgTypeEnum)) {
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
                }
            } catch (Exception e) {
                log.error("转换VIVO图片异常.", e);
            }
        });
        if (images.size() != userApplyFiles.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
    }

    private ImageInfoReq conventPhoto(UserApplyFile userApplyFile) {
        InputStream is = null;
        try {
            //获取ocr和人脸的文件下载
            ImageInfoReq imgInfo = JSONObject.parseObject(userApplyFile.getExtInfo(), ImageInfoReq.class);
            is = fileService.downOssFile(imgInfo);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            ImageInfoReq imageInfoReq = new ImageInfoReq();
            imageInfoReq.setImgBase64(imgBase64);
            return imageInfoReq;
        } catch (Exception e) {
            log.error("下载文件失败..imageAddress:" + userApplyFile.getAddress(), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.closeQuietly(is);
        }
    }


    private ImgTypeEnum convertToImgType(String type) {
        FileTypeEnum fileTypeEnum = FileTypeEnum.valueOf(type);
        switch (fileTypeEnum) {
            case idCardFront:
                return ImgTypeEnum.ID_CARD_FRONT;
            case idCardBack:
                return ImgTypeEnum.ID_CARD_BACK;
            case facePhoto:
                return ImgTypeEnum.FACE;
            default:
                log.info("fileTypeEnum is null");
                return null;
        }
    }


}
