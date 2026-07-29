package cn.caijiajia.channelcore.service.common.delegator;

import cn.caijiajia.applycenter.common.constant.SceneEnum;
import cn.caijiajia.applycenter.common.constant.supplement.CertificateType;
import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.personas.common.req.UserApplyInfoSaveReq;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * AC Delegator
 * @author wuxiaoxing
 * @date 2024/8/16 16:12
 */
@Service
public class ApplyCenterDelegator {
    @Autowired
    private ApplycenterFeignClient applycenterFeignClient;

    @Autowired
    private PersonasFeignClient personasFeignClient;

    @Resource
    private ConfigsUtil configsUtil;

    /**
     * 保存用户申请信息
     * 此方法根据配置决定使用新旧接口保存用户申请信息
     * 当配置开启使用新接口时，将信息转换为CustomerReq对象并调用新接口进行保存
     * 否则，调用旧接口进行保存
     *
     * @param userApplyInfoSaveReq 用户申请信息请求对象，包含用户申请的各种信息
     * @param channel 渠道信息，用于配置判断
     */
    public void saveUserApplyInfo(UserApplyInfoSaveReq userApplyInfoSaveReq, String channel) {
        // 根据配置判断是否使用新接口保存用户申请信息
        boolean saveUserApplyInfoV2 = configsUtil.commonInGray(CommonGraySwitch.SAVE_USER_APPLY_INFO_V2, channel, userApplyInfoSaveReq.getUid());

        if (BooleanUtils.isTrue(saveUserApplyInfoV2)) {
            // 创建CustomerReq对象，用于装载需要的信息
            CustomerReq customerReq = new CustomerReq();
            // 将userApplyInfoSaveReq的信息复制到customerReq中
            BeanUtils.copyProperties(userApplyInfoSaveReq, customerReq);
            // 设置一些不能直接复制的信息
            customerReq.setCertificateNo(userApplyInfoSaveReq.getIdentificationNo());
            customerReq.setCertificateValidFrom(userApplyInfoSaveReq.getCardValidDateBegin());
            customerReq.setCertificateValidTo(userApplyInfoSaveReq.getCardValidDateEnd());
            customerReq.setGender(userApplyInfoSaveReq.getSex());
            customerReq.setProfessionDesc(userApplyInfoSaveReq.getOccupationDesc());
            customerReq.setBizSerial(UuidUtil.randomUUID());
            customerReq.setCertificateType(CertificateType.IDENTIFICATION.name());
            customerReq.setScene(SceneEnum.CHANNEL_SUPPLEMENT.name());
            customerReq.setChannel(channel);
            // 调用新接口补充信息
            applycenterFeignClient.supplementInfoV1(customerReq);
        } else {
            // 调用旧接口保存用户申请信息
            personasFeignClient.saveUserApplyInfo(userApplyInfoSaveReq);
        }
    }

    /**
     * 补充信息
     * @param customerReq
     */
    public void supplementInformation(CustomerReq customerReq) {
        applycenterFeignClient.supplementInformation(customerReq);
    }
}
