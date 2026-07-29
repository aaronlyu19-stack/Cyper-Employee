package cn.caijiajia.channelcore.openapi.service.msxj;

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
 * dev进件上传文件
 *
 */
@Slf4j
@Service
@Profile(value = {"local", "dev"})
public class MsxjBeforeCreditSubmitMockServiceImpl implements ICreditSubmitService, InitializingBean {

    @Autowired
    private ConfigsUtil configsUtil;

    private static final List<Env> ENV_CONSTANTS = Lists.newArrayList(Env.local, Env.dev, Env.sit);

    @Override
    public String getCreditChannel() {
        return SystemConstant.MSXJ_ROUTENAME;
    }

    /**
     * 在提交信用申请前执行的前置检查和处理流程。
     *
     * @param applyRequest 包含信用申请详细信息的请求对象，例如用户申请信用时提供的各种数据。
     *                     需要包含身份验证信息和人脸照片等关键信息。
     * @return 前置检查是否通过的标志。当前实现中，只要流程执行不出现异常，总是返回true。
     *         如果检查失败（例如缺少必要的人脸照片或身份证照片），会抛出异常。
     *         该方法主要进行环境检查和设置身份证及人脸照片信息。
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
        log.info("MsxjBeforeCreditSubmitMockServiceImpl start");
    }


}
