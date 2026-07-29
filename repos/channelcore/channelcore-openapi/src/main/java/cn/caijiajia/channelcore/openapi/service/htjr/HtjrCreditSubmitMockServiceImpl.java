package cn.caijiajia.channelcore.openapi.service.htjr;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.FaceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 度小满授信前置
 *
 * @author wangtaotao
 */
@Slf4j
// @Service
@Profile(value = {"local", "dev"})
public class HtjrCreditSubmitMockServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ConfigsUtil configsUtil;

    private static final List<Env> ENV_CONSTANTS = Lists.newArrayList(Env.local, Env.dev, Env.sit);

    @Override
    public String getCreditChannel() {
        return SystemConstant.HTJR_ROUTENAME;
    }

    /**
     * 在提交信用申请前进行预检查和信息设置。
     * 此方法主要用于检查当前环境是否支持提交信用申请，并在支持的情况下，设置申请所需的身份证和人脸信息。
     *
     * @param applyRequest 信用申请请求对象，包含申请所需的所有信息。
     * @return 如果环境支持且信息设置成功，则返回true；否则返回false。
     */
    @Override
    public Boolean beforeCreditSubmit(CreditApplyRequest applyRequest) {
        // 检查当前环境是否支持提交信用申请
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

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(applyRequest.getChannel());
        // 为人脸信息设置同一张照片，包括photo1至photo4
        FaceInfoReq faceInfoReq = new FaceInfoReq();
        faceInfoReq.setSupplier(channelConfig.getCreditConfig().getSupplier());
        applyRequest.setFaceInfoBO(faceInfoReq);
        applyRequest.getFaceInfoBO().setFacePhoto(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto1(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto2(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto3(facePhoto);
        applyRequest.getFaceInfoBO().setPhoto4(facePhoto);
        return true;

    }


    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("HtjrCreditSubmitServiceImpl start");
    }


}
