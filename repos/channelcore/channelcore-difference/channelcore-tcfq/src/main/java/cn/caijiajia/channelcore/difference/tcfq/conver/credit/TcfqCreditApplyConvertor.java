package cn.caijiajia.channelcore.difference.tcfq.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.difference.tcfq.constants.credit.ContactRelationEnum;
import cn.caijiajia.channelcore.difference.tcfq.constants.credit.WorkTypeEnum;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.*;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqCreditResponse;
import cn.caijiajia.channelcore.difference.tcfq.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.tcfq.mapstruct.ExtendInfoReqMapping;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.tcfq.conver.TcfqGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.credit.TcfqCreditApplyRequest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;


/**
 * <pre>
 * 授信请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCFQ_ROUTENAME, routeKey = "creditApply")
public class TcfqCreditApplyConvertor extends TcfqGroovyHttpConvertor {

    private static final String LONG_TERM_DESC = "长期";
    private static final String LONG_TERM_VALUE = "20991231";

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        TcfqCreditApplyRequest creditApplyRequest = JSON.parseObject(requestBody, TcfqCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        return this.convertCreidtApplyRequest(creditApplyRequest);
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("CreditResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return TcfqCreditResponse.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        }
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.CREDIT_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return TcfqCreditResponse.builder()
                    .result(RespChannelCoreCode.STATUS_U.getCode())
                    .reasonCode(reasonCode)
                    .reasonMsg(ChannelBusinessErrorEnum.CREDIT_ERROR.getMsg())
                    .build();
        }
        // 拒绝
        return TcfqCreditResponse.builder().result(RespChannelCoreCode.STATUS_F.getCode()).reasonCode(reasonCode).reasonMsg(defaultResponseBody.getReasonMsg()).build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException || throwable instanceof ServiceException || throwable instanceof TerminationException) {
            return TcfqCreditResponse.builder().result(RespChannelCoreCode.STATUS_U.getCode())
                    .reasonCode(ChannelBusinessErrorEnum.CREDIT_ERROR.getCode())
                    .reasonMsg(StringUtils.defaultIfBlank(throwable.getMessage(), "授信进件失败")).build();
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 授信对象装换
     *
     * @param request
     * @return
     */
    private CreditApplyRequest convertCreidtApplyRequest(TcfqCreditApplyRequest request) {
        String channel = SystemConstant.TCFQ_ROUTENAME;
        String userId = request.getUserId();
        String applyNo = request.getApplyNo();
        String lawId = UuidUtil.randomUUID();

        TcfqUserBaseInfo userBaseInfo = request.getUserBaseInfo();
        TcfqIdentificationInfo identificationInfo = request.getIdentificationInfo();
        TcfqFaceInfo faceInfo = request.getFaceInfo();
        TcfqContactInfo contactInfo = request.getContactInfo();
        TcfqLocationInfo locationInfo = request.getLocationInfo();
        TcfqDeviceInfo deviceInfo = request.getDeviceInfo();
        TcfqMerchantInfo merchantInfo = request.getMerchantInfo();
        TcfqTrackingInfo trackingInfo = request.getTrackingInfo();
        TcfqExtendInfo extendInfo = request.getExtendInfo();
        TcfqMutualInfo mutualInfo = request.getMutualInfo();

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(identificationInfo.getName())
                .identificationNo(identificationInfo.getIdentificationNo())
                .mobile(userBaseInfo.getMobile())
                .auditMobile(userBaseInfo.getMobile())
                .educationEnum(ApplyEducationEnum.valueOf(userBaseInfo.getEducationEnum()))
                .marriageEnum(ApplyMarriageEnum.valueOf(userBaseInfo.getMarriageEnum()))
                .companyName(userBaseInfo.getCompanyName())
                .workType(WorkTypeEnum.valueOf("WORK" + userBaseInfo.getOccupationEnum()).getDesc())
                .residenceAddress(locationInfo.getLiveDetailAddress())
                .email(userBaseInfo.getEmail())
                .build();

        //身份证信息
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(identificationInfo.getIdentificationNo())
                .name(identificationInfo.getName())
                .identificationAddress(identificationInfo.getIdentificationAddress())
                .validDate(this.parseOcrValidDate(identificationInfo.getValidDate()))
                .nation(identificationInfo.getNation())
                .issueGroup(identificationInfo.getIssueGroup())
                .build();

        //人脸识别信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, lawId, CommonGraySwitch.CREDIT_CONFIG);
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .identifyScore(String.valueOf(faceInfo.getIdentifyScore()))
                .hackScore(faceInfo.getHackScore())
                .supplier(channelConfig.getCreditConfig().getSupplier())
                .build();

        // 定位信息
        String ip = locationInfo.getIp();
        LBSInfoReq lbsInfoReq = LBSInfoReq.builder()
                .province(locationInfo.getLiveAddressPro())
                .city(locationInfo.getLiveAddressCity())
                .countryTown(locationInfo.getLiveAddressArea())
                .detailAddress(locationInfo.getLiveDetailAddress())
                .ip(ip)
                .build();

        // 设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .brand(Optional.ofNullable(deviceInfo).map(it -> StringUtils.substring(it.getBrand(), 0, 39)).orElse(null))
                .osType(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getOsType).orElse(null))
                .model(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getModel).orElse(null))
                .imei(Optional.ofNullable(deviceInfo).map(it -> StringUtils.substring(it.getImei(), 0, 29)).orElse(null))
                .deviceId(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getDeviceId).orElse(null))
                .networkType(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getNetworkStatus).orElse(null))
                .idfaUuid(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getIdfaUuid).orElse(null))
                .clientMac(Optional.ofNullable(deviceInfo).map(TcfqDeviceInfo::getClientMac).orElse(null))
                .clientIp(ip)
                .channel(channel)
                .build();

        // 联系人
        ContactInfoReq contactInfoReq = null;
        if (contactInfo != null) {
            contactInfoReq = ContactInfoReq.builder()
                    .closeName(contactInfo.getCloseName())
                    .closeMobile(contactInfo.getCloseMobile())
                    .contactRelFst(StringUtils.isNotBlank(contactInfo.getCloseRelationship()) ? ContactRelationEnum.valueOf("RELATION" + contactInfo.getCloseRelationship()).getDesc() : null)
                    .commonName(contactInfo.getCommonName())
                    .commonMobile(contactInfo.getCommonMobile())
                    .contactRelSec(StringUtils.isNotBlank(contactInfo.getCommonRelationship()) ? ContactRelationEnum.valueOf("RELATION" + contactInfo.getCommonRelationship()).getDesc() : null)
                    .build();
        }


        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", request);

        //线下扩展信息
        ExtendInfoReq extendInfoReq = new ExtendInfoReq();
        extendInfoReq.setExtendMerchantInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendMerchantInfoReq(merchantInfo));
        extendInfoReq.setExtendTrackingInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendTrackingInfoReq(trackingInfo));
        extendInfoReq.setExtendOtherInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendOtherInfoReq(extendInfo));
        extendInfoReq.setExtendDeviceInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendDeviceInfoReq(deviceInfo));
        extendInfoReq.setExtendMutualInfoReq(ExtendInfoReqMapping.INSTANCE.toExtendMutualInfoReq(mutualInfo));

        return CreditApplyRequest.builder()
                .cuid(userId)
                .applyNo(applyNo)
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .extendData(extendData)
                .userId(userId)
                .channel(channel)
                .lawId(lawId)
                .extendInfoReq(extendInfoReq)
                .build();
    }

    private String parseOcrValidDate(String ocrDate) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(ocrDate), () -> new ParamConvertException("ocrDate Illegal"));
        String[] split = ocrDate.split("-");
        PreconditionUtil.checkArgument(split.length == 2, () -> new ParamConvertException("ocrDate Illegal"));
        String ocrValidDateStart = this.formatOcrValidDate(split[0]);
        String ocrValidDateEnd = this.formatOcrValidDate(split[1]);
        return ocrValidDateStart + "-" + ocrValidDateEnd;
    }

    @SneakyThrows
    private String formatOcrValidDate(String ocrDate) {
        if (StringUtils.isBlank(ocrDate)) {
            return null;
        }
        Date date;
        if (LONG_TERM_DESC.equals(ocrDate)) {
            date = DateUtil.parseDate(SECOND_DATE_FORMAT, LONG_TERM_VALUE);
        } else {
            date = DateUtil.parseDate(SECOND_DATE_FORMAT, ocrDate);
        }
        return DateUtil.formatDate(date, THIRD_DATE_FORMAT);
    }
}
