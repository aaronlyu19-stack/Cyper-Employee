package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant.RouteName_Code;


/**
 * @author wangtaotao
 */
@Service
@Slf4j
@Profile(value = {"dev", "local"})
public class PpdCreditSubmitMockServiceImpl implements ICreditSubmitService, InitializingBean {

    private static final List<Env> ENV_CONSTANTS = Lists.newArrayList(Env.local, Env.dev, Env.sit);

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public String getCreditChannel() {
        return RouteName_Code;
    }

    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        if (!ENV_CONSTANTS.contains(EnvUtil.getEnv())) {
            log.warn("not support env beforeCreditSubmit");
            return false;
        }
        Map<String, Object> extendData=applyRequest.getExtendData();
        PPdCreditApplyRequest request= JSONObject.parseObject(JSONObject.toJSONString(extendData.get("originRequest")),PPdCreditApplyRequest.class);
        JSONObject channelParam=configsUtil.getChannelParam(RouteName_Code);
        //身份证正反面
        ImageInfoReq idCardFront = new ImageInfoReq();
        idCardFront.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardFront.setBucketName("lattebank-applycenter-sit");
        idCardFront.setFileName("1c1c32d7-d49a-402a-9cc7-b8ff06f0848b");
        ImageInfoReq idCardBack = new ImageInfoReq();
        idCardBack.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardBack.setBucketName("lattebank-applycenter-sit");
        idCardBack.setFileName("4bf483a1-d155-475e-9798-f48843bc0ccb");
        // 人脸
        ImageInfoReq facePhoto = new ImageInfoReq();
        facePhoto.setFilePath("channelcore/DDJR/face/photo/");
        facePhoto.setBucketName("lattebank-applycenter-sit");
        facePhoto.setFileName("f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1");


        //身份证信息
        IdentificationInfoReq identificationInfo=IdentificationInfoReq.builder()
                .identificationNo(request.getIdNumberOCR())
                .name(request.getNameOCR())
                .identificationAddress(request.getIdAddressOCR())
                .validDate(request.getIdDueTimeOCR())
                .nation(request.getIdEthnicOCR())
                .issueGroup(request.getIdIssueOrgOCR())
                .idCardBack(idCardBack)
                .idCardFront(idCardFront)
                .build();

        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .facePhoto(facePhoto)
                .photo1(facePhoto)
                .photo2(facePhoto)
                .photo3(facePhoto)
                .photo4(facePhoto)
                .identifyScore(StringUtils.defaultIfBlank(request.getIdentifyScore(),channelParam.getString("identifyScore")))
                .identifyResult(StringUtils.defaultIfBlank(request.getIdentifyResult(),channelParam.getString("identifyResult")))
                .hackScore(StringUtils.defaultIfBlank(request.getHackScore(),channelParam.getString("hackScore")))
                .supplier(StringUtils.defaultIfBlank(request.getSupplier(),channelParam.getString("supplier")))
                .build();
        applyRequest.setIdentificationInfoBO(identificationInfo);
        applyRequest.setFaceInfoBO(faceInfoBO);
        return true;
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("ppd beforeCreditSubmit mock start");
    }
}
