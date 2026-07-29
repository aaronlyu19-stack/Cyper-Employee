package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.notify.credit.YqgCreditImgRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.IdentificationOcrService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 58同城授信前置
 *
 * @author wangtaotao
 */
@Slf4j
@Service
@Profile(value = {"prod", "pre"})
public class YqgCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private YqgResourceService resourceService;
    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private IdentificationOcrService identificationOcrService;


    @Override
    public String getCreditChannel() {
        return SystemConstant.YQG_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = applyRequest.getChannel();
        String uid = applyRequest.getUid();
        final String applyNo = applyRequest.getApplyNo();
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));

        // 人脸数据
        Map<String, String> faceImages = Maps.newHashMap();
        final Object facePhotoObj = JSONPath.read(originRequest, "$.data.living_info.image_best");
        PreconditionUtil.checkArgument(facePhotoObj != null, () -> new ParamCheckException("人脸照片不能为空"));
        final String facePhoto = String.valueOf(facePhotoObj);
        ImageInfoReq facePhotoImg = this.getImageInfoReq(applyNo, facePhoto);
        faceImages.put(ImageTypeEnum.FACE_PHOTO.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE01.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE02.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE03.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE04.name(), facePhotoImg.getImgBase64());

        // 身份证正面
        Map<String, String> idCardImages = Maps.newHashMap();
        final Object idCardFrontObj = JSONPath.read(originRequest, "$.data.id_info.front_image");
        PreconditionUtil.checkArgument(idCardFrontObj != null, () -> new ParamCheckException("身份证正面照片不能为空"));
        final String idCardFront = String.valueOf(idCardFrontObj);
        ImageInfoReq idCardFrontImg = this.getImageInfoReq(applyNo, idCardFront);
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        // 身份证反面
        final Object idCardBackObj = JSONPath.read(originRequest, "$.data.id_info.back_image");
        PreconditionUtil.checkArgument(idCardBackObj != null, () -> new ParamCheckException("身份证反面照片不能为空"));
        final String idCardBack = String.valueOf(idCardBackObj);
        ImageInfoReq idCardBackImg = this.getImageInfoReq(applyNo, idCardBack);
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());

        // 身份证OCR：1.识别后校验结果 2.校验失败，会抛出终止异常 3.校验成功，会补充身份证信息
        identificationOcrService.handleCreditIdentificationOcr(SystemConstant.YQG_ROUTENAME, applyRequest, idCardFrontImg, idCardBackImg);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
        log.info("转换用户图片 = {}", JSON.toJSONString(imgInfoResps));

        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

    private ImageInfoReq getImageInfoReq(String applyNo, String token) {
        final YqgCreditImgRequest creditImgRequest = YqgCreditImgRequest.builder()
                .creditNo(applyNo)
                .token(token)
                .build();
        return resourceService.conventPhoto(creditImgRequest);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("YqgCreditSubmitServiceImpl start");
    }


}
