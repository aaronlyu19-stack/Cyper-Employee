package cn.caijiajia.channelcore.difference.aqy.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.aqy.constants.credit.ContactRelationEnum;
import cn.caijiajia.channelcore.difference.aqy.constants.credit.WorkTypeEnum;
import cn.caijiajia.channelcore.difference.aqy.conver.AqyGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.*;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit.AqyCreditApplyRequest;
import cn.caijiajia.channelcore.difference.aqy.entity.webvo.credit.AqyCreditResponse;
import cn.caijiajia.channelcore.difference.aqy.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.aqy.mapstruct.AqyExtendInfoReqMapping;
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

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;


/**
 * 授信请求参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.AQY_ROUTENAME, routeKey = "creditApply")
public class AqyCreditApplyConvertor extends AqyGroovyHttpConvertor {

    private static final String LONG_TERM_DESC = "长期";
    private static final String LONG_TERM_VALUE = "20991231";

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        AqyCreditApplyRequest creditApplyRequest = JSON.parseObject(requestBody, AqyCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        return this.convertCreidtApplyRequest(creditApplyRequest);
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("CreditResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            return AqyCreditResponse.builder().result(RespChannelCoreCode.STATUS_S.getCode()).build();
        }
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.CREDIT_ERROR.getCode().equals(reasonCode)) {
            // 系统异常
            return AqyCreditResponse.builder()
                    .result(RespChannelCoreCode.STATUS_U.getCode())
                    .reasonCode(reasonCode)
                    .reasonMsg(ChannelBusinessErrorEnum.CREDIT_ERROR.getMsg())
                    .build();
        }
        // 拒绝
        return AqyCreditResponse.builder().result(RespChannelCoreCode.STATUS_F.getCode()).reasonCode(reasonCode).reasonMsg(defaultResponseBody.getReasonMsg()).build();
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException || throwable instanceof ServiceException || throwable instanceof TerminationException) {
            return AqyCreditResponse.builder().result(RespChannelCoreCode.STATUS_U.getCode())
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
    private CreditApplyRequest convertCreidtApplyRequest(AqyCreditApplyRequest request) {
        String channel = SystemConstant.AQY_ROUTENAME;
        String userId = request.getUserId();
        String applyNo = request.getApplyNo();
        String lawId = UuidUtil.randomUUID();
        AqyUserBaseInfo userBaseInfo = request.getUserBaseInfo();
        AqyIdentificationInfo identificationInfo = request.getIdentificationInfo();
        AqyFaceInfo faceInfo = request.getFaceInfo();
        AqyContactInfo contactInfo = request.getContactInfo();
        // 定位信息
        AqyLocationInfo locationInfo = request.getLocationInfo();
        // 设备
        AqyDeviceInfo deviceInfo = request.getDeviceInfo();

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                // 客户姓名
                .name(identificationInfo.getName())
                // 身份证号
                .identificationNo(identificationInfo.getIdentificationNo())
                // 注册手机号
                .mobile(userBaseInfo.getMobile())
                // 手机号码
                .auditMobile(userBaseInfo.getMobile())
                // 学历
                .educationEnum(ApplyEducationEnum.valueOf(userBaseInfo.getEducationEnum()))
                // 婚姻
                .marriageEnum(ApplyMarriageEnum.valueOf(userBaseInfo.getMarriageEnum()))
                // 公司名称
                .companyName(userBaseInfo.getCompanyName())
                // 职业
                .workType(WorkTypeEnum.valueOf("WORK" + userBaseInfo.getOccupationEnum()).getDesc())
                // 家庭住址
                .residenceAddress(locationInfo.getLiveDetailAddress())
                // 邮箱
                .email(userBaseInfo.getEmail())
                .build();

        //身份证信息
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                // 身份证号
                .identificationNo(identificationInfo.getIdentificationNo())
                // 身份证-姓名
                .name(identificationInfo.getName())
                // 身份证-户籍地址
                .identificationAddress(identificationInfo.getIdentificationAddress())
                // 身份证-有效期限
                .validDate(this.parseOcrValidDate(identificationInfo.getValidDate()))
                // 身份证-民族
                .nation(identificationInfo.getNation())
                // 身份证-签发机关
                .issueGroup(identificationInfo.getIssueGroup())
                .build();

        //人脸识别信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, lawId, CommonGraySwitch.CREDIT_CONFIG);
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                // 人脸识别-识别分数
                .identifyScore(String.valueOf(faceInfo.getIdentifyScore()))
                // 人脸识别-识别结果
                .identifyResult(String.valueOf(faceInfo.getIdentifyResult()))
                // 人脸识别-HACK评分
                .hackScore(faceInfo.getHackScore())
                // 人脸识别-供应商
                .supplier(channelConfig.getCreditConfig().getSupplier())
                .build();

        // 定位信息
        String ip = deviceInfo.getIp();
        LBSInfoReq lbsInfoReq = LBSInfoReq.builder()
                // 居住地址-省liveAddressCity
                .province(locationInfo.getLiveAddressPro())
                // 居住地址-市
                .city(locationInfo.getLiveAddressCity())
                // 居住地址-区
                .countryTown(locationInfo.getLiveAddressArea())
                // 居住-详细地址
                .detailAddress(locationInfo.getLiveDetailAddress())
                .ip(ip)
                // 定位-经度
                .meridian(locationInfo.getMeridian())
                // 定位-纬度
                .parallel(locationInfo.getParallel())
                .build();

        // 设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                // 手机品牌
                .brand(Optional.ofNullable(deviceInfo).map(it -> StringUtils.substring(it.getBrand(), 0, 39)).orElse(null))
                // 设备类型
                .osType(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getOsType).orElse(null))
                // 手机型号
                .model(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getModel).orElse(null))
                // mac地址
                .clientMac(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getMac).orElse(null))
                // 手机imei
                .imei(Optional.ofNullable(deviceInfo).map(it -> StringUtils.substring(it.getImei(), 0, 29)).orElse(null))
                // 手机imsi
                .imsi(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getImsi).orElse(null))
                // 手机序列号
                .deviceId(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getDeviceId).orElse(null))
                // 手机androidId
                .androidId(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getAndroidId).orElse(null))
                // 网络状态 wifi/4g/3g/2g
                .networkType(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getNetworkStatus).orElse(null))
                .clientIp(ip)
                // 渠道
                .channel(channel)
                // 系统版本号
                .osVersion(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getClientOsVersion).orElse(null))
                // 是否为模拟器
                .isVirtual(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getIsEmulator).orElse(null))
                // 是否有过root行为
                .isRoot(Optional.ofNullable(deviceInfo).map(AqyDeviceInfo::getHasRoot).orElse(null))
                .build();

        // 联系人
        ContactInfoReq contactInfoReq = null;
        if (contactInfo != null) {
            contactInfoReq = ContactInfoReq.builder()
                    // 联系人1姓名
                    .closeName(contactInfo.getCloseName())
                     // 联系人1手机号
                    .closeMobile(contactInfo.getCloseMobile())
                     // 联系人1关系
                    .contactRelFst(StringUtils.isNotBlank(contactInfo.getCloseRelationship()) ? ContactRelationEnum.valueOf("RELATION" + contactInfo.getCloseRelationship()).getDesc() : null)
                    // 联系人2姓名
                    .commonName(contactInfo.getCommonName())
                    // 联系人2手机号
                    .commonMobile(contactInfo.getCommonMobile())
                    // 联系人2关系
                    .contactRelSec(StringUtils.isNotBlank(contactInfo.getCommonRelationship()) ? ContactRelationEnum.valueOf("RELATION" + contactInfo.getCommonRelationship()).getDesc() : null)
                    // 通讯录个数
                    .contactsCount(contactInfo.getContactCnt())
                    .build();
        }

        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", request);
        //线下扩展信息
        ExtendInfoReq extendInfoReq = new ExtendInfoReq();
        // 设备信息
        extendInfoReq.setExtendDeviceInfoReq(AqyExtendInfoReqMapping.INSTANCE.toExtendDeviceInfoReq(deviceInfo));

        return CreditApplyRequest.builder()
                .cuid(userId)
                .applyNo(applyNo)
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .userId(userId)
                .channel(channel)
                .lawId(lawId)
                .extendData(extendData)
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
