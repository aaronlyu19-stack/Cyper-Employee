package cn.caijiajia.channelcore.difference.skzx.service.credit;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.FileTypeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 360数科智信文件下载-老流程
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class SkzxUserImageService {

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
                log.error("转换360数科智信图片异常.", e);
            }
        });
        return images;
    }

    public Map<String, String> getUserImagesForOcr(String applyNo, String channel) {
        List<UserApplyFile> userApplyFiles = fileTransferService.findBySerialAndChannel(applyNo, channel);
        Map<String, String> images = Maps.newConcurrentMap();
        userApplyFiles.stream()
                .filter(img -> FileTypeEnum.idCardBack.name().equals(img.getType())
                        || FileTypeEnum.idCardFront.name().equals(img.getType()))
                .forEach(img -> {
                    try {
                        String base64Context = this.conventPhotoForOcr(img);
                        PreconditionUtil.checkArgument(StringUtils.isNotBlank(base64Context), () -> new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "img Illegal"));
                        images.put(img.getType(), base64Context);
                    } catch (Exception e) {
                        log.error("转换360数科智信图片异常.", e);
                    }
                });
        return images;
    }


    private ImageInfoReq conventPhoto(UserApplyFile userApplyFile, String channel) {
        InputStream is = null;
        try {
            final String fileType = userApplyFile.getType();
            PhotoTypeEnum photoTypeEnum = convertToPhotoType(fileType);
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

    private String conventPhotoForOcr(UserApplyFile userApplyFile) {
        InputStream is = null;
        try {
            //获取ocr和人脸的文件下载并上传
            ImageInfoReq imgInfo = JSONObject.parseObject(userApplyFile.getExtInfo(), ImageInfoReq.class);
            is = fileService.downOssFile(imgInfo);
            // 转换base64
            return this.getBase64FromInputStream(is);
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

    /**
     * 将图片文件转化为字节数组字符串，并对其进行Base64编码处理
     *
     * @param in
     * @return
     */
    private String getBase64FromInputStream(InputStream in) {
        byte[] data;
        ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
        try {
            byte[] buff = new byte[100];
            int rc;
            while ((rc = in.read(buff, 0, 100)) > 0) {
                swapStream.write(buff, 0, rc);
            }
            data = swapStream.toByteArray();
            return new String(Base64.encodeBase64(data));
        } catch (Exception e) {
            log.error("Base64编码处理", e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.closeQuietly(swapStream);
        }
    }

}
