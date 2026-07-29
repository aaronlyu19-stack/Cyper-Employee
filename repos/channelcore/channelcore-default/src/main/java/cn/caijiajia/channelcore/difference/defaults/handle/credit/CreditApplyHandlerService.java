package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.constants.Constants;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.difference.defaults.processor.job.PushHistoryDeviceInfoJob;
import cn.caijiajia.channelcore.entity.webvo.CommonExtendInfo;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.*;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImpl;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.defaults.ICreditApplyHandlerService;
import cn.caijiajia.channelcore.service.util.ContactCheckUtil;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.StringUtil;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Pattern;

/**
 * @author xun.wang
 * @description AccessHandlerService
 * @date 2020/7/14 3:36 下午
 */

@RestFulHandler(name = "creditApply", describe = "【接口】授信申请接口")
public class CreditApplyHandlerService extends AbsRestFulHandlerService<CreditApplyRequest, DefaultResponseBody> {
    private static final String REGEX_MOBILE = "((\\+86|0086)?\\s*)((1[3-9])\\d{9})";
    private static final String REGEX_ID_CARD = "^[1-9]\\d{5}(19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$";
    @Autowired
    private CreditApplyServiceImpl creditApplyServiceImpl;
    @Autowired
    private ICreditApplyHandlerService creditApplyHandlerService;
    @Autowired
    private FlowTraceProxyUtil proxyUtil;
    @Autowired
    private FlowNodeUtils flowNodeUtils;
    @Resource
    private Configs configs;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ContactCheckUtil contactCheckUtil;


    /**
     * 校验请求参数
     *
     * @param request 入参对象
     * @throws BizException 抛出校验异常
     */
    @Override
    public void verifyParameter(CreditApplyRequest request) throws BizException {
        try {
            //统一针对设备信息和注册手机号，联系人手机号做校验并支持去空格
            UserBaseInfoReq userBaseInfoBO = request.getUserBaseInfoBO();
            if (StringUtils.isBlank(userBaseInfoBO.getMobile()) || !Pattern.matches(REGEX_MOBILE, userBaseInfoBO.getMobile().replace(" ", ""))) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "注册手机号不合法");
            }
            userBaseInfoBO.setMobile(userBaseInfoBO.getMobile().replace(" ", ""));

            if (StringUtils.isBlank(userBaseInfoBO.getAuditMobile()) || !Pattern.matches(REGEX_MOBILE, userBaseInfoBO.getAuditMobile().replace(" ", ""))) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "审核手机号不合法");
            }
            userBaseInfoBO.setAuditMobile(userBaseInfoBO.getAuditMobile().replace(" ", ""));

            ContactInfoReq contactInfoBO = request.getContactInfoBO();
            if (contactInfoBO != null) {
                if (StringUtils.isNotBlank(contactInfoBO.getCloseMobile())) {
                    if (!Pattern.matches(REGEX_MOBILE, contactInfoBO.getCloseMobile().replace(" ", ""))) {
                        throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
                    }
                    contactInfoBO.setCloseMobile(contactInfoBO.getCloseMobile().replace(" ", ""));
                }


                if (StringUtils.isNotBlank(contactInfoBO.getCommonMobile())) {
                    if (!Pattern.matches(REGEX_MOBILE, contactInfoBO.getCommonMobile().replace(" ", ""))) {
                        throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), Constants.PARAM_ERROR_MSG_CONTACT_MOBILE_INVALID);
                    }
                    contactInfoBO.setCommonMobile(contactInfoBO.getCommonMobile().replace(" ", ""));
                }
            }

            DeviceInfoReq deviceInfoBO = request.getDeviceInfoBO();
            if (deviceInfoBO != null) {
                if (StringUtils.isNotBlank(deviceInfoBO.getOsType())) {
                    //设备类型不是ios就是android
                    if (deviceInfoBO.getOsType().toUpperCase().contains("IOS") || deviceInfoBO.getOsType().toUpperCase().contains("IPHONE")) {
                        deviceInfoBO.setOsType("IOS");
                    } else {
                        deviceInfoBO.setOsType("ANDROID");
                    }
                }
                //设备部包含ip就随机一个，为了锡商放款
                if (StringUtils.isBlank(deviceInfoBO.getClientIp())) {
                    deviceInfoBO.setClientIp(PushHistoryDeviceInfoJob.getRandomIp());
                }

                //设备id超过127取md5
                if (StringUtils.isNotBlank(deviceInfoBO.getDeviceId()) && deviceInfoBO.getDeviceId().length() > 127) {
                    deviceInfoBO.setDeviceId(MD5Util.md5Hex(deviceInfoBO.getDeviceId()));
                }

            }
            extraValidate(request);

            if (configsUtil.commonInGray(CommonGraySwitch.NATION_CHECK, HttpReqContextLocal.getChannel(), request.getUid())) {
                String nation = Optional.ofNullable(request.getIdentificationInfoBO()).map(IdentificationInfoReq::getNation).orElse(null);
                if (!StringUtil.isCN(nation)) {
                    request.getIdentificationInfoBO().setNation(Constants.BLANK);
                }
            }
        } catch (BizException e) {
            flowNodeUtils.applyInvalid(request.getApplyNo(), request.getChannel(), e.getErrorMessage());
            throw new BizException(e.getErrorCode(), e.getErrorMessage());
        }
    }


    @Override
    public DefaultResponseBody handle(CreditApplyRequest creditApplyRequest) throws ServiceException {
        return proxyUtil.getBean(this.getClass()).creditStartMark(creditApplyRequest.getApplyNo(), creditApplyRequest);

    }

    /**
     * <strong>标记申请单开始</strong>
     *
     * @param bizNo              bizNo
     * @param creditApplyRequest creditApplyRequest
     * @return
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_START, contextSourceType = ContextSourceType.METHOD_PARAM)
    public DefaultResponseBody creditStartMark(@FlowNodeBizData(type = ContextBizDataType.NO) String bizNo, CreditApplyRequest creditApplyRequest) {
        String channel = HttpReqContextLocal.getChannel();
        FlowNodeUtils.addChannelInfoTraceContext(channel);
        if (Objects.nonNull(creditApplyRequest.getUserBaseInfoBO()) && StringUtils.isBlank(creditApplyRequest.getUserBaseInfoBO().getCompanyName())) {
            creditApplyRequest.getUserBaseInfoBO().setCompanyName("未知");
        }
        if (SystemChannel.contain(channel)) {
            return creditApplyHandlerService.handle(creditApplyRequest);
        }
        String creditApplyRequestStr = JSONObject.toJSONString(creditApplyRequest);
        logger.info("渠道:{}授信申请参数:{}", channel, creditApplyRequestStr);
        JSONObject channelParams = creditApplyRequest.getChannelParams() == null ? new JSONObject() : creditApplyRequest.getChannelParams();
        String lawId = UuidUtil.randomUUID();
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("userId", creditApplyRequest.getCuid());
        facts.put("lawId", lawId);
        facts.put("channel", channel);
        facts.put("creditApplyRequest", creditApplyRequest);
        //授信撞库所需标签
        facts.put("api_appen_audit_bryc_pid", creditApplyRequest.getChannelParams() == null ? ""
                : creditApplyRequest.getChannelParams().get("api_appen_audit_bryc_pid"));
        facts.put("api_appen_audit_ppd_credit_score", creditApplyRequest.getChannelParams() == null ? ""
                : creditApplyRequest.getChannelParams().get("api_appen_audit_ppd_credit_score"));
        facts.put("api_appen_audit_nation", creditApplyRequest.getChannelParams() == null ? ""
                : creditApplyRequest.getIdentificationInfoBO().getNation());

        facts.put("api_appen_audit_bryc_amark", channelParams.get("api_appen_audit_bryc_amark"));
        facts.put("api_appen_audit_bryc_bmark", channelParams.get("api_appen_audit_bryc_bmark"));
        facts.put("api_appen_audit_bryc_cmark", channelParams.get("api_appen_audit_bryc_cmark"));
        facts.put("api_appen_audit_bryc_qualitymark", channelParams.get("api_appen_audit_bryc_qualitymark"));
        facts.put("api_appen_audit_bryc_level_mark", channelParams.get("api_appen_audit_bryc_level_mark"));

        facts.put("api_appen_audit_wyd_stock", channelParams.get("api_appen_audit_wyd_stock"));
        facts.put("api_appen_audit_apply_vivo_flow_type", channelParams.get("api_appen_audit_apply_vivo_flow_type"));
        facts.put("api_appen_audit_apply_vivo_export_type", channelParams.get("api_appen_audit_apply_vivo_export_type"));
        facts.put("api_appen_audit_apply_vivo_export_risk_level", channelParams.get("api_appen_audit_apply_vivo_export_risk_level"));
        facts.put("api_appen_audit_apply_vivo_blue_score_map", channelParams.get("api_appen_audit_apply_vivo_blue_score_map"));

        facts.put("r_channelecore_fql_userLevel_mark", channelParams.get("r_channelecore_fql_userLevel_mark"));
        facts.put("api_appen_audit_yqg_userclass_mark", channelParams.get("api_appen_audit_yqg_userclass_mark"));

        //渠道相关参数
        if (creditApplyRequest.getChannelParams() == null) {
            creditApplyRequest.setChannelParams(new JSONObject());
        }
        //所有渠道都持久化民族标签给魔方输入项使用
        creditApplyRequest.getChannelParams().put("api_appen_audit_nation", creditApplyRequest.getIdentificationInfoBO().getNation());
        // 通用渠道参数
        creditApplyHandlerService.setCreditIpMark(channel, creditApplyRequest);

        Object creditCoreInfoReq = HttpReqContextLocal.getArgs().get(ChannelParamConstants.CREDITCORE_INFO_KEY);
        if (null != creditCoreInfoReq) {
            facts.put(ChannelParamConstants.CREDITCORE_INFO_KEY, creditCoreInfoReq);
        }

        BizflowResp bizflowResp = creditApplyServiceImpl.startCreditApplyBizFlow(channel, facts, BizContext.builder().creditApplyRequest(creditApplyRequest).build(), lawId);
        if (null == bizflowResp) {
            // 业务流返回空时，打标后返回；以便业务流未正常执行时，渠道对结果做个性处理
            DefaultResponseBody bizFlowEmptyResponse = DefaultResponseBody.failure(ChannelBusinessErrorEnum.SERVICE_ERROR);
            CommonExtendInfo commonExtendInfo = new CommonExtendInfo();
            commonExtendInfo.setBizFlowReturnNull(Indicator.Y);
            bizFlowEmptyResponse.setExtendInfo(commonExtendInfo);
            return bizFlowEmptyResponse;
        }
        ApplyResp applyResp = FactsUtils.getFactsObj(bizflowResp.getFacts(), "applyResp", new TypeToken<ApplyResp>() {
        });
        HttpReqContextLocal.getArgs().put("applyResp", applyResp);
        HttpReqContextLocal.getArgs().put("facts", bizflowResp.getFacts());
        DefaultResponseBody response = null;
        if (BizFlowStatus.SUCCESS == bizflowResp.getResult()) {
            response = DefaultResponseBody.success();
        } else {
            String errorMsg = (String) bizflowResp.getFacts().get("errorMsg");
            Object refusedMsg = HttpReqContextLocal.getArgs().get("refusedMsg");
            if (refusedMsg != null)
                errorMsg = StringUtils.defaultIfBlank((String) refusedMsg, errorMsg);
            response = DefaultResponseBody.failure((String) bizflowResp.getFacts().get("errorCode"), errorMsg);
        }
        return response;
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }

    private String substring(Integer length, String originStr) {
        if (StringUtils.isNotBlank(originStr)) {
            if (originStr.length() > length) {
                return originStr.substring(0, length);
            }
        }
        return originStr;
    }

    private void extraValidate(CreditApplyRequest request) {
        String channel = HttpReqContextLocal.getChannel();
        boolean inGray = configsUtil.commonInGray(CommonGraySwitch.CREDIT_EXTRA_VALIDATE, channel, request.getUid());
        if (BooleanUtils.isFalse(inGray)) {
            return;
        }
        //校验身份证号
        IdentificationInfoReq identificationInfoBO = request.getIdentificationInfoBO();
        if (Objects.nonNull(identificationInfoBO)) {
            String identificationNo = identificationInfoBO.getIdentificationNo();
            if (StringUtils.isBlank(identificationNo) || !Pattern.matches(REGEX_ID_CARD, identificationNo.replace(" ", ""))) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证号异常");
            }

            //身份证有效期校验
            if (StringUtils.isNotBlank(identificationInfoBO.getValidDate()) && identificationInfoBO.getValidDate().contains("-")) {
                Pair<Date, Date> dateFromValidDate = DateUtil.getDateFromValidDate(identificationInfoBO.getValidDate());
                //开始时间
                if (Objects.isNull(dateFromValidDate.getLeft()) || dateFromValidDate.getLeft().after(new Date())) {
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证不在有效期");
                }
                //结束时间
                if (Objects.isNull(dateFromValidDate.getRight()) || dateFromValidDate.getRight().before(new Date())) {
                    throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "身份证不在有效期");
                }
            }

            //年龄校验
            int age = DateUtil.getAgeByIDNo(identificationNo);
            if (age < 18) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "年龄未满18周岁");
            }

            //姓名长度校验
            if (StringUtils.isBlank(identificationInfoBO.getName()) || identificationInfoBO.getName().length() < 2) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "姓名异常");
            }

            //签发机关超长截取
            if (StringUtils.isNotBlank(identificationInfoBO.getIssueGroup()) && identificationInfoBO.getIssueGroup().length() > 45) {
                throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "签发机关异常");
            }
        }

        ContactInfoReq contactInfoBO = request.getContactInfoBO();
        if (contactInfoBO != null) {
            UserBaseInfoReq userBaseInfoBO = request.getUserBaseInfoBO();
            //联系人手机号校验
            List<String> contactMobileList = contactInfoBO.getContactMobileList();
            if (CollectionUtils.isNotEmpty(contactMobileList)) {
                contactCheckUtil.checkMoblieRepeat(contactMobileList);
                contactMobileList.forEach(contactMobile -> {
                    contactCheckUtil.checkMobileNotEqual(contactMobile, userBaseInfoBO.getMobile());
                });
            }

            //联系人姓名校验
            List<String> contactNameList = contactInfoBO.getContactNameList();
            if (CollectionUtils.isNotEmpty(contactNameList)) {
                contactNameList.forEach(contactName -> {
                    contactCheckUtil.contactNameCheck(contactName);
                });
            }

        }

        DeviceInfoReq deviceInfoBO = request.getDeviceInfoBO();
        if (deviceInfoBO != null) {
            enhanceDeviceInfo(deviceInfoBO);
            if (configsUtil.commonInGray(CommonGraySwitch.FILTER_INVALID_DEVICEINFO, channel, request.getUid())) {
                String deviceId = deviceInfoBO.getDeviceId();
                if (StringUtils.isBlank(deviceId) || configs.getInvalidDeviceIdList().contains(deviceId)) {
                    request.setDeviceInfoBO(null);
                }
            }
        }
    }


    private void enhanceDeviceInfo(DeviceInfoReq deviceInfoBO) {
        deviceInfoBO.setDeviceId(substring(128, deviceInfoBO.getDeviceId()));
        deviceInfoBO.setImsi(substring(40, deviceInfoBO.getImsi()));
        deviceInfoBO.setManufacturer(substring(50, deviceInfoBO.getManufacturer()));
        deviceInfoBO.setImei(substring(40, deviceInfoBO.getImei()));
        deviceInfoBO.setTdid(substring(50, deviceInfoBO.getTdid()));
        deviceInfoBO.setIdfaUuid(substring(50, deviceInfoBO.getIdfaUuid()));
        deviceInfoBO.setModel(substring(50, deviceInfoBO.getModel()));
        deviceInfoBO.setBrand(substring(30, deviceInfoBO.getBrand()));
        deviceInfoBO.setIccid(substring(50, deviceInfoBO.getIccid()));
        deviceInfoBO.setCpuAbi(substring(50, deviceInfoBO.getCpuAbi()));
        deviceInfoBO.setCpuSerial(substring(100, deviceInfoBO.getCpuSerial()));
        deviceInfoBO.setLongitude(substring(20, deviceInfoBO.getLongitude()));
        deviceInfoBO.setLatitude(substring(20, deviceInfoBO.getLatitude()));
        deviceInfoBO.setAltitude(substring(30, deviceInfoBO.getAltitude()));
        deviceInfoBO.setHeightPixels(substring(30, deviceInfoBO.getHeightPixels()));
        deviceInfoBO.setWidthPixels(substring(30, deviceInfoBO.getWidthPixels()));
        deviceInfoBO.setDensity(substring(30, deviceInfoBO.getDensity()));
        deviceInfoBO.setNetworkType(substring(200, deviceInfoBO.getNetworkType()));
        deviceInfoBO.setIsVirtual(substring(10, deviceInfoBO.getIsVirtual()));
        deviceInfoBO.setIsRoot(substring(10, deviceInfoBO.getIsRoot()));
        deviceInfoBO.setAppName(substring(50, deviceInfoBO.getAppName()));
        deviceInfoBO.setClientIp(substring(45, deviceInfoBO.getClientIp()));
        deviceInfoBO.setOsName(substring(10, deviceInfoBO.getOsName()));
        deviceInfoBO.setAppVersion(substring(40, deviceInfoBO.getAppVersion()));
        deviceInfoBO.setOsVersion(substring(20, deviceInfoBO.getOsVersion()));
        deviceInfoBO.setSsid(substring(50, deviceInfoBO.getSsid()));
        deviceInfoBO.setBssi(substring(50, deviceInfoBO.getBssi()));
        deviceInfoBO.setFingerprint(substring(500, deviceInfoBO.getFingerprint()));
        deviceInfoBO.setAndroidId(substring(200, deviceInfoBO.getAndroidId()));
        deviceInfoBO.setClientMac(substring(50, deviceInfoBO.getClientMac()));
        deviceInfoBO.setIsJailBreak(substring(10, deviceInfoBO.getIsJailBreak()));
        deviceInfoBO.setOsType(substring(10, deviceInfoBO.getOsType()));
        deviceInfoBO.setUserPhoneName(substring(50, deviceInfoBO.getUserPhoneName()));

        //                API渠道设备id(deviceId)为空或者无效时：
        //                对于IOS：
//                idfaUuid（如果有效）—>取 idfaUuid
//                idfaUuid 无效但 imei存在 —>取 imei
//                对于Android：
//                Androidid存在 —>取Androidid
//                Androidid不存在但imei存在 —> 取imei
        if (StringUtils.isBlank(deviceInfoBO.getDeviceId()) && StringUtils.isNotBlank(deviceInfoBO.getOsType())) {
            if (deviceInfoBO.getOsType().toUpperCase().contains("IOS") || deviceInfoBO.getOsType().toUpperCase().contains("IPHONE")) {
                String iosDeviceId = StringUtils.isNotBlank(deviceInfoBO.getIdfaUuid()) ? deviceInfoBO.getIdfaUuid() : deviceInfoBO.getImei();
                deviceInfoBO.setDeviceId(substring(128, iosDeviceId));
            } else {
                String androididDeviceId = StringUtils.isNotBlank(deviceInfoBO.getAndroidId()) ? deviceInfoBO.getAndroidId() : deviceInfoBO.getImei();
                deviceInfoBO.setDeviceId(substring(128, androididDeviceId));
            }
        }
    }
}
