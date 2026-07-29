package cn.caijiajia.channelcore.difference.bairong.service;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.RouteName_Code;


/**
 * @author wangtaotao
 */
@Service
@Slf4j
@Profile(value = {"local", "dev", "sit"})
public class BairongCreditSubmitMockServiceImpl implements ICreditSubmitService, InitializingBean {

    private static final List<Env> ENV_CONSTANTS = Lists.newArrayList(Env.local, Env.dev, Env.sit);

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
        //身份证正反面
        ImageInfoReq idCardFront = new ImageInfoReq();
        idCardFront.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardFront.setBucketName("lattebank-applycenter-sit");
        idCardFront.setFileName("1c1c32d7-d49a-402a-9cc7-b8ff06f0848b");
        applyRequest.getIdentificationInfoBO().setIdCardFront(idCardFront);
        ImageInfoReq idCardBack = new ImageInfoReq();
        idCardBack.setFilePath("channelcore/DDJR/idCard/photo/");
        idCardBack.setBucketName("lattebank-applycenter-sit");
        idCardBack.setFileName("4bf483a1-d155-475e-9798-f48843bc0ccb");
        applyRequest.getIdentificationInfoBO().setIdCardBack(idCardBack);
        // 人脸
        ImageInfoReq facePhoto = new ImageInfoReq();
        facePhoto.setFilePath("channelcore/DDJR/face/photo/");
        facePhoto.setBucketName("lattebank-applycenter-sit");
        facePhoto.setFileName("f4398f7d-d9ac-4f60-8ff6-aa45093aa0a1");
        applyRequest.getFaceInfoBO().setFacePhoto(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto1(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto2(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto3(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto4(facePhoto);
        return true;
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("bairong beforeCreditSubmit mock start");
    }
}
