package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.imagedata.common.resp.ImgInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.RouteName_Code;

@Service
@Slf4j
@Profile(value = {"prod", "pre"})
public class BairongCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private BairongUserImageService bairongUserImageService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private BairongUserImageNewService bairongUserImageNewService;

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
        Map<String, Object> extendData = applyRequest.getExtendData();
        BairongCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), BairongCreditApplyRequest.class);
        //转换用户图片
        Map<String, ImageInfoReq> userImages = bairongUserImageService.getUserImages(request.getApplyId());
        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("1"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("2"));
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
        Map<String, Object> extendData = applyRequest.getExtendData();
        BairongCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), BairongCreditApplyRequest.class);
        //转换用户图片
        List<ImgInfoResp> userImages = bairongUserImageNewService.getUserImages(request.getApplyId(), applyRequest.getUid());
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);

    }

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("BairongCreditSubmitServiceImpl start");
    }

}
