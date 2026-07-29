package cn.caijiajia.channelcore.difference.vivo.service;


import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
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
import java.util.UUID;

/**
 * 用户照片处理-老流程
 */
@Service
@Slf4j
public class VivoUserImageService {

    @Resource
    private IFileTransferService fileTransferService;

    @Autowired
    private FileService fileService;

    public Map<String, ImageInfoReq> getUserImages(String applyNo, String channel) {
        List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(applyNo, channel);
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        userApplyFiles.forEach(img -> {
            try {
                ImageInfoReq infoReq = conventPhoto(img, channel);
                images.put(img.getType(), infoReq == null ? new ImageInfoReq() : infoReq);
            } catch (Exception e) {
                log.error("转换VIVO图片异常.", e);
            }
        });


        return images;
    }

    private ImageInfoReq conventPhoto(UserApplyFile userApplyFile, String channel) {
        InputStream is = null;
        try {
            PhotoTypeEnum photoTypeEnum = convertToPhotoType(userApplyFile.getType());
            if (photoTypeEnum != null) {
                //获取ocr和人脸的文件下载并上传
                ImageInfoReq imgInfo = JSONObject.parseObject(userApplyFile.getExtInfo(), ImageInfoReq.class);
                is = fileService.downOssFile(imgInfo);
                //上传文件
                String fileName = UUID.randomUUID().toString();
                return fileService.uploadFile(is, channel, fileName, photoTypeEnum);
            }
            return null;
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..imageAddress:" + userApplyFile.getAddress(), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.closeQuietly(is);
        }
    }

    private PhotoTypeEnum convertToPhotoType(String type) {
        FileTypeEnum fileTypeEnum = FileTypeEnum.valueOf(type);
        switch (fileTypeEnum) {
            case idCardFront:
                return PhotoTypeEnum.IDCARDPHOTO;
            case idCardBack:
                return PhotoTypeEnum.IDCARDPHOTO;
            case facePhoto:
                return PhotoTypeEnum.FACEPHOTO;
            default:
                return null;
        }
    }



}
