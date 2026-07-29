package cn.caijiajia.channelcore.difference.tcfq.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.constants.TcfqCommonConstant;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqDownImgRequest;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqDownImgResponse;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqImageRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 甜橙分期图片下载-老流程
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class TcfqUserImageService {

    /**
     * 人脸识别图片
     */
    private static final String FACE_RECON_IMAGE_ID = "faceReconImageId";
    /**
     * 身份证正面照片
     */
    private static final String CERT_FRONT_IMAGE_ID = "certFrontImageId";
    /**
     * 身份证背面照片
     */
    private static final String CERT_BACK_IMAGE_ID = "certBackImageId";
    /**
     * 文件下载code
     */
    private static final String ACTIVITY_CODE = "010023";

    @Resource
    private CommonService commonService;
    @Autowired
    private FileService fileService;

    public Map<String, ImageInfoReq> getUserImages(String facePhotoId, String idCardFrontId, String idCardBackUrl) {
        List<TcfqImageRequest> imgUrls = Lists.newArrayList();
        imgUrls.add(TcfqImageRequest.build(FACE_RECON_IMAGE_ID, facePhotoId, PhotoTypeEnum.FACEPHOTO));
        imgUrls.add(TcfqImageRequest.build(CERT_FRONT_IMAGE_ID, idCardFrontId, PhotoTypeEnum.IDCARDPHOTO));
        imgUrls.add(TcfqImageRequest.build(CERT_BACK_IMAGE_ID, idCardBackUrl, PhotoTypeEnum.IDCARDPHOTO));
        String channel = SystemConstant.TCFQ_ROUTENAME;
        Map<String, ImageInfoReq> images = Maps.newConcurrentMap();
        imgUrls.forEach(img -> {
            try {
                ImageInfoReq infoReq = conventPhoto(img.getImgKey(), img.getImgId(), channel, img.getPhotoTypeEnum());
                images.put(img.getImgKey(), infoReq == null ? new ImageInfoReq() : infoReq);
            } catch (Exception e) {
                log.error("转甜橙分期图片异常.", e);
            }
        });

        if (images.size() != imgUrls.size()) {
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "甜橙分期下载用户照片异常");
        }
        return images;
    }


    private ImageInfoReq conventPhoto(String imgKey, String imgId, String channel, PhotoTypeEnum photoTypeEnum) {
        ByteArrayInputStream byteArray_is = null;
        try {
            Map<String, String> header = Maps.newHashMap();
            header.put("businessType", "01");
            header.put("Content-Type", "application/json;charset=UTF-8");
            TcfqDownImgRequest imgRequest = new TcfqDownImgRequest();
            imgRequest.setFileId(imgId);
            HttpReqContextLocal.creation();
            HttpReqContextLocal.getArgs().put(TcfqCommonConstant.ACTIVITY_CODE, ACTIVITY_CODE);
            //下载文件
            TcfqDownImgResponse response = commonService.egressPost(channel, "downloadImgUri", imgRequest, header, TcfqDownImgResponse.class);
            if (response == null
                    || !response.success()
                    || StringUtils.isBlank(response.getFileContent())) {
                log.error("甜橙分期下载图片内容为空.");
                throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
            }
            final String fileContent = response.getFileContent();
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] bytes = decoder.decode(fileContent);
            byteArray_is = new ByteArrayInputStream(bytes);
            //上传文件
            String fileName = UUID.randomUUID().toString();
            return fileService.uploadFile(byteArray_is, channel, fileName, photoTypeEnum);
        } catch (Exception e) {
            log.error("下载文件上传到oss失败..imageKey:" + imgKey + ";imgId:" + imgId, e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(byteArray_is);
        }
    }


}
