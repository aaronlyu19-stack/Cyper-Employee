package cn.caijiajia.channelcore.difference.yzf.service;

import cn.caijiajia.channelcore.difference.yzf.entity.webvo.credit.YzfCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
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

import static cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant.RouteName_Code;

@Service
@Slf4j
public class YzfCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private YzfUserImageService yzfUserImageService;

    @Autowired
    private YzfUserImageNewService yzfUserImageNewService;

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        String channel = HttpReqContextLocal.getChannel();

        // 是否灰度内
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.IMG_DATA, channel, applyRequest.getUid());
        // 新流程
        if (isGray) {
            newImgDataBeforeCreditSubmit(applyRequest, channel);
        } else {
            oldImgDataBeforeCreditSubmit(applyRequest);
        }

        return true;
    }

    private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest, String channel) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        YzfCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), YzfCreditApplyRequest.class);

        //转换用户图片
        List<ImgInfoResp> userImages = yzfUserImageNewService.getUserImages(
                request.getFaceInfo().getFacePhoto(), request.getIdentificationInfo().getIdcardFront(),
                request.getIdentificationInfo().getIdcardBack(), applyRequest.getUid(), channel);

        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
    }

    private void oldImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        YzfCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), YzfCreditApplyRequest.class);

        //转换用户图片
        Map<String, ImageInfoReq> userImages = yzfUserImageService.getUserImages(
                request.getFaceInfo().getFacePhoto(), request.getIdentificationInfo().getIdcardFront(), request.getIdentificationInfo().getIdcardBack()
        );

        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("certFrontImageId"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("certBackImageId"));

        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("faceReconImageId"));
    }


}
