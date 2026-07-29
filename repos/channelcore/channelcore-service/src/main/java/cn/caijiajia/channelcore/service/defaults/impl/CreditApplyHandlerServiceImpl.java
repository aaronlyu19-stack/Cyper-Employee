package cn.caijiajia.channelcore.service.defaults.impl;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcore.constants.ChannelParamConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.bizflow.BizFlowExeService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.*;
import cn.caijiajia.channelcore.service.defaults.ICreditApplyHandlerService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.service.consts.AccessInputItem.*;
import static cn.caijiajia.channelcore.service.consts.AccessInputItem.API_APPEN_AUDIT_WYD_STOCK;

/**
 * <pre>
 * 进件授信撞库服务
 * bizflow新流程
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/5
 */
@Slf4j
@Service
public class CreditApplyHandlerServiceImpl implements ICreditApplyHandlerService {

    @Autowired
    private BizFlowExeService bizFlowExeService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public DefaultResponseBody handle(CreditApplyRequest creditApplyRequest) {
        String channel = HttpReqContextLocal.getChannel();
        String creditApplyRequestStr = JSONObject.toJSONString(creditApplyRequest);
        log.info("渠道:{}授信申请参数:{}", channel, creditApplyRequestStr);

        // 幂等控制
        String creditStatus = this.queryCreditStatus(creditApplyRequest.getCuid(), creditApplyRequest.getApplyNo(), channel);
        if (CreditStatusEnum.isAccepted(creditStatus) || CreditStatusEnum.isAuditing(creditStatus)) {
            return DefaultResponseBody.success();
        }

        //渠道相关参数
        if (creditApplyRequest.getChannelParams() == null) {
            creditApplyRequest.setChannelParams(new JSONObject());
        }
        //所有渠道都持久化民族标签给魔方输入项使用
        creditApplyRequest.getChannelParams().put("api_appen_audit_nation", Optional.ofNullable(creditApplyRequest.getIdentificationInfoBO()).map(IdentificationInfoReq::getNation).orElse(null));
        // 通用渠道参数
        this.setCreditIpMark(channel, creditApplyRequest);
        // 构建params
        Map<String, Object> params = this.buildFacts(creditApplyRequest);

        BizflowResp<BizContext> bizFlowResp = bizFlowExeService.runBizFlow(BizFlowKey.CREDIT_APPLY_MAIN_PROCESS.getBizKey(), creditApplyRequest.getLawId(), BizContext.builder().creditApplyRequest(creditApplyRequest).build(), params);
        if (bizFlowResp == null) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.SERVICE_ERROR);
        }
        Map<String, Object> facts = bizFlowResp.getFacts();
        ApplyResp applyResp = FactsUtils.getFactsObj(bizFlowResp.getFacts(), "applyResp", new TypeToken<ApplyResp>() {
        });
        HttpReqContextLocal.getArgs().put("applyResp", applyResp);
        HttpReqContextLocal.getArgs().put("facts", facts);
        String creditSubmitResult = FactsUtils.getFactsString(facts, BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        String creditRefuseCode = FactsUtils.getFactsString(facts, BizFact.CREDIT_REFUSE_CODE.getCode());
        if (Indicator.Y.name().equals(creditSubmitResult)) {
            return DefaultResponseBody.success();
        }
        String errorMsg = FactsUtils.getFactsString(facts, "errorMsg");
        Object refusedMsg = HttpReqContextLocal.getArgs().get("refusedMsg");
        if (refusedMsg != null) {
            errorMsg = StringUtils.defaultIfBlank((String) refusedMsg, errorMsg);
        }
        errorMsg = StringUtils.defaultIfBlank(errorMsg, "授信进件失败");
        if (StringUtils.isBlank(creditRefuseCode)) {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.CREDIT_FAILED.getCode(), errorMsg);
        } else {
            return DefaultResponseBody.failure(ChannelBusinessErrorEnum.CREDIT_ERROR.getCode(), errorMsg);
        }

    }

    @Override
    public String queryCreditStatus(String cuid, String applyNo, String channel) {
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
        UserApply ua = userApplyWrapMapper.getUserApplyByCuidAndSerial(cuid, applyNo, channel);
        if (ua == null) {
            if (userApplyLog != null) {
                final String userApplyLogStatus = userApplyLog.getStatus();
                if (SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLogStatus)) {
                    return CreditStatusEnum.DENIED.name();
                }
                return CreditStatusEnum.AUDITING.name();
            }
            log.warn("授信查询uid:{} serial:{} 不存在..", cuid, applyNo);
            return null;
        }
        return ua.getStatus();
    }

    /**
     * 获取授信申请IP输入项
     *
     * @param creditApplyRequest
     * @return
     */
    @Override
    public void setCreditIpMark(String channel, CreditApplyRequest creditApplyRequest) {
        final boolean creditIpChannelParamSkip = configsUtil.commonSkipGray(CommonGraySwitch.CREDIT_IP_CHANNEL_PARAM_MARK, channel);
        if (creditIpChannelParamSkip) {
            return;
        }
        int ipMark = 0;
        final DeviceInfoReq deviceInfoBO = creditApplyRequest.getDeviceInfoBO();
        if (deviceInfoBO != null && StringUtils.isNotBlank(deviceInfoBO.getClientIp())) {
            ipMark = 1;
        }
        final LBSInfoReq lbsInfoBO = creditApplyRequest.getLbsInfoBO();
        if (lbsInfoBO != null && StringUtils.isNotBlank(lbsInfoBO.getIp())) {
            ipMark = 1;
        }
        // 通用渠道参数
        JSONObject channelParams = Optional.ofNullable(creditApplyRequest.getChannelParams()).orElse(new JSONObject());
        channelParams.put(CommonConsts.API_APPEN_AUDIT_APPLY_IP_INFO_MARK, ipMark);
    }

    /**
     * 构建facts
     *
     * @param creditApplyRequest
     * @return
     */
    private Map<String, Object> buildFacts(CreditApplyRequest creditApplyRequest) {
        JSONObject channelParams = Optional.ofNullable(creditApplyRequest.getChannelParams()).orElse(new JSONObject());
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("creditApplyRequest", creditApplyRequest);
        //授信撞库所需标签
        facts.put(API_APPEND_AUDIT_BRYC_PID, channelParams.get(API_APPEND_AUDIT_BRYC_PID));
        facts.put(API_APPEN_AUDIT_PPD_CREDIT_SCORE, channelParams.get(API_APPEN_AUDIT_PPD_CREDIT_SCORE));
        facts.put(API_APPEN_AUDIT_NATION, Optional.ofNullable(creditApplyRequest.getIdentificationInfoBO()).map(IdentificationInfoReq::getNation).orElse(null));
        facts.put(API_APPEN_AUDIT_BRYC_AMARK, channelParams.get(API_APPEN_AUDIT_BRYC_AMARK));
        facts.put(API_APPEN_AUDIT_BRYC_BMARK, channelParams.get(API_APPEN_AUDIT_BRYC_BMARK));
        facts.put(API_APPEN_AUDIT_BRYC_CMARK, channelParams.get(API_APPEN_AUDIT_BRYC_CMARK));
        facts.put(API_APPEN_AUDIT_BRYC_QUALITYMARK, channelParams.get(API_APPEN_AUDIT_BRYC_QUALITYMARK));
        facts.put(API_APPEN_AUDIT_WYD_STOCK, channelParams.get(API_APPEN_AUDIT_WYD_STOCK));
        Object creditCoreInfoReq = HttpReqContextLocal.getArgs().get(ChannelParamConstants.CREDITCORE_INFO_KEY);
        if (null != creditCoreInfoReq) {
            facts.put(ChannelParamConstants.CREDITCORE_INFO_KEY, creditCoreInfoReq);
        }
        return facts;
    }
}
