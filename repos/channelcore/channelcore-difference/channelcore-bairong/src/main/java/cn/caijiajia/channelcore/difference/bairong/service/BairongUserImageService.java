package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongDownImgRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

/**
 * 图片处理-老流程
 */
@Service
@Slf4j
public class BairongUserImageService {

    @Resource
    private CommonService commonService;
    @Autowired
    private FileService fileService;

    /**
     * 百融获取图片
     * @param applyId 申请编号
     * @return 图片信息
     */
    public Map<String, ImageInfoReq> getUserImages(Integer applyId) {
        List<BairongImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(BairongImageRequest.build(applyId, "3", PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(BairongImageRequest.build(applyId, "1", PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(BairongImageRequest.build(applyId, "2", PhotoTypeEnum.IDCARDPHOTO));
        String channel = HttpReqContextLocal.getChannel();
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        imgUrls.forEach(img -> {
            try {
                ImageInfoReq infoReq = conventPhoto(img.getApplyId(), img.getType(), channel, img.getPhotoTypeEnum());
                images.put(img.getType(), infoReq == null ? new ImageInfoReq() : infoReq);
            } catch (Exception e) {
                log.error("转换百融图片异常.", e);
            }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "下载用户照片异常");
        }
        return images;
    }

    private ImageInfoReq conventPhoto(Integer applyId, String type, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        ByteArrayInputStream byteArray_is = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            BairongDownImgRequest imgRequest = new BairongDownImgRequest();
            imgRequest.setApplyId(applyId);
            imgRequest.setType(type);

            //下载文件
            feign.Response response = commonService.egressPostDownload(channel, "downloadImgUri", header, imgRequest);
            if(response==null || response.body()==null){
                log.error("BRYC下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            feign.Response.Body body = response.body();
            is = body.asInputStream();
            String baseimg = org.apache.commons.io.IOUtils.toString(is, "UTF-8");
            log.info("下载图片长度为：{}",baseimg.length());
            JSONObject jsonObject = JSONObject.parseObject(baseimg);
            JSONObject message = JSONObject.parseObject(jsonObject.getString("data"));
            Set<String> keys = message.keySet();
            Iterator<String> iterator = keys.iterator();
            byte[] img = org.apache.commons.codec.binary.Base64.decodeBase64(message.getString(iterator.next()));
            byteArray_is = new ByteArrayInputStream(img);
            //上传文件
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(byteArray_is, channel, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..applyId:" + applyId + ";type:" + type, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArray_is);
            //清除
        }
    }
}
