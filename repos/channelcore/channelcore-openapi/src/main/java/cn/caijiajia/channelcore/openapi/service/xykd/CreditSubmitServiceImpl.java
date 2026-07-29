package cn.caijiajia.channelcore.openapi.service.xykd;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.BaseCreditSubmitServiceImpl;
import cn.caijiajia.channelcore.service.consts.ImageTypeEnum;
import cn.caijiajia.channelcore.service.img.IdentificationOcrService;
import cn.caijiajia.channelcore.service.img.ImageDataService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.utils.Base64Utils;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Maps;
import com.xiaoleilu.hutool.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;
import java.util.Map;


/**
 * 58同城授信前置
 *
 * @author wangtaotao
 */
@Slf4j
@Service("xykdCreditSubmitServiceImpl")
@Profile(value = {"prod", "pre", "sit"})
public class CreditSubmitServiceImpl extends BaseCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ImageDataService imageDataService;
    @Autowired
    private FileService fileService;
    @Autowired
    private IdentificationOcrService identificationOcrService;


    @Override
    public String getCreditChannel() {
        return SystemConstant.XYKD_ROUTENAME;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = applyRequest.getChannel();
        String uid = applyRequest.getUid();
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));

        // 人脸数据
        Map<String, String> faceImages = Maps.newHashMap();
        final Object facePhotoObj = JSONPath.read(originRequest, "$.content.faceDetectInfo.picUrl");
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
        final Object idCardFrontObj = JSONPath.read(originRequest, "$.content.idCardInfo.idFrontUrl");
        PreconditionUtil.checkArgument(idCardFrontObj != null, () -> new ParamCheckException("身份证正面照片不能为空"));
        final String idCardFront = String.valueOf(idCardFrontObj);
        ImageInfoReq idCardFrontImg = this.conventPhoto(idCardFront);
        idCardImages.put(ImageTypeEnum.IDCARD_FRONT.name(), idCardFrontImg.getImgBase64());
        // 身份证反面
        final Object idCardBackObj = JSONPath.read(originRequest, "$.content.idCardInfo.idBackUrl");
        PreconditionUtil.checkArgument(idCardBackObj != null, () -> new ParamCheckException("身份证反面照片不能为空"));
        final String idCardBack = String.valueOf(idCardBackObj);
        ImageInfoReq idCardBackImg = this.conventPhoto(idCardBack);
        idCardImages.put(ImageTypeEnum.IDCARD_BACK.name(), idCardBackImg.getImgBase64());

        // 身份证OCR：1.识别后校验结果 2.校验失败，会抛出终止异常 3.校验成功，会补充身份证信息
        identificationOcrService.handleCreditIdentificationOcr(SystemConstant.XYKD_ROUTENAME, applyRequest, idCardFrontImg, idCardBackImg);

        // 上传影像件服务
        final List<ImgInfoResp> imgInfoResps = imageDataService.saveBatchImg(uid, channel, faceImages, idCardImages);
        log.info("转换用户图片 = {}", JSON.toJSONString(imgInfoResps));

        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
        return true;
    }

    public ImageInfoReq conventPhoto(String url) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(url), () -> new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO));
        InputStream is = null;
        try {
            // 下载文件
            is = fileService.downThirdFile(url);
            String imgBase64 = Base64Utils.inputStream2Base64(is);
            return ImageInfoReq.builder().imgBase64(imgBase64).build();
        } catch (Exception e) {
            log.error(StrUtil.format("小赢卡贷图片无法下载 imgObj:{}", url), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("XykdCreditSubmitServiceImpl start");
    }

    @Override
    protected boolean isLoadImgBase64() {
        return true;
    }

    @Override
    protected ImageInfoReq idCardBackDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));
        final Object idCardBackObj = JSONPath.read(originRequest, "$.content.idCardInfo.idBackUrl");
        PreconditionUtil.checkArgument(idCardBackObj != null, () -> new ParamCheckException("身份证反面照片不能为空"));
        final String idCardBack = String.valueOf(idCardBackObj);
        return this.conventPhoto(idCardBack);
    }

    @Override
    protected ImageInfoReq idCardFrontDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));
        final Object idCardFrontObj = JSONPath.read(originRequest, "$.content.idCardInfo.idFrontUrl");
        PreconditionUtil.checkArgument(idCardFrontObj != null, () -> new ParamCheckException("身份证正面照片不能为空"));
        final String idCardFront = String.valueOf(idCardFrontObj);
        return this.conventPhoto(idCardFront);
    }

    @Override
    protected ImageInfoReq facePhotoDownload(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        final String originRequest = JSONObject.toJSONString(extendData.get("originRequest"));
        final Object facePhotoObj = JSONPath.read(originRequest, "$.content.faceDetectInfo.picUrl");
        PreconditionUtil.checkArgument(facePhotoObj != null, () -> new ParamCheckException("人脸照片不能为空"));
        final String facePhoto = String.valueOf(facePhotoObj);
        return this.conventPhoto(facePhoto);
    }
}
