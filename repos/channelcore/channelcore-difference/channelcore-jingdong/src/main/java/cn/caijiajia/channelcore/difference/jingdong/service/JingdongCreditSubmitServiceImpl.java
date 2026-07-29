package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.SceneCodeEnum;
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

import static cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant.RouteName_Code;


@Service
@Slf4j
public class JingdongCreditSubmitServiceImpl implements ICreditSubmitService {

    @Autowired
    private JingdongUserImageService jingdongUserImageService;
    @Autowired
    private JingdongUserImageNewService jingdongUserImageNewService;
    @Autowired
    private ConfigsUtil configsUtil;


    @Override
    public String getCreditChannel() {
        return RouteName_Code;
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
        Map<String, Object> extendData=applyRequest.getExtendData();
        JingdongCreditApplyRequest request=JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),JingdongCreditApplyRequest.class);
        Map<String, ImageInfoReq> userImages = jingdongUserImageService.getUserImages(request.getUserInfo().getUserId(),request.getApplyTime().substring(0,8),RouteName_Code);
        // 身份证正反面
        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("1"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("2"));

        // 人脸
        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("3"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("3"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("3"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("3"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("3"));
    }


    /**
     * 新逻辑-图片上传到imgData服务
     *
     * @param applyRequest
     */
    private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData=applyRequest.getExtendData();
        JingdongCreditApplyRequest request=JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),JingdongCreditApplyRequest.class);
        List<ImgInfoResp> userImages = jingdongUserImageNewService.getUserImages(request.getUserInfo().getUserId(),
                request.getApplyTime().substring(0, 8), RouteName_Code, applyRequest.getUid(), SceneCodeEnum.APPLY_STEP);
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
    }


}
