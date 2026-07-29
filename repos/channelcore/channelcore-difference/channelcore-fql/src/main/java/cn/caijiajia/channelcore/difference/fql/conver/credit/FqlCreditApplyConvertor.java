package cn.caijiajia.channelcore.difference.fql.conver.credit;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.fql.constants.credit.*;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.ExtendInfo;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlCreditApplyRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.credit.FqlCreditResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.difference.fql.mapstruct.FqlExtendInfoReqMapping;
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
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;
import static cn.caijiajia.channelcore.utils.DateUtil.THIRD_DATE_FORMAT;


/**
 * 授信请求参数转换
 */
@HttpHandlerConvertor(routeName = SystemConstant.FQL_ROUTENAME, routeKey = "creditApply")
public class FqlCreditApplyConvertor extends FqlGroovyHttpConvertor {

    private static final String LONG_TERM_DESC = "长期";
    private static final String LONG_TERM_VALUE = "20991231";
    private static final String FQL_OPEN_ID = "fql_openId";

    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        FqlCreditApplyRequest creditApplyRequest = JSON.parseObject(requestBody, FqlCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        String extendInfoStr = creditApplyRequest.getExtendInfo();
        String selectInfoStr = creditApplyRequest.getSelectInfo();
        if(StringUtils.isNotBlank(extendInfoStr)){
            ExtendInfo extendInfo1 = JSON.parseObject(extendInfoStr, ExtendInfo.class);
            ValidateUtil.validate(extendInfo1);
            creditApplyRequest.setExtendInfoObj(extendInfo1);
        }
        if(StringUtils.isNotBlank(selectInfoStr)){
            FqlCreditApplyRequest.SelectInfo selectInfo = JSON.parseObject(selectInfoStr, FqlCreditApplyRequest.SelectInfo.class);
            ValidateUtil.validate(selectInfo);
            creditApplyRequest.setSelectInfoObj(selectInfo);
        }

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(FQL_OPEN_ID, creditApplyRequest.getOpenId());


        return this.convertCreidtApplyRequest(creditApplyRequest);
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        PreconditionUtil.checkArgument(obj instanceof DefaultResponseBody, () -> new ParamConvertException("CreditResponse Illegal"));
        DefaultResponseBody defaultResponseBody = (DefaultResponseBody) obj;
        String openId = (String) HttpReqContextLocal.getArgs().get(FQL_OPEN_ID);
        // 授信中的将流水返回
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(openId, SystemConstant.FQL_ROUTENAME);
        String creditFlowId = Optional.ofNullable(userApplyLog).map(UserApplyLog::getLawId).orElse(null);
        FqlCreditResponse fqlCreditResponse = new FqlCreditResponse();
        fqlCreditResponse.setCreditFlowId(creditFlowId);
        // 成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(defaultResponseBody.getResult())) {
            fqlCreditResponse.setIsApplySuccess(FqlApplySuccessEnum.SUCCESS.getValue());
            return fqlCreditResponse;
        }
        fqlCreditResponse.setIsApplySuccess(FqlApplySuccessEnum.FAIL.getValue());
        // 流程异常
        String reasonCode = defaultResponseBody.getReasonCode();
        if (ChannelBusinessErrorEnum.CREDIT_ERROR.getCode().equals(reasonCode)) {
            fqlCreditResponse.setApplyFailedReason(ChannelBusinessErrorEnum.CREDIT_ERROR.getMsg());
            // 系统异常
            return fqlCreditResponse;
        }
        fqlCreditResponse.setApplyFailedReason(defaultResponseBody.getReasonMsg());
        // 拒绝
        return fqlCreditResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        if (throwable instanceof BizException || throwable instanceof ServiceException || throwable instanceof TerminationException) {
            FqlCreditResponse fqlCreditResponse = new FqlCreditResponse();
            fqlCreditResponse.setIsApplySuccess(FqlApplySuccessEnum.FAIL.getValue());
            fqlCreditResponse.setApplyFailedReason(StringUtils.defaultIfBlank(throwable.getMessage(), "授信进件失败"));
            return fqlCreditResponse;
        }
        return super.exceptionConvert(throwable);
    }

    /**
     * 授信对象装换
     *
     * @param request
     * @return
     */
    private CreditApplyRequest convertCreidtApplyRequest(FqlCreditApplyRequest request) {
        String channel = SystemConstant.FQL_ROUTENAME;
        String userId = request.getOpenId();
        String applyNo = request.getOpenId();
        String lawId = UuidUtil.uuid();
        ExtendInfo extendInfo = request.getExtendInfoObj();
        // 刷脸信息
        ExtendInfo.Face face = extendInfo.getFace();
        // ocr信息
        ExtendInfo.Ocr ocr = extendInfo.getOcr();
        // 风控数据
        ExtendInfo.SecurityParam securityParam = extendInfo.getSecurityParam();
        // 补充信息
        ExtendInfo.Supplement supplement = extendInfo.getSupplement();
        // 联系人列表
        List<ExtendInfo.Contact> contactList = extendInfo.getContactList();
        // 婚姻情况编号
        String maritalStatus = "";
        // 职业
        String occupation = "";
        if (Objects.nonNull(supplement)) {
            maritalStatus = supplement.getMaritalStatus();
            occupation = supplement.getOccupation();
        }
        FqlApplyEducationEnum resolve = FqlApplyEducationEnum.resolve(request.getCollegeLevel());
        FqlMaritalStatusEnum fqlMaritalStatusEnum = FqlMaritalStatusEnum.resolve(maritalStatus);
        FqlWorkTypeEnum occupationEnum = FqlWorkTypeEnum.resolve(occupation);

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                // 客户姓名
                .name(request.getName())
                // 身份证号
                .identificationNo(request.getCreditId())
                // 注册手机号
                .mobile(request.getMobile())
                // 手机号码
                .auditMobile(request.getMobile())
                // 学历
                .educationEnum(Objects.nonNull(resolve) ? resolve.getApplyEducationEnum() : null)
                // 婚姻
                .marriageEnum(Objects.nonNull(fqlMaritalStatusEnum) ? fqlMaritalStatusEnum.getMarriageEnum() : null)
                // 公司名称
                .companyName(supplement.getCompany())
                // 职业
                .workType(Objects.nonNull(occupationEnum) ? occupationEnum.getDesc() : null)
                // 家庭住址
                .residenceAddress(supplement.getLiveAddress())
                // 邮箱
                .email(supplement.getEmail())
                .build();

        ImageInfoReq idCardFront = new ImageInfoReq();
        idCardFront.setFilePath(ocr.getCreditFrontUrl());
        ImageInfoReq idCardBack = new ImageInfoReq();
        idCardBack.setFilePath(ocr.getCreditBackUrl());

        //身份证信息
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                // 身份证号
                .identificationNo(request.getCreditId())
                // 身份证-姓名
                .name(request.getName())
                // 身份证-户籍地址
                .identificationAddress(ocr.getAddress())
                // 身份证-有效期限
                .validDate(this.parseOcrValidDate(ocr.getValidDateBegin() + "-" + ocr.getValidDateEnd()))
                // 身份证-民族
                .nation(ocr.getNation())
                // 身份证-签发机关
                .issueGroup(ocr.getAgency())
                // 身份证正面照
                .idCardFront(idCardFront)
                // 身份证反面照
                .idCardBack(idCardBack)
                .build();

        //人脸识别信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfig(channel, lawId, CommonGraySwitch.CREDIT_CONFIG);
        FqlFaceVerifyResultEnum verifyResult = FqlFaceVerifyResultEnum.resolve(face.getVerifyResult());
        ImageInfoReq facePhoto = null;
        if (Objects.nonNull(verifyResult) && verifyResult.getFlag()) {
            facePhoto = new ImageInfoReq();
            facePhoto.setFilePath(face.getImageBest());
        }
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                // 人脸识别-识别分数
                .identifyScore(String.valueOf(face.getConfidence()))
                // 人脸识别-识别结果
                .identifyResult(Objects.nonNull(verifyResult) ? verifyResult.getDesc() : null)
                // 人脸识别-HACK评分
//                .hackScore(faceInfo.getHackScore())
                // 人脸识别-供应商
                .supplier(channelConfig.getCreditConfig().getSupplier())
                // 照片 -大头照
                .facePhoto(facePhoto)
                .build();

        boolean securityParamNonNull = Objects.nonNull(securityParam);
        // 经度
        String longitude = null;
        // 纬度
        String latitude = null;
        if (securityParamNonNull) {
            ExtendInfo.PositionInfo positionInfo = securityParam.getPositionInfo();
            if (Objects.nonNull(positionInfo)) {
                longitude = positionInfo.getLongitude();
                latitude = positionInfo.getLatitude();
            }
        }
        String ip = securityParamNonNull ? securityParam.getIpAddress() : null;
        LBSInfoReq lbsInfoReq = LBSInfoReq.builder()
                // 居住地址-省liveAddressCity
                .province(supplement.getLiveProvince())
                // 居住地址-市
                .city(supplement.getLiveCity())
                // 居住地址-区
                .countryTown(supplement.getLiveCounty())
                // 居住-详细地址
                .detailAddress(supplement.getLiveAddress())
                .ip(ip)
                // 定位-经度
                .meridian(longitude)
                // 定位-纬度
                .parallel(latitude)
                .build();
        String equipmentType = Optional.ofNullable(securityParam).map(ExtendInfo.SecurityParam::getEquipmentType).orElse("");

        // 设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                // 手机品牌
                .brand(Optional.ofNullable(securityParam).map(it -> StringUtils.substring(it.getModel(), 0, 39)).orElse(null))
                // 设备类型
                .osType(Optional.ofNullable(FqlEquipmentTypeEnum.resolve(equipmentType)).map(FqlEquipmentTypeEnum::getDesc).orElse(null))
                // 手机型号
                .model(Optional.ofNullable(securityParam).map(it -> StringUtils.substring(it.getModel(), 0, 39)).orElse(null))
                // mac地址
//                .clientMac(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getMac).orElse(null))
                // 手机imei
//                .imei(Optional.ofNullable(deviceInfo).map(it -> StringUtils.substring(it.getImei(), 0, 29)).orElse(null))
                // 手机imsi
//                .imsi(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getImsi).orElse(null))
                // 手机序列号
//                .deviceId(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getDeviceId).orElse(null))
                // 手机androidId
//                .androidId(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getAndroidId).orElse(null))
                // 网络状态 wifi/4g/3g/2g
//                .networkType(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getNetworkStatus).orElse(null))
                .clientIp(ip)
                // 渠道
                .channel(channel)
                // 系统版本号
                .osVersion(Optional.ofNullable(securityParam).map(ExtendInfo.SecurityParam::getOsVersion).orElse(null))
                // 是否为模拟器
//                .isVirtual(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getIsEmulator).orElse(null))
                // 是否有过root行为
//                .isRoot(Optional.ofNullable(deviceInfo).map(FqlDeviceInfo::getHasRoot).orElse(null))
                .build();

        // 联系人
        ContactInfoReq contactInfoReq = null;
        if (!CollectionUtils.isEmpty(contactList)) {
            contactInfoReq = ContactInfoReq.builder()
                    // 联系人1姓名
                    .closeName(contactList.get(0).getName())
                    // 联系人1手机号
                    .closeMobile(contactList.get(0).getMobile())
                    // 联系人1关系
                    .contactRelFst(contactList.get(0).getRelation())
                    // 联系人2姓名
                    .commonName(contactList.size() > 1 ? contactList.get(1).getName() : null)
                    // 联系人2手机号
                    .commonMobile(contactList.size() > 1 ? contactList.get(1).getMobile() : null)
                    // 联系人2关系
                    .contactRelSec(contactList.size() > 1 ? contactList.get(1).getRelation() : null)
                    // 通讯录个数
//                    .contactsCount(contactInfo.getContactCnt ())
                    .build();
        }

        //扩展信息
        Map<String, Object> extendData = new HashMap<>();
        extendData.put("originRequest", request);
        //线下扩展信息
        ExtendInfoReq extendInfoReq = new ExtendInfoReq();
        // 设备信息
        extendInfoReq.setExtendDeviceInfoReq(FqlExtendInfoReqMapping.INSTANCE.toExtendDeviceInfoReq(deviceInfoReq));

        JSONObject channelParams=new JSONObject();
        if(Objects.nonNull(request.getExtendInfoObj()) && StringUtils.isNotBlank(request.getExtendInfoObj().getUserClass())){
            channelParams.put("r_channelecore_fql_userLevel_mark",request.getExtendInfoObj().getUserClass());
        }else{
            channelParams.put("r_channelecore_fql_userLevel_mark","");
        }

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
                .extendInfoReq(extendInfoReq)
                .channelParams(channelParams)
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
            date = DateUtil.parseDate(THIRD_DATE_FORMAT, ocrDate);
        }
        return DateUtil.formatDate(date, THIRD_DATE_FORMAT);
    }


}
