package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfDownImgRequest;
import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

@Service
@Slf4j
public class YzfUserImageService {

    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Resource
    private CommonService commonService;

    @Autowired
    private FileService fileService;


    /**
     * 获取用户影像件
     * @param facePhotoId
     * @param idCardFrontId
     * @param idCardBackUrl
     * @return 影像件信息
     */
    public Map<String, ImageInfoReq> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl) {
        FlowNodeUtils.addChannelInfoTraceContext("TCJR");
        List<YzfImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(YzfImageRequest.build("faceReconImageId", facePhotoId, PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(YzfImageRequest.build("certFrontImageId", idCardFrontId, PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(YzfImageRequest.build("certBackImageId", idCardBackUrl, PhotoTypeEnum.IDCARDPHOTO));
        String channel = HttpReqContextLocal.getChannel();
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        imgUrls.forEach(img -> {
                try {
                    ImageInfoReq infoReq = conventPhoto(img.getImgKey(), img.getImgId(), channel, img.getPhotoTypeEnum());
                    images.put(img.getImgKey(), infoReq == null ? new ImageInfoReq() : infoReq);
                } catch (Exception e) {
                    log.error("转换翼支付图片异常.", e);
                }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(),"TCJR下载用户照片异常");
        }
        return images;
    }


    private ImageInfoReq conventPhoto(String imgKey, String imgId, String channel, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        ByteArrayInputStream byteArray_is = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            YzfDownImgRequest imgRequest = new YzfDownImgRequest();
            if ("faceReconImageId".equals(imgKey)) {
                imgRequest.setFaceReconImageId(imgId);
            }
            if ("certFrontImageId".equals(imgKey)) {
                imgRequest.setCertFrontImageId(imgId);
            }
            if ("certBackImageId".equals(imgKey)) {
                imgRequest.setCertBackImageId(imgId);
            }

            //下载文件
            feign.Response response = commonService.egressPostDownload(channel, "downloadImgUri", header, imgRequest);
            if(response==null || response.body()==null){
                log.error("YZF下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            feign.Response.Body body = response.body();
            is = body.asInputStream();
            String baseimg = org.apache.commons.io.IOUtils.toString(is, "UTF-8");
            log.info("下载图片长度为：{}",baseimg.length());
            JSONObject jsonObject = JSONObject.parseObject(baseimg);
            JSONObject message = jsonObject.getJSONObject("result").getJSONObject("message");
            Set<String> keys = message.keySet();
            Iterator<String> iterator = keys.iterator();
            byte[] img = org.apache.commons.codec.binary.Base64.decodeBase64(message.getString(iterator.next()));
            byteArray_is = new ByteArrayInputStream(img);
            //上传文件
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(byteArray_is, channel, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..imageKey:" + imgKey + ";imgId:" + imgId, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArray_is);
        }
    }


}
