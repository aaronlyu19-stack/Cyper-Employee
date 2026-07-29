package cn.caijiajia.channelcore.difference.liantong.service;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class LiantongUserImageService {

    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private CommonService commonService;
    @Autowired
    private FileService fileService;
    @Resource
    private IFileTransferService fileTransferService;

    //获取图片
    public Map<String, ImageInfoReq> getUserImages(String cuid, String channel) {
        List<UserApplyFile> userApplyFiles = fileTransferService.findByCuidAndChannel(cuid, channel);
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        userApplyFiles.forEach(img -> {
                try {
                    ImageInfoReq infoReq = conventPhoto(img, channel);
                    images.put(JSONObject.parseObject(img.getExtInfo()).getString("fileName"), infoReq == null ? new ImageInfoReq() : infoReq);
                } catch (Exception e) {
                    log.error("转换联通图片异常.", e);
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
