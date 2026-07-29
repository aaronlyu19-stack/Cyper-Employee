package cn.caijiajia.channelcore.difference.vivo.service;

import cn.caijiajia.channelcore.constants.enums.PoUserApplyFileTypeEnum;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.file.ImagewareBO;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;

@Service
@Slf4j
public class VivoCreditSubmitServiceImpl implements ICreditSubmitService {
    @Autowired
    private VivoUserImageService vivoUserImageService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private VivoUserImageNewService vivoUserImageNewService;
    @Autowired
    private IFileTransferService fileTransferService;
    
    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }
    
	@Override
	public Boolean beforeCreditSubmitDowloadImgagew(CreditApplyRequest applyRequest) {
		Map<String , ImagewareBO> imagewares = fileTransferService
				.findImagewareConvBo(applyRequest.getApplyNo(),applyRequest.getChannel(),false);
		applyRequest.getIdentificationInfoBO().setIdCardFront(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_FRONT.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getIdentificationInfoBO().getIdCardFront()));
    	applyRequest.getIdentificationInfoBO().setIdCardBack(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.IDCARD_BACK.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getIdentificationInfoBO().getIdCardBack()));
    	applyRequest.getFaceInfoBO().setFacePhoto(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE_PHOTO.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getFacePhoto()));
    	applyRequest.getFaceInfoBO().setPhoto1(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE01.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto1()));
    	applyRequest.getFaceInfoBO().setPhoto2(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE02.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto2()));
    	applyRequest.getFaceInfoBO().setPhoto3(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE03.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto3()));
    	applyRequest.getFaceInfoBO().setPhoto4(Optional.ofNullable(imagewares.get(PoUserApplyFileTypeEnum.FACE04.getImagedata())).map(p ->{
    		return ImageInfoReq.builder().bucketName(p.getBucketName()).fileName(p.getFileName()).filePath(p.getFilePath()).build();
    	}).orElse(applyRequest.getFaceInfoBO().getPhoto4()));
		return true;
	}
    
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = applyRequest.getChannel();
        String uid = applyRequest.getUid();
        // 是否灰度内
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.IMG_DATA, channel, uid);
        // 新流程
        if (isGray) {
            log.info("走新流程imgData服务,channel = {},uid = {}, ext = {}", channel, uid,
                    JSON.toJSONString(applyRequest.getExtendData()));
            newImgDataBeforeCreditSubmit(applyRequest);
        } else {
            // 老流程
            log.info("走老流程上传oss,channel = {},uid = {}", channel, uid);
            oldBeforeCreditSubmit(applyRequest);
        }
        return true;
    }

    /**
     * 老逻辑-上传OSS
     */
    private void oldBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = HttpReqContextLocal.getChannel();
        Map<String, Object> extendData=applyRequest.getExtendData();
        VivoCreditApplyRequest request=JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),VivoCreditApplyRequest.class);
        //转换用户图片
        Map<String, ImageInfoReq> userImages = vivoUserImageService.getUserImages(request.getCreditRefNo(),channel);
        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("idCardFront"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("idCardBack"));
        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("facePhoto"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("facePhoto"));
    }


    /**
     * 新逻辑-图片上传到imgData服务
     *
     * @param applyRequest
     */
    private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData=applyRequest.getExtendData();
        VivoCreditApplyRequest request=JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),VivoCreditApplyRequest.class);
        //转换用户图片
        List<ImgInfoResp> userImages = vivoUserImageNewService.getUserImages(request.getCreditRefNo(), RouteName_Code, applyRequest.getUid());
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
    }

}
