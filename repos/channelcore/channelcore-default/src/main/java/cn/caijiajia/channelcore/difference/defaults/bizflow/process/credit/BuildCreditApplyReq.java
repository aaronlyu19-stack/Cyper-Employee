package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.service.localized.UserApplyLogLocalService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_BUILD_CREDIT_APPLY_REQ_ERROR;
import static cn.caijiajia.channelcore.service.consts.CommonConsts.ACCESS_OUTPUT_DATA;

/**
 * <pre>
 * 构建授信请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("buildCreditApplyReq")
public class BuildCreditApplyReq extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private UserInfoWrapMapper userInfoWrapMapper;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private IUserApplyService userApplyService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        String channel = creditApplyRequest.getChannel();
        String lawId = creditApplyRequest.getLawId();
        String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);

        // 导流-轻资产白名单
        Map<String, Object> extendData = Optional.ofNullable(creditApplyRequest.getExtendData()).orElse(Maps.newHashMap());
        boolean diversionFlag = FactsUtils.getFactsBoolean(processContext.getFacts(), CommonConsts.ACCESS_DIVERSION_FLAG);
        String md5 = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.MD5);
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        CreditConfig creditConfig = channelConfig.getCreditConfig();
        if (creditConfig.getApiAssetLightWhiteList().contains(channel) || creditConfig.getApiAssetLightWhiteList().contains(md5)) {
            diversionFlag = true;
        }
        extendData.put(CommonConsts.ACCESS_DIVERSION_FLAG, diversionFlag);
        creditApplyRequest.setExtendData(extendData);
        String applyNo = creditApplyRequest.getApplyNo();
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(applyNo)) {
            log.warn(" 警告,授信申请参数要求不为空  uid:{} , applyNo:{}", uid, applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode());
        }
        UserInfo user = userInfoWrapMapper.queryByUidAndChannel(uid, channel);
        if (null == user) {
            log.warn(" 警告,授信用户在渠道:{}不存在 uid:{}", channel, uid);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, user.getUid());
        UserApply uaSerial = userApplyWrapMapper.getUserApplyBySerial(applyNo, channel);
        if (null != uaSerial) {
            log.warn(" 警告,授信用户在渠道:{}已存在流水号:{}", channel, applyNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST.getCode());
        }
        JSONObject channelParams = Optional.ofNullable(creditApplyRequest.getChannelParams()).orElse(new JSONObject());
        UserApply uaUid = userApplyWrapMapper.getUserApply(uid, channel);
        if (null != uaUid) {
            log.warn(" 警告,授信用户在渠道:{}存在授信uid:{}", channel, uid);
            final boolean assetAccountExpired = userApplyService.checkUserApplyAssetAccountExpired(uaUid);
            if (assetAccountExpired) {
                channelParams.put(CommonConsts.API_APPEN_AUDIT_APPLY_IS_REPEAT_RISK_MARK,true);
            }
            final boolean supportDenied = userApplyService.checkUserApplyDenied(uaUid);
            if (assetAccountExpired || supportDenied) {
                log.warn("授信用户在渠道授信已过期或支持失败重复授信:{}存在授信uid:{}", channel, uid);
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST.getCode());
            }
        }
        UserApplyLog ual = userApplyLogWrapMapper.getUserApplyLogByUidLatest(uid, channel);
        if (null != ual && SubmitStatusEnum.SUBMITING.name().equals(ual.getStatus())) {
            log.warn("用户uid:{}在渠道:{}授信处理中..", uid, channel);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST.getCode());
        }
        //保存授信日志记录 bus_user_apply_log
        JSONObject accessOutPutData = FactsUtils.getFactsObj(processContext.getFacts(), ACCESS_OUTPUT_DATA, new TypeToken<JSONObject>() {
        });
        channelParams.put("api_append_access_outs", accessOutPutData);
        creditApplyRequest.setChannelParams(channelParams);
        UserApplyLogLocalService userApplyLogLocalService = (UserApplyLogLocalService) SpringContextHelper.getBean("userApplyLogLocalService", UserApplyLogLocalService.class);
        userApplyLogLocalService.insertApplyCreditLog(uid, lawId, channel, creditApplyRequest, null, SubmitStatusEnum.INIT);
        processContext.addFact(BizFact.CREDIT_SUBMIT.getCode(), Indicator.N.name());
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("buildCreditApplyReq error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_BUILD_CREDIT_APPLY_REQ_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "构建授信请求";
    }
}
