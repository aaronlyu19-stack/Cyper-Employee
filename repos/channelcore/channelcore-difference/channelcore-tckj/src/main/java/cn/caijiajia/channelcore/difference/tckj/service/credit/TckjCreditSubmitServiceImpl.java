package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditApplyRequest;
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

import java.util.List;
import java.util.Map;


/**
 * 58同城授信前置
 *
 * @author wangtaotao
 */
@Slf4j
@Service
@Profile(value = {"prod", "pre", "sit"})
public class TckjCreditSubmitServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private TckjUserImageService tckjUserImageService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private TckjUserImageNewService tckjUserImageNewService;


    @Override
    public String getCreditChannel() {
        return SystemConstant.TCKJ_ROUTENAME;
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

    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("TckjCreditSubmitServiceImpl start");
    }

    /**
     * 老逻辑-上传OSS
     */
    private void oldBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        TckjCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), TckjCreditApplyRequest.class);
        TckjCreditApplyRequest.LivingInfo livingInfo = request.getAddInfo().getLivingInfo();
        TckjCreditApplyRequest.IdcardInfo idcardInfo = request.getAddInfo().getIdcardInfo();
        Map<String, ImageInfoReq> userImages = tckjUserImageService.getUserImages(livingInfo.getLivingPhoto(), idcardInfo.getIdFront(), idcardInfo.getIdBack());
        //身份证正反面
        applyRequest.getIdentificationInfoBO().setIdCardFront(userImages.get("certFrontImageId"));
        applyRequest.getIdentificationInfoBO().setIdCardBack(userImages.get("certBackImageId"));
        // 人脸
        applyRequest.getFaceInfoBO().setFacePhoto(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto1(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto2(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto3(userImages.get("faceReconImageId"));
        applyRequest.getFaceInfoBO().setPhoto4(userImages.get("faceReconImageId"));
    }


    /**
     * 新逻辑-图片上传到imgData服务
     *
     * @param applyRequest
     */
    private void newImgDataBeforeCreditSubmit(CreditApplyRequest applyRequest) {
        Map<String, Object> extendData = applyRequest.getExtendData();
        TckjCreditApplyRequest request = JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")), TckjCreditApplyRequest.class);
        TckjCreditApplyRequest.LivingInfo livingInfo = request.getAddInfo().getLivingInfo();
        TckjCreditApplyRequest.IdcardInfo idcardInfo = request.getAddInfo().getIdcardInfo();
        List<ImgInfoResp> userImages = tckjUserImageNewService.getUserImages(livingInfo.getLivingPhoto(),
                idcardInfo.getIdFront(), idcardInfo.getIdBack(),
                applyRequest.getChannel(), applyRequest.getUid()
                );
        log.info("转换用户图片 = {}", JSON.toJSONString(userImages));
        // 置空，不需要传给AC
        applyRequest.getIdentificationInfoBO().setIdCardFront(null);
        applyRequest.getIdentificationInfoBO().setIdCardBack(null);
        applyRequest.setFaceInfoBO(null);
    }


}
