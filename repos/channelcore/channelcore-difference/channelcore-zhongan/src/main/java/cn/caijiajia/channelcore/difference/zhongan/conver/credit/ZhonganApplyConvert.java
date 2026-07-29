package cn.caijiajia.channelcore.difference.zhongan.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.zhongan.conver.ZhonganGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganApplyResponse;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit.ZhonganCreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant.RouteName_Code;


@HttpHandlerConvertor(routeName = RouteName_Code, routeKey = "creditApply")
public class ZhonganApplyConvert extends ZhonganGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        ZhonganCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), ZhonganCreditApplyRequest.class);
        ValidateUtil.validate(validator, creditApplyRequest);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		MD5Util.md5Hex(Optional.ofNullable(creditApplyRequest).map(ZhonganCreditApplyRequest::getCertiNo).orElse("")));
        /////渠道方要求幂等
        ZhonganApplyResponse response = new ZhonganApplyResponse();
        String channel = HttpReqContextLocal.getChannel();
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditApplyRequest.getOuterCreditApplyNo(), channel);
        if (userApplyLog != null) {
            logger.warn("众安重复提交授信幂等返回受理，serial：{}", creditApplyRequest.getOuterCreditApplyNo());
            response.setOuterCreditApplyNo(userApplyLog.getSerial());
            response.setStatus("1");
            throw new TerminationException(response);
        }
        return convertCreidtApplyRequest(creditApplyRequest);
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        ZhonganApplyResponse response = new ZhonganApplyResponse();
        Map<String, Object> facts = (Map<String, Object>) HttpReqContextLocal.getArgs().get("facts");
        CreditApplyRequest creditApplyRequest = FactsUtils.getFactsObj(facts,"creditApplyRequest",new TypeToken<CreditApplyRequest>() {});
        response.setOuterCreditApplyNo(creditApplyRequest.getApplyNo());
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            response.setStatus("1");
        } else {
            //同步拒绝码
            response.setStatus("2");
            response.setResultCode(responseBody.getReasonCode());
            response.setResultMsg(responseBody.getReasonMsg());
        }
        ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
        zhonganResponseBody.setResult(response);
        return zhonganResponseBody;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        //幂等异常捕捉
        if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            ZhonganApplyResponse zhonganApplyResponse=(ZhonganApplyResponse)se.getResponse();
            ZhonganResponseBody zhonganResponseBody = new ZhonganResponseBody();
            zhonganResponseBody.setResult(zhonganApplyResponse);
            return zhonganResponseBody;
        }
        return super.exceptionConvert(throwable);
    }

    private CreditApplyRequest convertCreidtApplyRequest(ZhonganCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(RouteName_Code);
        ZhonganCreditApplyRequest.OtherCreditInfo otherCreditInfo =request.getOtherCreditInfo();
        //扩展信息
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put("originRequest",request);
        JSONObject channelParams=new JSONObject();
        channelParams.put("creditApplyTime",request.getCreditApplyTime());
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(request.getName())
                .identificationNo(request.getCertiNo())
                .mobile(request.getMobile())
                .auditMobile(request.getMobile())
                .educationEnum(this.getEducation(String.valueOf(otherCreditInfo.getFilledDegree())))
                .marriageEnum(this.getMarriage(String.valueOf(otherCreditInfo.getMarriage())))
                .companyName(otherCreditInfo.getCompanyName())
                .provinceForCompany(otherCreditInfo.getCompanyAddrProvince())
                .cityForCompany(otherCreditInfo.getCompanyAddrCity())
                .countryTownForCompany(otherCreditInfo.getCompanyAddrArea())
                .workType(this.getWokeType(otherCreditInfo.getIndustry()))
                .residenceAddress(otherCreditInfo.getContactAddress())
                .birthDay(request.getOcrInfoDto().getBirthday())
                .sex(request.getOcrInfoDto().getGender())
                .build();

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(request.getCertiNo())
                .name(request.getName())
                .identificationAddress(request.getOcrInfoDto().getAddress())
                .validDate(request.getOcrInfoDto().getValidPeriodBegin().replaceAll("-",".")+"-"
                        +request.getOcrInfoDto().getValidPeriodEnd().replaceAll("-","."))
                .nation(request.getOcrInfoDto().getNation())
                .issueGroup(request.getOcrInfoDto().getIssuedBy())
                .build();

        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .supplier(channelParam.getString("supplier"))
                .build();

        //联系人信息
        ContactInfoReq contactInfoBO = this.convertContactInfo(otherCreditInfo);

        // 设备信息
        DeviceInfoReq deviceInfoBO = DeviceInfoReq.builder()
                .brand(otherCreditInfo.getMpManufacturer())
                .osType(otherCreditInfo.getMpSysType())
                .model(otherCreditInfo.getDeviceModel())
                .imei(otherCreditInfo.getImei())
                .deviceId(otherCreditInfo.getDeviceNo())
                .imsi(otherCreditInfo.getSim())
                .idfaUuid(otherCreditInfo.getIdfa())
                .idfv(otherCreditInfo.getIdfv())
                .networkType(otherCreditInfo.getNetworkMode())
                .osVersion(otherCreditInfo.getSysVersion())
                .channel(channel)
                .build();

        // 定位信息
        LBSInfoReq lbsInfoBO=LBSInfoReq.builder()
                .province(otherCreditInfo.getContactProvince())
                .city(otherCreditInfo.getContactCity())
                .countryTown(otherCreditInfo.getContactArea())
                .ip(otherCreditInfo.getExternalNetworkIp())
                .detailAddress(otherCreditInfo.getContactAddress())
                .build();

        return CreditApplyRequest.builder()
                .cuid(request.getThirdUserNo())
                .applyNo(request.getOuterCreditApplyNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .contactInfoBO(contactInfoBO)
                .deviceInfoBO(deviceInfoBO)
                .lbsInfoBO(lbsInfoBO)
                .extendData(extendInfo)
                .channelParams(channelParams)
                .build();

    }


    private ContactInfoReq convertContactInfo(ZhonganCreditApplyRequest.OtherCreditInfo otherCreditInfo) {
        return ContactInfoReq.builder()
                .closeName(otherCreditInfo.getContact1Name())
                .closeMobile(otherCreditInfo.getContact1Mobile())
                .contactRelFst(this.getContactRel(otherCreditInfo.getContact1Relation()))
                .commonName(otherCreditInfo.getContact2Name())
                .commonMobile(otherCreditInfo.getContact2Mobile())
                .contactRelSec(this.getContactRel(otherCreditInfo.getContact1Relation()))
                .build();

    }


    /**
     * 1	父母
     * 2	配偶
     * 3	子女
     * 4	其他亲戚
     * 5	同事
     * 6	朋友
     *
     * **/
    private String getContactRel(String relation){
        switch (relation){
            case "1":
                return "父母";
            case "2":
                return "夫妻";
            case "3":
                return "家人";
            default:
                return "其他";
        }
    }

    /**
     * 1	高中/中专
     * 2	大专
     * 3	本科
     * 4	研究生
     * 5	其他
     * **/
    private ApplyEducationEnum getEducation(String education){
        if(StringUtils.isEmpty(education)){
            return ApplyEducationEnum.JUNIOR_SCHOOL;
        }
        switch (education){
            case "1":
                return ApplyEducationEnum.SECONDARY;
            case "2":
                return ApplyEducationEnum.JUNIOR_COLLEGE;
            case "3":
                return ApplyEducationEnum.UNDERGRADUATE;
            case "4":
                return ApplyEducationEnum.POSTGRADUATE;
            default:
                return ApplyEducationEnum.JUNIOR_SCHOOL;
        }
    }

    /**
     * 1	已婚
     * 2	未婚
     * 3	离异
     * 4	丧偶
     * **/
    private ApplyMarriageEnum getMarriage(String marriage){
        switch (marriage){
            case "1":
                return ApplyMarriageEnum.MARRIAGED;
            case "2":
                return ApplyMarriageEnum.UN_MARRIAGED;
            default:
                return ApplyMarriageEnum.OTHERS;
        }
    }

    /**
     * 1	父母
     * 2	配偶
     * 3	子女
     * 4	其他亲戚
     * 5	同事
     * 6	朋友
     *
     * **/
    private String getWokeType(String industry){
        if(StringUtils.isEmpty(industry)){
            return "其他";
        }
        switch (industry){
            case "1":
                return "机关事业单位";
            case "2":
                return "金融/医疗/教育/科研";
            case "3":
                return "私营业主/个体户";
            case "4":
                return "建筑/制造/运输邮储";
            case "5":
                return "批发零售/服务";
            case "6":
                return "自由职业";
            case "7":
                return "其他";
            default:
                return "其他";
        }
    }




}
