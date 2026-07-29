package cn.caijiajia.channelcore.difference.liantong.service;

import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant.RouteName_Code;

@Service
@Slf4j
public class LiantongCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private LiantongUserImageService liantongUserImageService;

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        LiantongCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), LiantongCreditApplyRequest.class);
        JSONObject channelParam = configsUtil.getChannelParam(RouteName_Code);
        LiantongCreditApplyRequest.Ocr ocr = request.getOtherCreditInfo().getOcr();
        //转换用户图片
        Map<String, ImageInfoReq> userImages = liantongUserImageService.getUserImages(applyRequest.getCuid(), RouteName_Code);
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(ocr.getOcrCertNo())
                .name(ocr.getOcrName())
                .identificationAddress(ocr.getOcrAddress())
                .validDate(ocr.getOcrValidDate())
                .nation(ocr.getOcrNation())
                .issueGroup(ocr.getOcrIssuedBy())
                .idCardFront(userImages.get(ocr.getCertFrontImage()))
                .idCardBack(userImages.get(ocr.getCertBackImage()))
                .build();
        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(userImages.get(request.getFaceReconImage()))
                .photo1(userImages.get(request.getFaceReconImage()))
                .photo2(userImages.get(request.getFaceReconImage()))
                .photo3(userImages.get(request.getFaceReconImage()))
                .photo4(userImages.get(request.getFaceReconImage()))
                .identifyScore(request.getFaceReconNo())
                .hackScore(request.getFaceReconNo())
                .supplier(channelParam.getString("supplier"))
                .build();

        applyRequest.setIdentificationInfoBO(identificationInfoReq);
        applyRequest.setFaceInfoBO(faceInfoBO);
        return true;
    }


}
