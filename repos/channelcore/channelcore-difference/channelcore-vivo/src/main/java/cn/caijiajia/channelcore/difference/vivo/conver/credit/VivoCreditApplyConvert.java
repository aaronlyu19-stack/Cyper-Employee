package cn.caijiajia.channelcore.difference.vivo.conver.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcore.difference.defaults.processor.job.PushHistoryDeviceInfoJob;
import cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant;
import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.credit.VivoCreditApplyRequest;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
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
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;


@HttpHandlerConvertor(routeName = VivoSystemConstant.RouteName_Code, routeKey = "creditApply")
public class VivoCreditApplyConvert extends VivoGroovyHttpConvertor {
    private static final String REGEX_MOBILE ="((\\+86|0086)?\\s*)((1[3-9])\\d{9})";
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
/*    private static final String SWITCH_APPLY_ROUTE="Y";
    @Autowired
    private VivoUserImageService vivoUserImageService;
*/
    private static final List<String> FLOW_TYPE = Lists.newArrayList("0","1","2","3");

    @Override
    public Request convertorToRequest(Object obj) {
        VivoCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), VivoCreditApplyRequest.class);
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
        DefaultResponseBody responseBody = (DefaultResponseBody) obj;
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            return VivoResponseBody.success(null);
        } else {
            if (ChannelBusinessErrorEnum.PARAM_ERROR.getCode().equals(responseBody.getReasonCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.PARAM_ERROR);
            } else if (ChannelBusinessErrorEnum.SUBMIT_FAIL.getCode().equals(responseBody.getReasonCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.RISK_DENY);
            } else if (ChannelBusinessErrorEnum.CREDIT_EXIST.getCode().equals(responseBody.getReasonCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.REPEAT_ORDER);
            } else if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(responseBody.getReasonCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.USER_ERROR.getCode(), responseBody.getReasonMsg());
            }
        }

    }

    private CreditApplyRequest convertCreidtApplyRequest(VivoCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        VivoCreditApplyRequest.UserInfo userInfo = request.getUserInfo();

        //vivo流量类型输入项  前置 后置
        String flowType= request.getExtendInfo().get("flowType") == null ? null : request.getExtendInfo().get("flowType").toString();
        if(StringUtils.isBlank(flowType) || !FLOW_TYPE.contains(flowType)){
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "flowType参数非法！");
        }

        //是否高质量用户
        int isHighQuality=request.getExtendInfo().get("isHighQuality")==null?0:Integer.parseInt(request.getExtendInfo().get("isHighQuality").toString());
        VivoCreditApplyRequest.AddressInfo homeAddress = JSONObject.parseObject(JSON.toJSONString(request.getExtendInfo().get("homeAddress")), VivoCreditApplyRequest.AddressInfo.class);

        if ("0".equals(flowType) && homeAddress == null) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "homeAddress不能为空");
        }

        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(userInfo.getUserName())
                .identificationNo(userInfo.getIdNo())
                .mobile(userInfo.getBankMobile())
                .auditMobile(userInfo.getBankMobile())
                .companyName(userInfo.getCompanyName())
                .sex("F".equals(userInfo.getUserSex()) ? "女" : "男")
                .build();
        //非高质量用户判断赋值
        if(StringUtils.isNotBlank(userInfo.getDegree())){
            userBaseInfoReq.setEducationEnum(educations.get(userInfo.getDegree()));
        }
        if(request.getExtendInfo().get("marryStatus")!=null){
            userBaseInfoReq.setMarriageEnum(marryStatus.get(request.getExtendInfo().get("marryStatus")));
        }
        if(StringUtils.isNotBlank(userInfo.getDateOfBirth())){
            userBaseInfoReq.setBirthDay(userInfo.getDateOfBirth());
        }
        if(request.getExtendInfo().get("jobNature")!=null){
            userBaseInfoReq.setWorkType(workTyps.get(request.getExtendInfo().get("jobNature")));
        }
        if (userInfo.getCompanyAddress() != null) {
            userBaseInfoReq.setProvinceForCompany(userInfo.getCompanyAddress().getProvince());
            userBaseInfoReq.setCityForCompany(userInfo.getCompanyAddress().getCity());
            userBaseInfoReq.setCountryTownForCompany(userInfo.getCompanyAddress().getDistrict());
            userBaseInfoReq.setCompanyAddress(userInfo.getCompanyAddress().getProvince() + userInfo.getCompanyAddress().getCity() + userInfo.getCompanyAddress().getDistrict() + userInfo.getCompanyAddress().getDetailedAddress());
        }

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(userInfo.getIdNo())
                .name(userInfo.getUserName())
                .build();
        if((userInfo.getDwellingPlace()!=null&&StringUtils.isNotBlank(userInfo.getDwellingPlace().getProvince())&&StringUtils.isNotBlank(userInfo.getDwellingPlace().getCity())&&StringUtils.isNotBlank(userInfo.getDwellingPlace().getDistrict()))){
            identificationInfoReq.setIdentificationAddress(userInfo.getDwellingPlace().getProvince() + userInfo.getDwellingPlace().getCity() + userInfo.getDwellingPlace().getDistrict() + userInfo.getDwellingPlace().getDetailedAddress());
        }
        if(StringUtils.isNotBlank(userInfo.getValidThroughStart())){
            identificationInfoReq.setValidDate(userInfo.getValidThroughStart() + "-" + userInfo.getValidThrough());
        }
        if(StringUtils.isNotBlank(userInfo.getNation())){
            identificationInfoReq.setNation(userInfo.getNation());
        }
        if(StringUtils.isNotBlank(userInfo.getAuthority())){
            identificationInfoReq.setIssueGroup(userInfo.getAuthority());
        }

        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .identifyScore(request.getExtendInfo().get("faceConfidence").toString())
                .hackScore(request.getExtendInfo().get("faceConfidence").toString())
                .supplier(channelParam.getString("supplier"))
                .build();

        //地理位置信息
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        if(homeAddress!=null
                && StringUtils.isNotBlank(homeAddress.getProvince())
                && StringUtils.isNotBlank(homeAddress.getCity())
                && StringUtils.isNotBlank(homeAddress.getDistrict())) {
            lbsInfoReq.setProvince(homeAddress.getProvince());
            lbsInfoReq.setCity(homeAddress.getCity());
            lbsInfoReq.setCountryTown(homeAddress.getDistrict());
            //获取经纬度必须生成uid，所以再推送风控之前调用资信推送位置信息并且获取经纬度
            lbsInfoReq.setDetailAddress(homeAddress.getDetailedAddress());
            //格式化地址
            AddressUtil.formatAddress(lbsInfoReq);
            userBaseInfoReq.setResidenceAddress(homeAddress.getProvince() + homeAddress.getCity() + homeAddress.getDistrict() + homeAddress.getDetailedAddress());
        }


        //设备信息仅有设备id和设备类型
        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .brand(request.getExtendInfo().get("phone").toString())
                .osType("Android")
                .clientIp(PushHistoryDeviceInfoJob.getRandomIp())
                .deviceId(request.getExtendInfo().get("deviceId")!=null?request.getExtendInfo().get("deviceId").toString():null)
                .channel(channel)
                .build();
        ContactInfoReq contactInfoReq = ContactInfoReq.builder()
                .build();

        if(StringUtils.isNotBlank(userInfo.getContactName())){
            contactInfoReq.setCloseName(userInfo.getContactName());
        }
        if(StringUtils.isNotBlank(userInfo.getContactMobile())){
            contactInfoReq.setCloseMobile(checkMobile(userInfo.getContactMobile(),"亲属手机"));
        }
        if(request.getExtendInfo().get("emergencyContactName")!=null){
            contactInfoReq.setCommonName(request.getExtendInfo().get("emergencyContactName").toString());
        }
        if(request.getExtendInfo().get("emergencyContactPhone")!=null){
            contactInfoReq.setCommonMobile(checkMobile(request.getExtendInfo().get("emergencyContactPhone").toString(),"紧急联系人手机"));
        }


        DebitCardInfoReq debitCardInfoReq = null;
        if (StringUtils.isNotBlank(userInfo.getBankCardNo())) {
            debitCardInfoReq = DebitCardInfoReq.builder()
                    .cardNo(userInfo.getBankCardNo())
                    .cardType("DEBIT")
                    .reservedMobile(userInfo.getBankMobile())
                    .build();
        }

        JSONObject extendData=new JSONObject();
        extendData.put("originRequest",request);

        Object blueScore=request.getExtendInfo().get("hive_imei_vblue_score");
        JSONObject channelParams=new JSONObject();
        channelParams.put("api_appen_audit_apply_vivo_blue_score",blueScore);
        //vivo优质用户 ocr后置输入项
        channelParams.put("api_appen_audit_apply_vivo_high_quality", isHighQuality);

        channelParams.put(VivoSystemConstant.API_APPEN_AUDIT_APPLY_VIVO_FLOW_TYPE, flowType);
        // vivo自营拒量导出流量类型
        channelParams.put(VivoSystemConstant.API_APPEN_AUDIT_APPLY_VIVO_EXPORT_TYPE, request.getExtendInfo().get("exportType"));
        // vivo自营拒量导出用户等级
        channelParams.put(VivoSystemConstant.API_APPEN_AUDIT_APPLY_VIVO_EXPORT_RISK_LEVEL, request.getExtendInfo().get("exportRiskLevel"));
        // vivo小蓝分新版本
        channelParams.put(VivoSystemConstant.API_APPEN_AUDIT_APPLY_VIVO_BLUE_SCORE_MAP, request.getExtendInfo().get("hive_imei_vblue_score_map"));

        CreditApplyRequest applyRequest = CreditApplyRequest.builder()
                .cuid(request.getOpenId())
                .applyNo(request.getCreditRefNo())
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .lbsInfoBO(lbsInfoReq)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .debitCardInfoBo(debitCardInfoReq)
                .extendData(extendData)//扩展字段
                .channelParams(channelParams)
                .build();

        return applyRequest;
    }


    public  static final Map<String, ApplyMarriageEnum> marryStatus = Maps.newHashMap();
    public static final Map<String, ApplyEducationEnum> educations = Maps.newHashMap();
    public static final Map<String, String> workTyps = Maps.newHashMap();

    static {
        //婚姻状况
        marryStatus.put("01", ApplyMarriageEnum.UN_MARRIAGED);
        marryStatus.put("02", ApplyMarriageEnum.MARRIAGED);
        marryStatus.put("03", ApplyMarriageEnum.OTHERS);
        marryStatus.put("04", ApplyMarriageEnum.OTHERS);
        //学历
        educations.put("01", ApplyEducationEnum.JUNIOR_SCHOOL);
        educations.put("02", ApplyEducationEnum.SENIOR_SCHOOL);
        educations.put("03", ApplyEducationEnum.SECONDARY);
        educations.put("04", ApplyEducationEnum.JUNIOR_COLLEGE);
        educations.put("05", ApplyEducationEnum.UNDERGRADUATE);
        educations.put("06", ApplyEducationEnum.POSTGRADUATE);
        //工作性质
        workTyps.put("01", "工薪族");
        workTyps.put("02", "企业主");
        workTyps.put("03", "个体户");
        workTyps.put("04", "自由职业");
        workTyps.put("05", "学生");
        workTyps.put("06", "军人");
        workTyps.put("07", "其他");

    }


    private String checkMobile(String mobile,String desc) {
        if (StringUtils.isEmpty(mobile)) {
            throw new BizException(ChannelBusinessErrorEnum.MOBILE_ERROR.getCode(), desc+"不能为空");
        }
        if(Pattern.matches(REGEX_MOBILE, mobile)){
            return  mobile;
        }else {
            throw new BizException(ChannelBusinessErrorEnum.MOBILE_ERROR.getCode(), desc+"格式非法");
        }

    }


}
