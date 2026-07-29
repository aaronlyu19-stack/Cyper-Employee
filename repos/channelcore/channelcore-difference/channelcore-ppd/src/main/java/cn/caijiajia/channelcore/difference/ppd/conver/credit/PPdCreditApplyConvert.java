package cn.caijiajia.channelcore.difference.ppd.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.conver.PPdGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit.PPdCreditApplyRequest;
import cn.caijiajia.channelcore.difference.ppd.service.PpdUserImageService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * @author xun.wang
 * @description PPdCreditApplyConvert
 * @date 2021/5/7
 */
@HttpHandlerConvertor(routeName = PPdSystemConstant.RouteName_Code,routeKey = "creditApply")
public class PPdCreditApplyConvert extends PPdGroovyHttpConvertor {

    @Resource
    private ConfigsUtil configsUtil;

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private PpdUserImageService ppdUserImageService;

    private static final String SWITCH_APPLY_ROUTE="Y";


    @Override
    public Request convertorToRequest(Object obj) {
        PPdCreditApplyRequest creditApplyRequest=JSONObject.parseObject(obj.toString(), PPdCreditApplyRequest.class);
        String channel=HttpReqContextLocal.getChannel();
        JSONObject channelParam=configsUtil.getChannelParam(channel);

        if(StringUtils.isBlank(creditApplyRequest.getOrderInfo().getProductId())){
            creditApplyRequest.getOrderInfo().setProductId(channelParam.getString("productId"));
        }
        HttpReqContextLocal.getArgs().put("applyRequest",creditApplyRequest);
        ValidateUtil.validate(creditApplyRequest);

        //转换资信数据
        CreditCoreInfoReq creditCoreInfoReq=convertCreidtCoreInfoReq(creditApplyRequest);
        HttpReqContextLocal.getArgs().put(ChannelParamConstants.CREDITCORE_INFO_KEY,creditCoreInfoReq);
        //转换handler参数
        CreditApplyRequest applyRequest=convertCreidtApplyRequest(creditApplyRequest);
        return applyRequest;
    }

    @Override
    public Response convertToDto(Object obj) {
        DefaultResponseBody responseBody=(DefaultResponseBody)obj;
//        ApplyResp applyResp=(ApplyResp)HttpReqContextLocal.getArgs().get("applyResp");
//        PPdCreditApplyRequest  applyRequest=(PPdCreditApplyRequest)HttpReqContextLocal.getArgs().get("applyRequest");
//        String channel=HttpReqContextLocal.getChannel();
//        UserApply userApply=userApplyWrapMapper.getUserApplyBySerial(applyRequest.getOrderInfo().getOrderNo(),channel);
//        if(null==userApply){
//            PPdOutDTO outDTO=PPdOutDTO.failure(null);
//            outDTO.setCode(PPdOutDTO.convertCode(responseBody.getResult()));
//            outDTO.setMsg(responseBody.getReasonMsg());
//            return outDTO;
//        }
//        String status=userApply.getStatus();
//        if(CreditStatusEnum.isAuditing(status)||CreditStatusEnum.isAccepted(status)){
//            return PPdOutDTO.success();
//        }else{
//            return PPdOutDTO.failure(null);
//        }
        PPdOutDTO outDTO=PPdOutDTO.success();
        outDTO.setCode(PPdOutDTO.convertCode(responseBody.getResult()));
        outDTO.setMsg(responseBody.getReasonMsg());
        return outDTO;
    }

    private CreditCoreInfoReq convertCreidtCoreInfoReq(PPdCreditApplyRequest request){
        PPdCreditApplyRequest.CreditInfoBean creditInfo =request.getCreditInfo();

        JSONObject one=new JSONObject();
        one.put("creditScore",creditInfo.getCreditScore());
        one.put("creditLimit",creditInfo.getCreditLimit());
        List<JSONObject> ppdCreditInfo=Lists.newArrayList(one);

        Map<String, Object> data=Maps.newHashMap();
        data.put("ppdCreditInfo",ppdCreditInfo);
        data.put("ppdCreditScoreDetails",creditInfo.getCreditScoreDetails());

        CreditCoreInfoReq infoReq=new CreditCoreInfoReq();
        infoReq.setCreditName("PPD_CREDIT_SCORE");
        infoReq.setData(data);
        return infoReq;
    }

    private CreditApplyRequest convertCreidtApplyRequest(PPdCreditApplyRequest request){
        PPdCreditApplyRequest.OrderInfoBean orderInfo =request.getOrderInfo();
        PPdCreditApplyRequest.CreditInfoBean creditInfo=request.getCreditInfo();
        PPdCreditApplyRequest.ApplyDetailBean applyDetail =request.getApplyDetail();

        String mobile=creditInfo.getMobile();
        String idno=request.getIdNumberOCR();
        String name=request.getNameOCR();
        UserBaseInfoReq userBaseInfo =UserBaseInfoReq.builder()
                .mobile(mobile)
                .auditMobile(mobile)
                .identificationNo(idno)
                .name(name)
                .sex(request.getIdSexOCR())
                .educationEnum(convertEducationEnum(applyDetail.getUserEducation()))
                .marriageEnum(convertMarriageEnum(applyDetail.getUserMarriage()))
                .companyName(request.getWorkInfo()!=null?request.getWorkInfo().getName():null)
                .companyAddress(request.getWorkInfo()!=null?request.getWorkInfo().getAddress():null)
                .build();

        //身份证信息
        IdentificationInfoReq identificationInfo=IdentificationInfoReq.builder()
                .identificationNo(idno)
                .name(name)
                .identificationAddress(request.getIdAddressOCR())
                .validDate(request.getIdDueTimeOCR())
                .nation(request.getIdEthnicOCR())
                .issueGroup(request.getIdIssueOrgOCR())
                .build();

        PPdCreditApplyRequest.AppLocationBean appLocation =request.getAppLocation();
        //地理位置信息
        LBSInfoReq lbsInfoReq=LBSInfoReq.builder()
                .meridian(appLocation.getLon())
                .parallel(appLocation.getLat())
                .detailAddress(appLocation.getAddress())
                .ip(request.getIp())
                .build();

        PPdCreditApplyRequest.DeviceInfo deviceInfo =request.getDeviceInfo();
        String deviceStr=JSONObject.toJSONString(deviceInfo);

        JSONObject extendData=JSONObject.parseObject(deviceStr);
        extendData.put("creditScore",creditInfo.getCreditScore());
        extendData.put("creditLimit",NumberUtil.multiply(creditInfo.getCreditLimit(),100).longValue());
        extendData.put("creditScoreDetails",creditInfo.getCreditScoreDetails());
        extendData.put("originRequest",request);

        CreditApplyRequest applyRequest=CreditApplyRequest.builder()
                .cuid(buildCuid(mobile,idno))
                .applyNo(orderInfo.getOrderNo())
                .userBaseInfoBO(userBaseInfo)
                .identificationInfoBO(identificationInfo)
                //联系人信息
                .contactInfoBO(convertContactInfo(request))
                .lbsInfoBO(lbsInfoReq)
                //设备信息
                .deviceInfoBO(convertDeviceInfo(request))
                .extendData(extendData)//扩展字段
                .channelParams(convertChannelParams(request))//渠道参数
                .build();

        return applyRequest;
    }


    private JSONObject convertChannelParams(PPdCreditApplyRequest request){
        PPdCreditApplyRequest.CreditInfoBean creditInfo =request.getCreditInfo();
        JSONObject params=new JSONObject();
        params.put("creditScore",creditInfo.getCreditScore());
        params.put("creditLimit",NumberUtil.multiply(creditInfo.getCreditLimit(),100).longValue());
        params.put("creditScoreDetails",creditInfo.getCreditScoreDetails());
        params.put("api_appen_audit_ppd_credit_score",creditInfo.getCreditScore());
        return params;
    }

    private DeviceInfoReq convertDeviceInfo(PPdCreditApplyRequest request){
        PPdCreditApplyRequest.DeviceInfo deviceInfo=request.getDeviceInfo();
        //设备信息
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .channel(HttpReqContextLocal.getChannel())
                .imei(deviceInfo.getIMEI())
                .clientMac(deviceInfo.getMac())
                .androidId(deviceInfo.getAndroidId())
                .osType(deviceInfo.getOsType())
                .osVersion(deviceInfo.getOsVersion())
                .imsi(deviceInfo.getIMSI())
                .isRoot(deviceInfo.getIsRoot())
                .clientIp(ObjectUtils.defaultIfNull(deviceInfo.getIp(), request.getIp()))
                .deviceId(deviceInfo.getDeviceId())
                .androidId(deviceInfo.getAndroidId())
                .ssid(deviceInfo.getWifiName())
                .bssi(deviceInfo.getMac())
                .idfaUuid(deviceInfo.getIdfa())
                .build();
                String deviceInfoStr=deviceInfo.getDeviceInfo();
                if(StringUtils.isNotBlank(deviceInfoStr)){
                    String[] arrs=deviceInfoStr.split(" ");
                    deviceInfoReq.setBrand(arrs[0]);
                    if(arrs.length>1){
                        deviceInfoReq.setModel(arrs[1]);
                    }
                }
                return deviceInfoReq;
    }

    private String buildCuid(String mobile,String idno){
        return MD5Util.md5Hex(mobile+idno);
    }


    private ApplyMarriageEnum convertMarriageEnum(Integer value) {
        ApplyMarriageEnum convertResult = null ;
        if (null==value) {
            return convertResult;
        }
        switch (value) {
            case 1:
            case 4:
                convertResult = ApplyMarriageEnum.UN_MARRIAGED;
                break;
            case 2:
            case 3:
            case 5:
            case 6:
                convertResult = ApplyMarriageEnum.MARRIAGED ;
                break;
            default:
                convertResult = ApplyMarriageEnum.OTHERS;
                break;
        }
        return convertResult;
    }



    static final Map<String,String> CONTACT_REL_MAP=Maps.newHashMap();
    static final Map<Integer,ApplyEducationEnum> educations=Maps.newHashMap();

    static {
        //联系人关系
        CONTACT_REL_MAP.put("1","子女");
        CONTACT_REL_MAP.put("2","配偶");
        CONTACT_REL_MAP.put("3","父母");
        CONTACT_REL_MAP.put("4","兄弟姐妹");
        CONTACT_REL_MAP.put("5","朋友");
        CONTACT_REL_MAP.put("6","同事");
        CONTACT_REL_MAP.put("7","其他");
        //学历
        educations.put(1,ApplyEducationEnum.DOCTOR);
        educations.put(2,ApplyEducationEnum.POSTGRADUATE);
        educations.put(3,ApplyEducationEnum.UNDERGRADUATE);
        educations.put(4,ApplyEducationEnum.JUNIOR_COLLEGE);
        educations.put(5,ApplyEducationEnum.SECONDARY);
        educations.put(6,ApplyEducationEnum.SENIOR_SCHOOL);
        educations.put(7,ApplyEducationEnum.JUNIOR_SCHOOL);
        educations.put(8,ApplyEducationEnum.JUNIOR_SCHOOL);

    }

    private ApplyEducationEnum convertEducationEnum(Integer education) {
        ApplyEducationEnum convertResult = null ;
        if (null== education){
            return convertResult;
        }
        convertResult =educations.get(education);
        if (null== convertResult){
            logger.error("错误学历值:{}",education);
        }
        return convertResult;
    }

    private ContactInfoReq convertContactInfo (PPdCreditApplyRequest request) {

        ContactInfoReq contactInfoReq=ContactInfoReq.builder()
                .closeName(request.getEmergencyContactPersonAName())
                .closeMobile(request.getEmergencyContactPersonAPhone())
                .commonName(request.getEmergencyContactPersonBName())
                .commonMobile(request.getEmergencyContactPersonBPhone())
                //第一联系人
                .contactNameFst(request.getEmergencyContactPersonAName())
                .contactNbrFst(request.getEmergencyContactPersonAPhone())
                .contactRelFst(CONTACT_REL_MAP.get(request.getEmergencyContactPersonARelationship()))
                //第二联系人
                .contactNameSec(request.getEmergencyContactPersonBName())
                .contactNbrSec(request.getEmergencyContactPersonBPhone())
                .contactRelSec(CONTACT_REL_MAP.get(request.getEmergencyContactPersonBRelationship()))
                //第三联系人
                .contactNameThd(request.getEmergencyContactPersonCName())
                .contactNbrThd(request.getEmergencyContactPersonCName())
                .contactRelThd(CONTACT_REL_MAP.get(request.getEmergencyContactPersonCRelationship()))
                //第四联系人
                .contactNameFor(request.getEmergencyContactPersonDName())
                .contactNbrFor(request.getEmergencyContactPersonDName())
                .contactRelFor(CONTACT_REL_MAP.get(request.getEmergencyContactPersonDRelationship()))
                .build();

        List<OtherContractReq> contractReqs=Lists.newArrayList();
        if(StringUtils.isNotBlank(request.getEmergencyContactPersonAName())&& StringUtils.isNotBlank(request.getEmergencyContactPersonAPhone())){
            contractReqs.add(OtherContractReq.create(request.getEmergencyContactPersonAName(),request.getEmergencyContactPersonAPhone()));
        }
        if(StringUtils.isNotBlank(request.getEmergencyContactPersonBName())&& StringUtils.isNotBlank(request.getEmergencyContactPersonBPhone())){
            contractReqs.add(OtherContractReq.create(request.getEmergencyContactPersonBName(),request.getEmergencyContactPersonBPhone()));

        }
        if(StringUtils.isNotBlank(request.getEmergencyContactPersonCName())&& StringUtils.isNotBlank(request.getEmergencyContactPersonCPhone())){
            contractReqs.add(OtherContractReq.create(request.getEmergencyContactPersonCName(),request.getEmergencyContactPersonCPhone()));

        }
        if(StringUtils.isNotBlank(request.getEmergencyContactPersonDName())&& StringUtils.isNotBlank(request.getEmergencyContactPersonDPhone())){
            contractReqs.add(OtherContractReq.create(request.getEmergencyContactPersonDName(),request.getEmergencyContactPersonDPhone()));
        }
        if(StringUtils.isNotBlank(request.getEmergencyContactPersonEName())&& StringUtils.isNotBlank(request.getEmergencyContactPersonEPhone())){
            contractReqs.add(OtherContractReq.create(request.getEmergencyContactPersonEName(),request.getEmergencyContactPersonEPhone()));

        }
        contactInfoReq.setOtherContactList(contractReqs);

        return contactInfoReq;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        PPdCreditApplyRequest  applyRequest=(PPdCreditApplyRequest)HttpReqContextLocal.getArgs().get("applyRequest");
        String channel=HttpReqContextLocal.getChannel();

        UserApply userApply=userApplyWrapMapper.getUserApplyBySerial(applyRequest.getOrderInfo().getOrderNo(),channel);
        if(null==userApply){
           return super.exceptionConvert(throwable);
        }
        String status=userApply.getStatus();
        if(CreditStatusEnum.isAuditing(status)||CreditStatusEnum.isAccepted(status)){
            return PPdOutDTO.success();
        }else{
            return PPdOutDTO.failure(null);
        }
    }

}
