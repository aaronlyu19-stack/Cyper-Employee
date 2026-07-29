package cn.caijiajia.channelcore.difference.zhongan.service;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

import static cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant.RouteName_Code;


@Service
public class ZhonganCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private ZhonganUserImageService zhonganUserImageService;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData=applyRequest.getExtendData();
                ZhonganCreditApplyRequest request= JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),ZhonganCreditApplyRequest.class);
        Map<String, ImageInfoReq> userImages = zhonganUserImageService.getUserImages(
                request.getFaceReconImageId(),
                request.getCertFrontImageId(),
                request.getCertBackImageId()
        );
        //身份证正反面
        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("certFrontImageId"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("certBackImageId"));
        // 人脸
        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("faceReconImageId"));

        return true;
    }





}
