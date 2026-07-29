package cn.caijiajia.channelcore.difference.didi.service;

import cn.caijiajia.channelcore.difference.didi.entity.webvo.credit.DidiCreditApplyRequest;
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

import static cn.caijiajia.channelcore.difference.didi.constants.DidiSystemConstant.RouteName_Code;

@Service
@Slf4j
public class DidiCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private DidiUserImageService didiUserImageService;

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        DidiCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), DidiCreditApplyRequest.class);
        DidiCreditApplyRequest.UserInfo userInfo = request.getUserInfo();
        //身份证信息
        DidiCreditApplyRequest.OcrInfo ocrInfo = userInfo.getOcrInfo();
        JSONObject channelParam = configsUtil.getChannelParam(RouteName_Code);
        //转换用户图片
        Map<String, ImageInfoReq> userImages = didiUserImageService.getUserImages(request.getApplicationId(), userInfo.getSftpDir());
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(ocrInfo.getIdNo())
                .name(ocrInfo.getName())
                .identificationAddress(ocrInfo.getAddress())
                .validDate(ocrInfo.getValidDate())
                .nation(ocrInfo.getRace())
                .issueGroup(ocrInfo.getAuthority())
                .idCardFront(userImages.get("01"))
                .idCardBack(userImages.get("02"))
                .build();
        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(userImages.get("03"))
                .photo1(userImages.get("03"))
                .photo2(userImages.get("03"))
                .photo3(userImages.get("03"))
                .photo4(userImages.get("03"))
                .supplier(channelParam.getString("supplier"))
                .build();
        applyRequest.setIdentificationInfoBO(identificationInfoReq);
        applyRequest.setFaceInfoBO(faceInfoBO);
        return true;
    }


}
