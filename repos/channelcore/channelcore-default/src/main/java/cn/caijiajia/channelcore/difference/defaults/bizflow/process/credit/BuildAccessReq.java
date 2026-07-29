package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.feature.FeatureService;
import cn.caijiajia.channelcore.service.consts.AccessInputItem;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_BUILD_ACCESS_REQ_ERROR;
import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;

/**
 * <pre>
 * 构建撞库请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("buildAccessReq")
public class BuildAccessReq extends BaseChannelProcess {

    @Resource
    private FeatureService featureService;
    @Autowired
    private FlowNodeUtils flowNodeUtils;
    @Resource
    private ConfigsUtil configsUtil;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        flowNodeUtils.creditAccessStart();
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        UserBaseInfoReq userBaseInfoReq = creditApplyRequest.getUserBaseInfoBO();
        String mobileMd5 = MD5Util.md5Hex(userBaseInfoReq.getMobile());
        String idNoMd5 = MD5Util.md5Hex(userBaseInfoReq.getIdentificationNo());
        String productId = creditApplyRequest.getApplyProduct();
        String userId = creditApplyRequest.getUserId();
        String channel = creditApplyRequest.getChannel();
        // 构建撞库请求
        AccessInBo accessInBo = AccessInBo.builder()
                .accessStep(AccessStepEnum.CREDIT_APPLY).channel(channel)
                .idNo(userBaseInfoReq.getIdentificationNo()).idNoMd5(idNoMd5)
                .md5(idNoMd5).md5Type(Md5TypeEnum.MD5_TYPE_CERTIFICATENO)
                .mobile(userBaseInfoReq.getMobile()).mobileMd5(mobileMd5)
                .name(userBaseInfoReq.getName())
                .productId(productId).userId(userId)
                .extInfo(this.buildExtInfo(processContext.getFacts(), channel, processContext.getBizSerial()))
                .build();
        ////埋点 traceUser
        HttpReqContextLocal.creation();
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, Optional.ofNullable(accessInBo).map(AccessInBo::getMd5).orElse(""));
        // 输入项封装
        this.accessInBoHandle(creditApplyRequest, accessInBo);
        bizContext.setAccessInBo(accessInBo);
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("buildAccessReq error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_BUILD_ACCESS_REQ_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    /**
     * 撞库输入项
     *
     * @param facts
     * @param channel
     * @param bizSerial
     * @return
     */
    private JSONObject buildExtInfo(Map<String, Object> facts, String channel, String bizSerial) {
        JSONObject extInfo = new JSONObject();
        extInfo.put(CommonConsts.BIZ_SERIAL, bizSerial);
        extInfo.put(AccessInputItem.API_APPEND_AUDIT_BRYC_PID, facts.get(AccessInputItem.API_APPEND_AUDIT_BRYC_PID));
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_PPD_CREDIT_SCORE, facts.get(AccessInputItem.API_APPEN_AUDIT_PPD_CREDIT_SCORE));
        putFacts(extInfo,AccessInputItem.API_APPEN_AUDIT_NATION, facts.get(AccessInputItem.API_APPEN_AUDIT_NATION),channel);
        putFacts(extInfo,AccessInputItem.API_APPEN_AUDIT_BRYC_AMARK, facts.get(AccessInputItem.API_APPEN_AUDIT_BRYC_AMARK),channel);
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_BRYC_BMARK, facts.get(AccessInputItem.API_APPEN_AUDIT_BRYC_BMARK));
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_BRYC_CMARK, facts.get(AccessInputItem.API_APPEN_AUDIT_BRYC_CMARK));
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_BRYC_QUALITYMARK, facts.get(AccessInputItem.API_APPEN_AUDIT_BRYC_QUALITYMARK));
        extInfo.put(AccessInputItem.API_APPEN_AUDIT_WYD_STOCK, facts.get(AccessInputItem.API_APPEN_AUDIT_WYD_STOCK));
        extInfo.putAll((JSONObject) featureService.getFeature(null, channel, SceneCodeEnum.FUSE_STEP.name(), null));
        return extInfo;
    }

    /**
     * 进件输入项
     *
     * @param creditApplyRequest
     * @param accessInBo
     */
    private void accessInBoHandle(CreditApplyRequest creditApplyRequest, AccessInBo accessInBo) {
        try {
            // 透传扩展参数
            final JSONObject channelParams = creditApplyRequest.getChannelParams();
            if (channelParams != null) {
                accessInBo.getExtInfo().put(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_TYPE, channelParams.get(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_TYPE));
                accessInBo.getExtInfo().put(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_RISK_LEVEL, channelParams.get(AccessInputItem.API_APPEN_AUDIT_NWD_CUST_RISK_LEVEL));
            }
            // 身份证有效期
            IdentificationInfoReq identificationInfoBO = creditApplyRequest.getIdentificationInfoBO();
            String idCardStartDate = "";
            String idCardEndDate = "";
            if (identificationInfoBO != null) {
                String validDate = identificationInfoBO.getValidDate();
                idCardStartDate = this.getIdCardDate(validDate).get("idCardStartDate");
                idCardEndDate = this.getIdCardDate(validDate).get("idCardEndDate");
            }
            accessInBo.getExtInfo().put("idCardStartDate", StringUtils.defaultIfBlank(idCardStartDate, ""));
            accessInBo.getExtInfo().put("idCardEndDate", StringUtils.defaultIfBlank(idCardEndDate, ""));

            //(百融)二级渠道
            Map<String, Object> extendData = creditApplyRequest.getExtendData();
            Object agentId = "";
            Object agentName = "";
            if (extendData != null) {
                agentId = extendData.get("agentId") == null ? "" : extendData.get("agentId");
                agentName = extendData.get("agentName") == null ? "" : extendData.get("agentName");
            }
            putFacts(accessInBo.getExtInfo(),"agentId", agentId,creditApplyRequest.getChannel());
            accessInBo.getExtInfo().put("agentName", agentName);

            //用户信息（婚姻/学历）
            UserBaseInfoReq userBaseInfoBO = creditApplyRequest.getUserBaseInfoBO();
            String education = "";
            String marriage = "";
            if (userBaseInfoBO != null) {
                education = userBaseInfoBO.getEducationEnum() == null ? "" : userBaseInfoBO.getEducationEnum().name();
                marriage = userBaseInfoBO.getMarriageEnum() == null ? "" : userBaseInfoBO.getMarriageEnum().name();
            }
            putFacts(accessInBo.getExtInfo(),"education", education,creditApplyRequest.getChannel());
            putFacts(accessInBo.getExtInfo(),"marriage", marriage,creditApplyRequest.getChannel());

            //设备信息
            DeviceInfoReq deviceInfoBO = creditApplyRequest.getDeviceInfoBO();
            String mobileBrand = "";
            String mobileModel = "";
            if (deviceInfoBO != null) {
                mobileBrand = StringUtils.defaultIfBlank(deviceInfoBO.getBrand(), "");
                mobileModel = StringUtils.defaultIfBlank(deviceInfoBO.getModel(), "");
            }
            putFacts(accessInBo.getExtInfo(),"mobileBrand", mobileBrand,creditApplyRequest.getChannel());
            putFacts(accessInBo.getExtInfo(),"mobileModel", mobileModel,creditApplyRequest.getChannel());
        } catch (Exception e) {
            log.error("撞库输入项封装异常", e);
        }
    }

    /**
     * 获取身份证有效期
     *
     * @param validDate
     * @return
     */
    private Map<String, String> getIdCardDate(String validDate) {
        Map<String, String> validDateMap = Maps.newHashMap();
        try {
            if (StringUtils.isEmpty(validDate) || validDate.split("-").length != 2) {
                log.warn("无效的身份证有效期.validDate={}", validDate);
                return validDateMap;
            }
            String[] validDateArr = validDate.split("-");
            validDateMap.put("idCardStartDate", DateUtil.getForMatDate(validDateArr[0], SECOND_DATE_FORMAT));
            validDateMap.put("idCardEndDate", DateUtil.getForMatDate(validDateArr[1], SECOND_DATE_FORMAT));
        } catch (Exception e) {
            log.warn("未获取身份证有效期.validDate={}", validDate);
        }
        return validDateMap;
    }

    @Override
    public String getName() {
        return "构建撞库请求";
    }

    private void putFacts(JSONObject json,String key,Object value,String channel){
        if(configsUtil.isOffLineInput(key) && configsUtil.commonInGray(CommonGraySwitch.OFFLINE_INPUT,channel,null)){
            return;
        }
        json.put(key,value);
    }
}
