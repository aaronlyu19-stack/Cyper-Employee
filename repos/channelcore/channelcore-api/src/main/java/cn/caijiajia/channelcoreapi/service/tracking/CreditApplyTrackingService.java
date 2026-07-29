package cn.caijiajia.channelcoreapi.service.tracking;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessScene;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplySubmitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.tracking.TrackingBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * <pre>
 * 进件埋点服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/26
 */
@Slf4j
@Service
public class CreditApplyTrackingService implements InitializingBean {

    @Autowired
    private TrackingService trackingService;

    @Override
    public void afterPropertiesSet() throws Exception {
        trackingService.FUNCTION_MAP.put("fillTrackingByCreditApplyBO", (trackingBO, creditApplyBO) -> this.fillTrackingByCreditApplyBO(trackingBO, (CreditApplyBO) creditApplyBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByCreditApplySubmitBO", (trackingBO, creditApplySubmitBO) -> this.fillTrackingByCreditApplySubmitBO(trackingBO, (CreditApplySubmitBO) creditApplySubmitBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByCreditAccessBO", (trackingBO, accessBO) -> this.fillTrackingByCreditAccessBO(trackingBO, (AccessBO) accessBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByCreditApplyAuditBO", (trackingBO, creditApplyAuditBO) -> this.fillTrackingByCreditApplyAuditBO(trackingBO, (CreditApplyAuditBO) creditApplyAuditBO));
        trackingService.FUNCTION_MAP.put("fillTrackingByNotifyResult", (trackingBO, resultNotify) -> this.fillTrackingByNotifyResult(trackingBO, (Boolean) resultNotify));
    }

    /**
     * 填充埋点对象by CreditApplyBO
     *
     * @param trackingBO    埋点对象
     * @param creditApplyBO 进件请求
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByCreditApplyBO(TrackingBO trackingBO, CreditApplyBO creditApplyBO) {
        trackingBO.setChannel(creditApplyBO.getChannel());
        trackingBO.setBizSerial(creditApplyBO.getLawId());
        trackingBO.setUid(creditApplyBO.getUid());
        trackingBO.setType(AccessScene.CREDIT_APPLY.getInputStep());
        trackingBO.setCode(creditApplyBO.getCode());
        trackingBO.setMsg(creditApplyBO.getMsg());
        Optional.ofNullable(creditApplyBO.getCreditApplyStatus()).map(CreditApplyStatus::name).ifPresent(trackingBO::setStatus);
        Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getIdentificationNo).map(DigestUtils::md5Hex).ifPresent(trackingBO::setIdNoMd5);
        Optional.ofNullable(creditApplyBO.getUserBaseInfo()).map(UserBaseInfo::getMobile).map(DigestUtils::md5Hex).ifPresent(trackingBO::setMobileMd5);
        return trackingBO;
    }

    /**
     * 填充埋点对象by creditApplySubmitBO
     *
     * @param trackingBO          埋点对象
     * @param creditApplySubmitBO 进件提交结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByCreditApplySubmitBO(TrackingBO trackingBO, CreditApplySubmitBO creditApplySubmitBO) {
        if (creditApplySubmitBO == null || !Indicator.isTrue(creditApplySubmitBO.getSuccess())) {
            trackingBO.setStatus(CreditApplyStatus.DENIED.name());
            if (creditApplySubmitBO != null && "E_C_3".equals(creditApplySubmitBO.getErrorCode())) {
                trackingBO.setCode(ResponseEnum.CREDIT_DATA_NOT_PASS);
                trackingBO.setMsg(StringUtils.defaultIfBlank(creditApplySubmitBO.getReturnMessage(), ResponseEnum.CREDIT_DATA_NOT_PASS.getMsg()));
            } else {
                trackingBO.setCode(ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR);
                trackingBO.setMsg(Optional.ofNullable(creditApplySubmitBO).map(CreditApplySubmitBO::getReturnMessage).orElse(ResponseEnum.CREDIT_APPLY_SUBMIT_ERROR.getMsg()));
            }
        }
        return trackingBO;
    }

    /**
     * 填充埋点对象by accessBO
     *
     * @param trackingBO 埋点对象
     * @param accessBO   撞库结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByCreditAccessBO(TrackingBO trackingBO, AccessBO accessBO) {
        if (accessBO == null || !AccessStatus.ACCEPTED.equals(accessBO.getAccessStatus())) {
            trackingBO.setStatus(CreditApplyStatus.SUBMIT_FAIL.name());
            trackingBO.setCode(ResponseEnum.CREDIT_ACCESS_RISK_REJECT);
            trackingBO.setMsg(Optional.ofNullable(accessBO).map(AccessBO::getMsg).orElse(ResponseEnum.CREDIT_ACCESS_RISK_REJECT.getMsg()));
        }
        return trackingBO;
    }

    /**
     * 填充埋点对象by CreditApplyAuditBO
     *
     * @param trackingBO         埋点对象
     * @param creditApplyAuditBO 进件审核结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByCreditApplyAuditBO(TrackingBO trackingBO, CreditApplyAuditBO creditApplyAuditBO) {
        if (creditApplyAuditBO != null && CreditAuditStatus.approved(creditApplyAuditBO.getResult())) {
            trackingBO.setCode(ResponseEnum.SUCCESS);
            if (CreditAuditStatus.ACCEPTED.equals(creditApplyAuditBO.getResult())) {
                trackingBO.setStatus(CreditApplyStatus.ACCEPTED.name());
                trackingBO.setMsg(CreditApplyStatus.ACCEPTED.getMessage());
            }
            if (CreditAuditStatus.DENIED.equals(creditApplyAuditBO.getResult())) {
                trackingBO.setStatus(CreditApplyStatus.DENIED.name());
                trackingBO.setMsg(CreditApplyStatus.DENIED.getMessage());
            }
        } else {
            trackingBO.setCode(ResponseEnum.SUCCESS);
            trackingBO.setStatus(CreditApplyStatus.AUDITING.name());
            trackingBO.setMsg(CreditApplyStatus.AUDITING.getMessage());
        }
        return trackingBO;
    }


    /**
     * 填充埋点对象by CreditApplyAuditBO
     *
     * @param trackingBO   埋点对象
     * @param resultNotify 进件推送结果
     * @return TrackingBO
     */
    public TrackingBO fillTrackingByNotifyResult(TrackingBO trackingBO, Boolean resultNotify) {
        if (!resultNotify) {
            trackingBO.setMsg("进件推送失败");
        } else {
            trackingBO.setMsg("进件推送成功");
        }
        return trackingBO;
    }
}
