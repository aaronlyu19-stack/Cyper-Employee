package cn.caijiajia.channelcore.difference.bairong.conver.credit;

import cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant;
import cn.caijiajia.channelcore.difference.bairong.conver.BairongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.BairongInDTO;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongCreditApplyRequest;
import cn.caijiajia.channelcore.difference.bairong.entity.webvo.credit.BairongCreditApplyResponse;
import cn.caijiajia.channelcore.difference.bairong.enums.ContactRelationEnum;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.AddressUtil;
import cn.caijiajia.creditcore.feignclient.CreditcoreFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import javax.validation.Validator;
import java.util.*;

import static cn.caijiajia.channelcore.difference.bairong.constants.BairongSystemConstant.*;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.PARAM_ERROR;


@HttpHandlerConvertor(routeName = BairongSystemConstant.RouteName_Code, routeKey = "creditApply")
public class BairongCreditApplyConvert extends BairongGroovyHttpConvertor {
    @Autowired
    private Validator validator;
    @Resource
    private CommonService commonService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private CreditcoreFeignClient creditcoreFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public Request convertorToRequest(Object obj) {
        BairongCreditApplyRequest creditApplyRequest = JSON.parseObject(obj.toString(), BairongCreditApplyRequest.class);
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
        BairongCreditApplyResponse response = new BairongCreditApplyResponse();
        if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
            response.setStatus(2001);
            response.setRemark("授信提交成功");
            return response;
        } else {
            response.setStatus(2002);
            response.setRemark(responseBody.getReasonMsg());
            return response;
        }
    }

    private CreditApplyRequest convertCreidtApplyRequest(BairongCreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        Integer helloId = channelParam.getInteger("bryc_hello_id");
        JSONArray jsonArray = channelParam.getJSONArray("bryc_zhuanzhuan_id");
        List<Integer> zhuanZhuanId = jsonArray.toJavaList(Integer.class);
        BairongCreditApplyRequest.BasicInfo basicInfo = request.getBasicInfo();
        //身份证信息
        BairongCreditApplyRequest.IdInfo idInfo = request.getIdInfo();
        //人脸信息
        BairongCreditApplyRequest.LivingInfo livingInfo = request.getLivingInfo();
        //联系人信息
        List<BairongCreditApplyRequest.ContactInfo> contactInfo = request.getContactInfo();
        //补充信息
        BairongCreditApplyRequest.SupplementInfo supplementInfo = request.getSupplementInfo();

        Boolean brycCreditInfoToLendSubmit = configsUtil.commonInGray(CommonGraySwitch.BRYC_CREDIT_INFO_TO_LEND_SUBMIT, RouteName_Code, null);

        //设备信息
        BairongCreditApplyRequest.DeviceInfo deviceInfo = Objects.isNull(request.getDeviceInfo()) ? new BairongCreditApplyRequest.DeviceInfo() : request.getDeviceInfo();
        if (Objects.isNull(deviceInfo.getGps())) {
            deviceInfo.setGps(Maps.newHashMap());
        }
        if (BooleanUtils.isNotTrue(brycCreditInfoToLendSubmit) &&
                !skipDeviceCheck(request.getAgentId(), channelParam) && deviceInfo.getIsIos() == null) {
            throw new ServiceException(PARAM_ERROR.getCode(), "‘是否ios’不能为空");
        }
        //扩展信息
        Map<String, Object> extendInfo = new HashMap<>();
        if (MapUtils.isNotEmpty(request.getExtendInfo())) {
            extendInfo.putAll(request.getExtendInfo());
        }


        if (BooleanUtils.isNotTrue(brycCreditInfoToLendSubmit)) {
            //二级渠道转转：居住地址信息、公司地址信息、职业信息都非必传
            if (!zhuanZhuanId.contains(request.getAgentId())) {
                if (basicInfo == null || StringUtils.isEmpty(basicInfo.getHouseAddress())) {
                    throw new ServiceException(PARAM_ERROR.getCode(), "住宅详细地址不为空");
                }
            }
            if (CollectionUtils.isEmpty(contactInfo)) {
                throw new ServiceException(PARAM_ERROR.getCode(), "紧急联系人信息不为空");
            }
            if (StringUtils.isEmpty(basicInfo.getDegree())) {
                throw new ServiceException(PARAM_ERROR.getCode(), "学历不为空");
            }
            //非 二级渠道哈罗
            if (!request.getAgentId().equals(helloId)) {
                if (StringUtils.isEmpty(basicInfo.getMarriage())) {
                    throw new ServiceException(PARAM_ERROR.getCode(), "婚姻状况不为空");
                }
                //百融-转转：居住地址信息、公司地址信息、职业信息都非必传项
                if (!zhuanZhuanId.contains(request.getAgentId())) {
                    if (supplementInfo == null || StringUtils.isEmpty(supplementInfo.getOccupation())) {
                        throw new ServiceException(PARAM_ERROR.getCode(), "职业不为空");
                    }
                    if (StringUtils.isEmpty(basicInfo.getCompanyName())) {
                        throw new ServiceException(PARAM_ERROR.getCode(), "公司名称不为空");
                    }
                    if (StringUtils.isEmpty(basicInfo.getCompanyAddress())) {
                        throw new ServiceException(PARAM_ERROR.getCode(), "公司详细地址不为空");
                    }
                }
                //非哈罗渠道手机型号必传
                if (StringUtils.isBlank(deviceInfo.getModel()) && !skipDeviceCheck(request.getAgentId(), channelParam)) {
                    throw new ServiceException(PARAM_ERROR.getCode(), "手机型号不为空");
                }
            }
        }

        //将百融渠道信息放入扩展信息持久化到授信记录表
        extendInfo.put("agentId", request.getAgentId());
        extendInfo.put("agentName", request.getAgentName());
        extendInfo.put("originRequest", request);
        //基本信息构建
        UserBaseInfoReq userBaseInfoReq = UserBaseInfoReq.builder()
                .name(idInfo.getName())
                .identificationNo(idInfo.getCid())
                .mobile(basicInfo.getPhone())
                .auditMobile(basicInfo.getPhone())
                .educationEnum(EDUCATIONS.get(basicInfo.getDegree()))
                .marriageEnum(MARRY_STATUS.get(basicInfo.getMarriage()))
                .companyName(basicInfo.getCompanyName())
                .provinceForCompany(basicInfo.getCompanyProvince())
                .cityForCompany(basicInfo.getCompanyCity())
                .countryTownForCompany(basicInfo.getCompanyDistrict())
                .companyAddress(basicInfo.getCompanyAddress())
                .workType(WORK_TYPS.get(supplementInfo.getOccupation()))
                .residenceAddress(basicInfo.getHouseAddress())
                .sex(idInfo.getGender() == 0 ? "女" : "男")
                .build();

        IdentificationInfoReq identificationInfoReq = IdentificationInfoReq.builder()
                .identificationNo(idInfo.getCid())
                .name(idInfo.getName())
                .identificationAddress(idInfo.getAddress())
                .validDate(idInfo.getValidStartDate() + "-" + idInfo.getValidEndDate())
                .nation(idInfo.getNation())
                .issueGroup(idInfo.getIssuedBy())
                .build();
        //人脸识别信息
        FaceInfoReq faceInfoBO = FaceInfoReq.builder()
                .supplier(channelParam.getString("supplier"))
                .build();

        //地理位置信息
        LBSInfoReq lbsInfoReq = new LBSInfoReq();
        lbsInfoReq.setMeridian(deviceInfo.getGps().get("x"));
        lbsInfoReq.setParallel(deviceInfo.getGps().get("y"));
        lbsInfoReq.setIp(deviceInfo.getIp());
        lbsInfoReq.setProvince(basicInfo.getHouseProvince());
        lbsInfoReq.setCity(basicInfo.getHouseCity());
        lbsInfoReq.setCountryTown(basicInfo.getHouseDistrict());
        lbsInfoReq.setDetailAddress(basicInfo.getHouseAddress());
        //格式化地址
        AddressUtil.formatAddress(lbsInfoReq);

        DeviceInfoReq deviceInfoReq = DeviceInfoReq.builder()
                .osType(Objects.nonNull(deviceInfo.getIsIos()) ? Boolean.TRUE.equals(deviceInfo.getIsIos()) ? "IOS" : "Android" : null)
                //.brand(deviceInfo.getBrand())
                .clientIp(deviceInfo.getIp())
                .clientMac(deviceInfo.getUsingNetMac())
                //如果idfa为空或者0000打头，取idfv
                .idfaUuid(deviceInfo.getIdfa() != null && !deviceInfo.getIdfa().startsWith("0000") ? deviceInfo.getIdfa() : deviceInfo.getIdfv())
                .imei(deviceInfo.getImei())
                .imsi(deviceInfo.getImsi())
                .isJailBreak(String.valueOf(deviceInfo.getIsJailBreak()))
                .isRoot(StringUtils.isNotBlank(deviceInfo.getHasRoot()) ? "1".equals(deviceInfo.getHasRoot()) ? "true" : "false" : null)
                .isVirtual(StringUtils.isNotBlank(deviceInfo.getIsSimulator()) ? "1".equals(deviceInfo.getIsSimulator()) ? "true" : "false" : null)
                .latitude(deviceInfo.getGps().get("y"))
                .longitude(deviceInfo.getGps().get("x"))
                .model(deviceInfo.getModel())
                .networkType(deviceInfo.getNetworkType())
                .osName(Objects.nonNull(deviceInfo.getIsIos()) ? Boolean.TRUE.equals(deviceInfo.getIsIos()) ? "IOS" : "Android" : null)
                .osVersion(deviceInfo.getOsVersion())
                .ssid(CollectionUtils.isNotEmpty(deviceInfo.getWifi()) ? deviceInfo.getWifi().get(0).toString() : null)
                .androidId(deviceInfo.getAndroidId())
                .channel(channel)
                .build();
        ContactInfoReq contactInfoReq = convertContactInfo(contactInfo);

        JSONObject channelParams = new JSONObject();
        BairongInDTO inDto = (BairongInDTO) HttpReqContextLocal.get().getRequest();
        logger.info("BairongInDTO inDto={}", JSONObject.toJSON(inDto));
        channelParams.put(API_APPEND_AUDIT_BRYC_PID, inDto.getPid());
        channelParams.put(API_APPEND_AUDIT_BRYC_AGENT_ID, request.getAgentId());
        channelParams.put(API_APPEND_AUDIT_BRYC_AGENT_NAME, request.getAgentName());


        /**
         * 备注：
         * rs_bid_loan_org：是否A类优质客户，取值0：非A类优质客户，取值1+：A类优质客户，取值-999：缺失/未查得/查询超时；
         * rs_bid_clear_org_v1：是否B类优质客户，取值0：非B类优质客户，取值1+：B类优质客户，取值-999：缺失/未查得/查询超时；
         * Class_C_quality_customers：是否C类优质客户，取值0：优质老客，取值-1：次优老客，取值1：其他，取值-999：缺失/未查得/查询超时；
         * high_quality_user_v2-高质量用户：取值0：非高质量用户，取值1：高质量用户，取值-999：缺失/未查得/查询超时；
         * credit_level_v3: L1～L7，L1：是最好客户，L7：是最差客户，取值-999:缺失/未查得/查询超时
         *
         * 示例：
         * {
         * "rs_bid_loan_org":0,
         * "rs_bid_clear_org_v1":0,
         * "Class_C_quality_customers":1,
         * "high_quality_user_v2":0
         * }
         *
         * */
        JSONObject riskInfo = extendInfo.get("riskInfo") == null ? new JSONObject() : (JSONObject) extendInfo.get("riskInfo");
        channelParams.put(API_APPEND_AUDIT_BRYC_AMARK, riskInfo.get("rs_bid_loan_org"));
        channelParams.put(API_APPEND_AUDIT_BRYC_BMARK, riskInfo.get("rs_bid_clear_org_v1"));
        channelParams.put(API_APPEND_AUDIT_BRYC_CMARK, riskInfo.get("Class_C_quality_customers"));
        channelParams.put(API_APPEND_AUDIT_BRYC_QUALITYMARK, riskInfo.get("high_quality_user_v2"));
        channelParams.put(API_APPEND_AUDIT_BRYC_LEVEL_MARK, riskInfo.get("credit_level_v3"));
        channelParams.put(R_CHANNELCORE_R_BRYC_CREDIT_SUB_SCORE, riskInfo.get("sh_sub_score_bin"));
        channelParams.put(R_CHANNELCORE_R_BRYC_CREDIT_CONTROL_GROUP, riskInfo.get("sh_control_group"));

        CreditApplyRequest applyRequest = CreditApplyRequest.builder()
                //百融没有传递openId，实用身份证号的MD5
                .cuid(MD5Util.md5Hex(idInfo.getCid()))
                .applyNo(String.valueOf(request.getApplyId()))
                .userBaseInfoBO(userBaseInfoReq)
                .identificationInfoBO(identificationInfoReq)
                .faceInfoBO(faceInfoBO)
                .contactInfoBO(contactInfoReq)
                .deviceInfoBO(deviceInfoReq)
                .lbsInfoBO(lbsInfoReq)
                .extendData(extendInfo)
                .channelParams(channelParams)
                .build();

        return applyRequest;
    }

    private ContactInfoReq convertContactInfo(List<BairongCreditApplyRequest.ContactInfo> contactInfo) {
        if (CollectionUtils.isEmpty(contactInfo)) {
            return null;
        }
        contactInfo.sort((o1, o2) -> {
            return o1.getSort() < o2.getSort() ? -1 : (o1.getSort() == o2.getSort() ? 0 : 1);
        });
        ContactInfoReq.ContactInfoReqBuilder contactInfoReqBuilder = ContactInfoReq.builder()
                .closeName(contactInfo.get(0).getName())
                .closeMobile(contactInfo.get(0).getPhone())
                .contactRelFst(ContactRelationEnum.relationShipConvert(contactInfo.get(0).getRelation()).name());
        if (contactInfo.size() > 1) {
            contactInfoReqBuilder.commonName(contactInfo.get(1).getName())
                    .commonMobile(contactInfo.get(1).getPhone())
                    .contactRelSec(ContactRelationEnum.relationShipConvert(contactInfo.get(1).getRelation()).name());
        }
        return contactInfoReqBuilder.build();
    }

    private boolean skipDeviceCheck(Integer agentId, JSONObject channelParam) {
        return agentId != null
                && channelParam.containsKey(APPLY_SKIP_DEVICE_CHECK_AGENT_ID_LIST)
                && channelParam.getJSONArray(APPLY_SKIP_DEVICE_CHECK_AGENT_ID_LIST).contains(agentId);
    }
}
