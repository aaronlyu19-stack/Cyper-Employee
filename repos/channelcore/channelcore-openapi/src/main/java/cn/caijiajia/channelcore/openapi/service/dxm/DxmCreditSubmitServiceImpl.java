package cn.caijiajia.channelcore.openapi.service.dxm;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoRequest;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmImageInfoResponse;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.BaseCreditSubmitServiceImpl;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.imagedata.IdCardOcrCommonBO;
import cn.caijiajia.channelcoreapi.service.credit.CreditApplyService;
import cn.caijiajia.channelcoreapi.service.creditcore.CreditCoreService;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * 度小满授信前置
 *
 * @author wangtaotao
 */
@Slf4j
@Service
@Profile(value = {"prod", "pre", "sit"})
public class DxmCreditSubmitServiceImpl extends BaseCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private DxmCallBackService dxmCallBackService;

    @Autowired
    private CreditCoreService creditCoreService;

    @Override
    public String getCreditChannel() {
        return SystemConstant.DXM_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = applyRequest.getChannel();
        String uid = applyRequest.getUid();
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));

        // 人脸数据
        Map<String, String> faceImages = Maps.newHashMap();
        final Object facePhotoObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.livingPhoto");
        PreconditionUtil.checkArgument(facePhotoObj != null, () -> new ParamCheckException("人脸照片不能为空"));
        final String facePhoto = String.valueOf(facePhotoObj);
        ImageInfoReq facePhotoImg = this.conventPhoto(facePhoto);
        faceImages.put(ImageTypeEnum.FACE_PHOTO.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE01.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE02.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE03.name(), facePhotoImg.getImgBase64());
        faceImages.put(ImageTypeEnum.FACE04.name(), facePhotoImg.getImgBase64());

        // 身份证正面
        Map<String, String> idCardImages = Maps.newHashMap();
        final Object idCardFrontObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.idpicture0");
        PreconditionUtil.checkArgument(idCardFrontObj != null, () -> new ParamCheckException("身份证正面照片不能为空"));
        final String idCardFront = String.valueOf(idCardFrontObj);
        ImageInfoReq idCardFrontImg = this.conventPhoto(idCardFront);
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        // 身份证反面
        final Object idCardBackObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.idpicture1");
        PreconditionUtil.checkArgument(idCardBackObj != null, () -> new ParamCheckException("身份证反面照片不能为空"));
        final String idCardBack = String.valueOf(idCardBackObj);
        ImageInfoReq idCardBackImg = this.conventPhoto(idCardBack);
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());
        IdentificationInfo ocrIdentificationInfo = handleOcrIdentificationInfo(applyRequest, idCardFrontImg, idCardBackImg);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
        log.info("转换用户图片 = {}", JSON.toJSONString(imgInfoResps));

        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        IdentificationInfoReq identificationInfoBO = applyRequest.getIdentificationInfoBO();
        if (StringUtils.isBlank(identificationInfoBO.getValidDate()) && ocrIdentificationInfo != null) {
            identificationInfoBO.setValidDate(ocrIdentificationInfo.getValidDate());
        }
        if (StringUtils.isBlank(identificationInfoBO.getNation()) && ocrIdentificationInfo != null) {
            identificationInfoBO.setNation(ocrIdentificationInfo.getNation());
        }
        if (StringUtils.isBlank(identificationInfoBO.getIssueGroup()) && ocrIdentificationInfo != null) {
            identificationInfoBO.setIssueGroup(ocrIdentificationInfo.getIssueGroup());
        }
        if (StringUtils.isBlank(identificationInfoBO.getIdentificationAddress()) && ocrIdentificationInfo != null) {
            identificationInfoBO.setIdentificationAddress(ocrIdentificationInfo.getIdentificationAddress());
        }
        return true;
    }

    public ImageInfoReq conventPhoto(String url) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        DxmImageInfoResponse imageInfo = dxmCallBackService.getImageInfo(DxmImageInfoRequest.builder().imageId(url).build());
        return ImageInfoReq.builder().imgBase64(imageInfo.getImageData()).build();

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("DxmCreditSubmitServiceImpl start");
    }


    @Override
    protected boolean isLoadImgBase64() {
        return true;
    }

    @Override
    protected ImageInfoReq idCardBackDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSON.toJSONString(extendData.get("originRequest"));
        final Object idCardBackObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.idpicture1");
        PreconditionUtil.checkArgument(idCardBackObj != null, () -> new ParamCheckException("身份证反面照片不能为空"));
        final String idCardBack = String.valueOf(idCardBackObj);
        return this.conventPhoto(idCardBack);
    }

    @Override
    protected ImageInfoReq idCardFrontDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSON.toJSONString(extendData.get("originRequest"));
        final Object idCardFrontObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.idpicture0");
        PreconditionUtil.checkArgument(idCardFrontObj != null, () -> new ParamCheckException("身份证正面照片不能为空"));
        final String idCardFront = String.valueOf(idCardFrontObj);
        return this.conventPhoto(idCardFront);
    }

    @Override
    protected ImageInfoReq facePhotoDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSON.toJSONString(extendData.get("originRequest"));
        final Object facePhotoObj = JSONPath.read(originRequest, "$.data.bizMsg.expanding.livingPhoto");
        PreconditionUtil.checkArgument(facePhotoObj != null, () -> new ParamCheckException("人脸照片不能为空"));
        final String facePhoto = String.valueOf(facePhotoObj);
        return this.conventPhoto(facePhoto);
    }

    private IdentificationInfo handleOcrIdentificationInfo(CreditApplyRequest applyRequest, ImageInfoReq idCardFrontImg, ImageInfoReq idCardBackImg) {
        try {
            IdCardOcrCommonBO idCardOcrCommonBO = buildIdCardOcrCommonBO(applyRequest, idCardFrontImg, idCardBackImg);
            creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
            IdentificationInfo ocrIdentificationInfo = Optional.of(idCardOcrCommonBO).map(IdCardOcrCommonBO::getIdentificationInfo).orElse(null);
            log.info("cuid[{}],dxm ocr success, ocr info [{}]", applyRequest.getCuid(), JSON.toJSONString(ocrIdentificationInfo));
            return ocrIdentificationInfo;

        } catch (Exception e) {
            log.error("cuid[{}],dxm ocr error", applyRequest.getCuid(), e);
            throw new TerminationException(e, e.getMessage());
        }
    }

    private IdCardOcrCommonBO buildIdCardOcrCommonBO(CreditApplyRequest applyRequest, ImageInfoReq idCardFrontImg, ImageInfoReq idCardBackImg) {
        if(StringUtils.isBlank(idCardFrontImg.getImgBase64()) || StringUtils.isBlank(idCardBackImg.getImgBase64())){
            return new IdCardOcrCommonBO();
        }
        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setChannel(SystemConstant.DXM_ROUTENAME);
        idCardOcrCommonBO.setSerial(applyRequest.getApplyNo());
        idCardOcrCommonBO.setUid(applyRequest.getUid());
        idCardOcrCommonBO.setCuid(applyRequest.getCuid());
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.APPLY);
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdentificationNo(applyRequest.getIdentificationInfoBO().getIdentificationNo());
        identificationInfo.setIdCardFrontBase64(idCardFrontImg.getImgBase64());
        identificationInfo.setIdCardBackBase64(idCardBackImg.getImgBase64());
        idCardOcrCommonBO.setIdentificationInfo(identificationInfo);
        return idCardOcrCommonBO;
    }
}
