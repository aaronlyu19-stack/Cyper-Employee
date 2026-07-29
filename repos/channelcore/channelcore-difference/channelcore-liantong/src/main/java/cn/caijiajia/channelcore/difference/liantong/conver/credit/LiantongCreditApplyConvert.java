package cn.caijiajia.channelcore.difference.liantong.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.difference.liantong.constants.LiantongSystemConstant;
import cn.caijiajia.channelcore.difference.liantong.conver.LiantongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongInDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.LiantongOutDTO;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongCreditApplyRequest;
import cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit.LiantongCreditApplyResponse;
import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.*;


@HttpHandlerConvertor(routeName = LiantongSystemConstant.RouteName_Code, routeKey = "creditApply")
public class LiantongCreditApplyConvert extends LiantongGroovyHttpConvertor {
    @Resource
    private CommonService commonService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private IFileTransferService fileTransferService;

    @Override
    public Request convertorToRequest(Object obj) {
        LiantongCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), LiantongCreditApplyRequest.class);
        ValidateUtil.validate(creditApplyRequest);
        CreditApplyRequest applyRequest = convertCreidtApplyRequest(creditApplyRequest);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		MD5Util.md5Hex(Optional.ofNullable(applyRequest).map(CreditApplyRequest::getIdentificationInfoBO)
        				.map(IdentificationInfoReq::getIdentificationNo).orElse("")));
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        Map<String, Object> facts = (Map<String, Object>) HttpReqContextLocal.getArgs().get("facts");
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        LiantongCreditApplyResponse creditApplyResponse = new LiantongCreditApplyResponse();
        creditApplyResponse.setHzfCreditNo((String) facts.get("lawId"));
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            creditApplyResponse.setStatus("M");
        } else {
            creditApplyResponse.setStatus("F");
            creditApplyResponse.setResultCode(responseBody.getReasonCode());
            creditApplyResponse.setResultMsg(responseBody.getReasonMsg());
            creditApplyResponse.setCreditTime(DateUtil.convert2Str(new Date(), DateUtil.SIMPLE_DATE_TIME_FORMAT_ONE));
        }
        return creditApplyResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        //授信失败的所有异常都按照授信失败返回
        logger.warn("异常", throwable);
        String erroCode = RespLiantongSysCode.SUCCESS.getCode();
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            errMsg = se.getErrorMessage();
            erroCode=se.getErrorCode();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            errMsg = se.getErrorMessage();
            erroCode=se.getErrorCode();
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof LiantongOutDTO) return (LiantongOutDTO) reps;
            else {
                logger.error("警告 TerminationException 对象 response 值只接受LiantongOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        LiantongCreditApplyResponse creditApplyResponse = new LiantongCreditApplyResponse();
        creditApplyResponse.setStatus("F");
        creditApplyResponse.setResultCode(erroCode);
        creditApplyResponse.setResultMsg(errMsg);
        return LiantongOutDTO.success(JSONObject.toJSONString(creditApplyResponse));

    }

    private CreditApplyRequest convertCreidtApplyRequest(LiantongCreditApplyRequest request) {
        LiantongInDTO inDto = (LiantongInDTO) HttpReqContextLocal.get().getRequest();
        String channel = HttpReqContextLocal.getChannel();
        LiantongCreditApplyRequest.UserInfo userInfo = request.getOtherCreditInfo().getUserInfo();
        List<LiantongCreditApplyRequest.Person> personList = request.getOtherCreditInfo().getPerson();
        LiantongCreditApplyRequest.Ocr ocr = request.getOtherCreditInfo().getOcr();
        LiantongCreditApplyRequest.DeviceInfo deviceInfo = request.getOtherCreditInfo().getDeviceInfo();
        LiantongCreditApplyRequest.Company company = request.getOtherCreditInfo().getCompany();
        //扩展信息
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put("originRequest",request);
        String[] detailAddress = userInfo.getCustAddressCN().split("-");
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(userInfo.getCustName())
                .identificationNo(request.getCertNo())
                .mobile(userInfo.getCustMobile())
                .auditMobile(userInfo.getCustMobile())
                .educationEnum(educations.get(userInfo.getCustEducation()))
                .marriageEnum(marryStatus.get(userInfo.getCustMarital()))
                .companyName(company.getCompanyName())
                .birthDay(ocr.getOcrBirthday())
                .workType(workTyps.get(company.getCustProfession()))
                .residenceAddress(detailAddress[0]+detailAddress[1]+detailAddress[2]+userInfo.getCustAddressDetails())
                .sex("F".equals(userInfo.getCustGender()) ? "女" : "男")
                .email(company.getCompanyMail())
                .build();
        //公司信息
        String[] companyArea = company.getCompanyAreaCN().split("-");
        userBaseInfoReq.setProvinceForCompany(companyArea[0]);
        userBaseInfoReq.setCityForCompany(companyArea[1]);
        userBaseInfoReq.setCountryTownForCompany(companyArea[2]);
        userBaseInfoReq.setCompanyAddress(companyArea[0]+companyArea[1]+companyArea[2]+company.getCompanyAddress());
        userBaseInfoReq.setMobileForCompany(company.getCompanyTel());

        //地理位置信息

        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setProvince(detailAddress[0]);
        lbsInfoReq.setCity(detailAddress[1]);
        lbsInfoReq.setCountryTown(detailAddress[2]);
        lbsInfoReq.setDetailAddress(detailAddress[0]+detailAddress[1]+detailAddress[2]+userInfo.getCustAddressDetails());
        lbsInfoReq.setMeridian(deviceInfo.getLongitude());
        lbsInfoReq.setParallel(deviceInfo.getLatitude());
        lbsInfoReq.setIp(deviceInfo.getIp());

        //设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .brand(deviceInfo.getManufacturers())
                .osType(deviceInfo.getSystemType())
                .clientIp(deviceInfo.getIp())
                .clientMac(deviceInfo.getMac())
                .idfaUuid(deviceInfo.getUuid())
                .imei(deviceInfo.getImei())
                .latitude(deviceInfo.getLatitude())
                .longitude(deviceInfo.getLongitude())
                .model(deviceInfo.getMobileType())
                .networkType(deviceInfo.getNetworkType())
                .osName(deviceInfo.getSystemType())
                .osVersion(deviceInfo.getDeviceversion())
                .androidId(deviceInfo.getAndroidId())
                .channel(channel)
                .build();
        ContactInfoReq contactInfoReq = ContactInfoReq.builder()
                .closeName(personList.get(0).getPersonName())
                .closeMobile(personList.get(0).getPersonMobile())
                .commonName(personList.get(1).getPersonName())
                .commonMobile(personList.get(1).getPersonMobile())
                .build();


        DebitCardInfoReq debitCardInfoReq = null;
        if (StringUtils.isNotBlank(request.getBankCard())) {
            debitCardInfoReq = DebitCardInfoReq.builder()
                    .cardNo(request.getBankCard())
                    .cardType("DEBIT")
                    .reservedMobile(request.getBankMobile())
                    .bankName(request.getBankName())
                    .build();
        }

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(ocr.getOcrCertNo())
                .name(ocr.getOcrName())
                .identificationAddress(ocr.getOcrAddress())
                .validDate(ocr.getOcrValidDate())
                .nation(ocr.getOcrNation())
                .issueGroup(ocr.getOcrIssuedBy())
                .build();

        String type=request.getType();
        JSONObject channelParams=new JSONObject();
        channelParams.put("api_appen_audit_wyd_stock",type);

        CreditApplyRequest applyRequest = CreditApplyRequest.builder()
                .cuid(inDto.getUserNo())
                .applyNo(request.getCreditNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
//                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .debitCardInfoBo(debitCardInfoReq)
                .extendData(extendInfo)
                .channelParams(channelParams)
                .build();

        return applyRequest;
    }


    static final Map<String, ApplyMarriageEnum> marryStatus = Maps.newHashMap();
    static final Map<String, ApplyEducationEnum> educations = Maps.newHashMap();
    static final Map<String, String> workTyps = Maps.newHashMap();

    static {
        //婚姻状况
        marryStatus.put("10", ApplyMarriageEnum.UN_MARRIAGED);
        marryStatus.put("20", ApplyMarriageEnum.MARRIAGED);
        marryStatus.put("30", ApplyMarriageEnum.OTHERS);
        marryStatus.put("40", ApplyMarriageEnum.OTHERS);
        marryStatus.put("50", ApplyMarriageEnum.MARRIAGED);
        //学历
        educations.put("01", ApplyEducationEnum.DOCTOR);
        educations.put("02", ApplyEducationEnum.POSTGRADUATE);
        educations.put("03", ApplyEducationEnum.UNDERGRADUATE);
        educations.put("04", ApplyEducationEnum.JUNIOR_COLLEGE);
        educations.put("05", ApplyEducationEnum.SENIOR_SCHOOL);
        educations.put("06", ApplyEducationEnum.JUNIOR_SCHOOL);
        //工作性质
        workTyps.put("0", "国家机关、党群组织、企业、事业单位负责人");
        workTyps.put("1", "专业技术人员");
        workTyps.put("3", "办事人员和有关人员");
        workTyps.put("4", "商业、服务业人员");
        workTyps.put("5", "农、林、牧、渔、水利业生产人员");
        workTyps.put("6", "生产、运输设备操作人员及有关人员");
        workTyps.put("X", "军人");
        workTyps.put("Y", "不便分类的其他从业人员");

    }

}
