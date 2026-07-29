package cn.caijiajia.channelcore.difference.jingdong.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.constants.enums.OccupationType;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongCreditApplyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.credit.JingdongCreditApplyResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.JdRelationType;
import cn.caijiajia.channelcore.entity.webvo.CommonExtendInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "creditApply")
public class JingdongCreditApplyConvert extends JingdongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;


    @Override
    public Request convertorToRequest(Object obj) {
        JingdongCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), JingdongCreditApplyRequest.class);
        ValidateUtil.validate(validator, creditApplyRequest);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		MD5Util.md5Hex(Optional.ofNullable(creditApplyRequest).map(JingdongCreditApplyRequest::getUserInfo)
        				.map(JingdongCreditApplyRequest.UserInfo::getCertNo).orElse("")));
        /////渠道方要求幂等
        JingdongCreditApplyResponse response = new JingdongCreditApplyResponse();
        String channel = HttpReqContextLocal.getChannel();
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditApplyRequest.getApplyNo(), channel);
        if (userApplyLog != null) {
            logger.warn("JD重复提交授信幂等返回受理，serial：{}", creditApplyRequest.getApplyNo());
            response.setMhtApplyNo(userApplyLog.getLawId());
            response.setApplyNo(userApplyLog.getSerial());
            response.setCheckStatus(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())?"FAILURE":"PROCESSING");
            throw new TerminationException(response);
        }
        CreditApplyRequest applyRequest = convertCreidtApplyRequest(creditApplyRequest);
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        JingdongCreditApplyResponse response = new JingdongCreditApplyResponse();
        Map<String, Object> facts = (Map<String, Object>) HttpReqContextLocal.getArgs().get("facts");
        CreditApplyRequest creditApplyRequest = FactsUtils.getFactsObj(facts, "creditApplyRequest", new TypeToken<CreditApplyRequest>() {
        });
        response.setMhtApplyNo(facts.get("lawId").toString());
        response.setApplyNo(creditApplyRequest.getApplyNo());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            response.setCheckStatus("PROCESSING");
        } else if (bizFlowReturnNull(responseBody)) {
            // 本次处理的原因是：线上pod重启导致业务流没有立即执行，返回为空，导致授信申请返回为失败；等到业务流重新执行时，授信成功，回调渠道授信成功；
            // 业务流返回为空，默认返回处理中；
            response.setCheckStatus("PROCESSING");
        } else {
            response.setCheckStatus("FAILURE");
            // INV00001  较为模糊的失败原因
            response.setBizCode("INV00001");
            response.setBizMsg(responseBody.getReasonMsg());
        }
        return response;
    }

    private boolean bizFlowReturnNull(DefaultResponseBody responseBody) {
        CommonExtendInfo commonExtendInfo = responseBody.getExtendInfo();
        if (commonExtendInfo == null) {
            return false;
        }
        return Indicator.isTrue(commonExtendInfo.getBizFlowReturnNull());
    }

    private CreditApplyRequest convertCreidtApplyRequest(JingdongCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        JingdongCreditApplyRequest.UserInfo userInfo = request.getUserInfo();
        //身份证信息
        JingdongCreditApplyRequest.OcrInfo ocrInfo = request.getOcrInfo();
        //扩展信息
        Map<String, Object> extendInfo =  new HashMap<>();
        extendInfo.put("originRequest",request);
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(userInfo.getUsername())
                .identificationNo(userInfo.getCertNo())
                .mobile(userInfo.getUserTel())
                .auditMobile(userInfo.getUserTel())
                .educationEnum(this.getEducation(userInfo.getEducation()))
                .marriageEnum(this.getMarriage(userInfo.getMarriage()))
                .companyName(userInfo.getUnitName())
//                .provinceForCompany(basicInfo.getCompanyProvince())
//                .cityForCompany(basicInfo.getCompanyCity())
//                .countryTownForCompany(basicInfo.getCompanyDistrict())
                .workType(this.getWokeType(userInfo.getProfession()))
                .residenceAddress(userInfo.getHomeAddressDetail())
//                .birthDay(ocrInfo.getBirthday())
                .sex(ocrInfo.getSex())
                .build();

        //身份证信息
        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(ocrInfo.getIdNumber())
                .name(ocrInfo.getName())
                .identificationAddress(ocrInfo.getAddress())
                .validDate(ocrInfo.getValidDate().replaceAll("_","-"))
                .nation(ocrInfo.getEthnicGroups())
                .issueGroup(ocrInfo.getSignPlace())
                .build();

        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .supplier(channelParam.getString("supplier"))
                .build();

        //联系人信息
        ContactInfoReq contactInfoBO = this.convertContactInfo(userInfo.getEmergList());

        // 设备信息 --> 京东无设备信息
//        DeviceInfoReq deviceInfoBO = DeviceInfoReq.builder()
//                .brand(otherCreditInfo.getMpManufacturer())
//                .osType(otherCreditInfo.getMpSysType())
//                .model(otherCreditInfo.getDeviceModel())
//                .imei(otherCreditInfo.getImei())
//                .deviceId(otherCreditInfo.getDeviceNo())
//                .imsi(otherCreditInfo.getSim())
//                .idfaUuid(otherCreditInfo.getIdfa())
//                .idfv(otherCreditInfo.getIdfv())
//                .networkType(otherCreditInfo.getNetworkMode())
//                .osVersion(otherCreditInfo.getSysVersion())
//                .channel(channel)
//                .build();

        // 定位信息
        LBSInfoReq lbsInfoBO=LBSInfoReq.builder()
                .province(userInfo.getHomeAddressProvince())
                .city(userInfo.getHomeAddressCity())
                .countryTown(userInfo.getHomeAddressArea())
//                .ip(otherCreditInfo.getExternalNetworkIp())
                .detailAddress(userInfo.getHomeAddressDetail())
                .build();

        return CreditApplyRequest.builder()
                .cuid(userInfo.getUserId())
                .applyNo(request.getApplyNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .contactInfoBO(contactInfoBO)
//                .deviceInfoBO(deviceInfoBO)
                .lbsInfoBO(lbsInfoBO)
                .extendData(extendInfo)
                .build();

    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        //幂等异常捕捉
        if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            return (JingdongCreditApplyResponse)se.getResponse();
        }
        return super.exceptionConvert(throwable);
    }


    private ContactInfoReq convertContactInfo(List<JingdongCreditApplyRequest.EmergInfo> otherCreditInfos) {
        ContactInfoReq.ContactInfoReqBuilder builder=ContactInfoReq.builder();
        if(CollectionUtils.isNotEmpty(otherCreditInfos)){
             builder.closeName(otherCreditInfos.get(0).getEmergName())
                    .closeMobile(otherCreditInfos.get(0).getEmergTel())
                    .contactRelFst(this.getContactRel(otherCreditInfos.get(0).getEmergRelation()))
                    .commonName(otherCreditInfos.size()>1?otherCreditInfos.get(1).getEmergName():"")
                    .commonMobile(otherCreditInfos.size()>1?otherCreditInfos.get(1).getEmergTel():"")
                    .contactRelSec(this.getContactRel(otherCreditInfos.size()>1?otherCreditInfos.get(1).getEmergRelation():""));
        }
        return builder.build();
    }


    /**
     *
     * PARENT   父母
     * SPOUSE    配偶
     * CHILDREN   子女
     * KINSMAN   亲戚
     * CLASSMATE  同学
     * COLLEAGUE   同事
     * FRIEND   朋友
     * */
    public String getContactRel(String relation){
        return JdRelationType.relationShipConvert(relation).name();
    }

    /**
     *  MIDDLESCHOOL   初中
     *  HIGHSCHOOL 高中/中专
     *  JUNIORCOLLEGE 大专
     *  UNDERGRADUATE 本科
     *  MASTER 硕士
     *  DOCTOR  博士及以上
     *  OTHERS 其他
     *
     * **/
    public ApplyEducationEnum getEducation(String education){
        if(StringUtils.isEmpty(education)){
            return null;
        }
        switch (education){
            case "HIGHSCHOOL":
                return ApplyEducationEnum.SECONDARY;
            case "JUNIORCOLLEGE":
                return ApplyEducationEnum.JUNIOR_COLLEGE;
            case "UNDERGRADUATE":
                return ApplyEducationEnum.UNDERGRADUATE;
            case "MASTER":
                return ApplyEducationEnum.POSTGRADUATE;
            case "DOCTOR":
                return ApplyEducationEnum.DOCTOR;
            default:
                return ApplyEducationEnum.JUNIOR_SCHOOL;
        }
    }

    /**
     UNMARRIED
     未婚

     MARRIED
     已婚

     MARRIED_CHILD
     已婚有子女

     MARRIED_NO_CHILD
     已婚无子女

     DIVORCE
     离婚

     WIDOWED
     丧偶
     * **/
    public ApplyMarriageEnum getMarriage(String marriage){
        if(StringUtils.isEmpty(marriage)){
            return null;
        }
        switch (marriage){
            case "MARRIED":
                return ApplyMarriageEnum.MARRIAGED;
            case "UNMARRIED":
                return ApplyMarriageEnum.UN_MARRIAGED;
            default:
                return ApplyMarriageEnum.OTHERS;
        }
    }


    /**
     *
     *             PROFESSION_001   国家机关、党群组织、企业、事业单位人员
     *             PROFESSION_002   专业技术人员
     *             PROFESSION_003    办事人员和有关人员
     *             PROFESSION_004   商业、服务业人员
     *             PROFESSION_005    农、林、牧、渔、水利业生产人员
     *             PROFESSION_006    生产、运输设备操作人员及有关人员
     *             PROFESSION_007     其他从业人员
     *
     * */
    public String getWokeType(String industry){
        if(StringUtils.isEmpty(industry)){
            return null;
        }
        switch (industry){
            case "PROFESSION_001":
                return OccupationType.EXECUTIVES.name();
            case "PROFESSION_002":
                return OccupationType.PROFESSIONALS.name();
            case "PROFESSION_003":
                return OccupationType.CLERICA_STAFF.name();
            case "PROFESSION_004":
                return OccupationType.SALES_OR_SERVICE_WORKERS.name();
            case "PROFESSION_005":
                return OccupationType.AGRICULTURAL_WORKERS.name();
            case "PROFESSION_006":
                return OccupationType.OPERATORS_OR_DRIVERS.name();
            default:
                return OccupationType.OTHERS.name();
        }
    }

}
