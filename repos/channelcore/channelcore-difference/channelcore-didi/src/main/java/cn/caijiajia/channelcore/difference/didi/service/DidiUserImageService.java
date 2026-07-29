package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.channelcore.difference.didi.config.DidiFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.utilities.ftp.FtpSupport;
import cn.caijiajia.channelcore.utilities.ftp.SftpCommons;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class DidiUserImageService {

    @Autowired
    private FileService fileService;
    @Autowired
    private DidiFilePushPropertiesConfig didiFilePushPropertiesConfig;

    //获取图片
    public Map<String, ImageInfoReq> getUserImages(String applyId, String sftpDir) {
        List<DidiImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(DidiImageRequest.build(applyId, "03", PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(DidiImageRequest.build(applyId, "01", PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(DidiImageRequest.build(applyId, "02", PhotoTypeEnum.IDCARDPHOTO));
        String channel = HttpReqContextLocal.getChannel();
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        FtpSupport ftpSupport = new SftpCommons();
        try {
            ////// SFTP 连接 ..
            ftpSupport.connect(didiFilePushPropertiesConfig.getServiceIp(), didiFilePushPropertiesConfig.getServicePort(),
                    didiFilePushPropertiesConfig.getUser(), didiFilePushPropertiesConfig.getPws());
            log.info("DDJR打开sftp成功！");
            imgUrls.forEach(img -> {
                ImageInfoReq infoReq = conventPhoto(ftpSupport, sftpDir, img.getApplyId(), img.getType(), channel, img.getPhotoTypeEnum());
                images.put(img.getType(), infoReq == null ? new ImageInfoReq() : infoReq);
            });
        } catch (Exception e) {
            log.error("转换滴滴图片异常.", e);
        }finally {
            ftpSupport.disconnect();
        }
        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
        return images;
    }

    private ImageInfoReq conventPhoto(FtpSupport ftpSupport, String sftpDir, String applyId, String type, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        InputStream byteArray_is = null;
        try {
            //下载文件
            String ftpPath = String.format("%s/10/%s_%s.png", sftpDir, applyId, type);
            byteArray_is = ftpSupport.get(ftpPath);
            //上传文件
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(byteArray_is, channel, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..applyId:" + applyId + ";type:" + type, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArray_is);
        }
    }
}
