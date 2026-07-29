package cn.caijiajia.channelcore.difference.aqy.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.constants.credit.ImgTypeEnum;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.AqyPicQueryReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 文件下载-新流程
 *
 * @author wangtaotao
 */
@Service
@Slf4j
public class AqyUserImageNewService {

    @Resource
    private CommonService commonService;
    @Autowired
    private ImageDataService imageDataService;

    /**
     * 图片处理
     * 1。先调用渠道方借口获取图片base64
     * 2。再上传文件oss
     */
    public List<ImgInfoResp> getUserImages(String userId, String idCardFront, String idCardBack, String facePhoto,
                                           String uid) {
        if (StringUtils.isAnyBlank(idCardFront, idCardBack, facePhoto)) {
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_INFO_MISS.getCode(), "照片缺失");
        }
        // 人脸
        Map<String, String> faceImages = Maps.newHashMap();
        // 身份证正反面
        Map<String, String> idCardImages = Maps.newHashMap();
        // 身份证-正面照片获取base64
        if (StringUtils.isNotBlank(idCardFront)) {
            // 获取base64
            String imgBase64 = getImgBase64(idCardFront, ImgTypeEnum.ID_FRONT, userId);
            idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), imgBase64);
        }
        // 身份证-反面照片
        if (StringUtils.isNotBlank(idCardBack)) {
            // 获取base64
            String imgBase64 = getImgBase64(idCardBack, ImgTypeEnum.ID_BACK, userId);
            idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), imgBase64);
        }
        // 人脸识别-照片
        if (StringUtils.isNotBlank(facePhoto)) {
            // 获取base64
            String imgBase64 = getImgBase64(facePhoto, ImgTypeEnum.FACE, userId);
            faceImages.put(ImageTypeEnum.FACE01.name(), imgBase64);
            faceImages.put(ImageTypeEnum.FACE02.name(), imgBase64);
            faceImages.put(ImageTypeEnum.FACE03.name(), imgBase64);
            faceImages.put(ImageTypeEnum.FACE04.name(), imgBase64);
        }
        log.info("调用影像件服务...");
        return imageDataService.saveBatchImg(uid, SystemConstant.AQY_ROUTENAME, faceImages, idCardImages);
    }


    private String getImgBase64(String url, ImgTypeEnum imgTypeEnum, String userId) {
        AqyPicQueryReq idCardFrontReq = buildAqyPicQueryReq(url, imgTypeEnum, userId);
        // 调用渠道方获取base64
        JSONObject idCardFrontBase64 = commonService.egressPost(SystemConstant.AQY_ROUTENAME,
                "downloadImgUri", idCardFrontReq, null, JSONObject.class);
        if (Objects.isNull(idCardFrontBase64) || StringUtils.isBlank(idCardFrontBase64.getString("base64Data"))) {
            log.warn("爱奇艺，照片获取base64，返回为空， userId = {}", userId);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        }
        return idCardFrontBase64.getString("base64Data");
    }

    private AqyPicQueryReq buildAqyPicQueryReq(String url, ImgTypeEnum imgTypeEnum, String userId) {
        AqyPicQueryReq aqyPicQueryReq = new AqyPicQueryReq();
        aqyPicQueryReq.setUrl(url);
        aqyPicQueryReq.setType(imgTypeEnum.getValue());
        aqyPicQueryReq.setUserId(userId);
        return aqyPicQueryReq;
    }


}
