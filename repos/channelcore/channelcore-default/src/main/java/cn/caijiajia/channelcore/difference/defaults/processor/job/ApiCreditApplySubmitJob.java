package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.CreditConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;


/**
 * <pre>
 * API授信重新提交修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiCreditApplySubmitJob")
public class ApiCreditApplySubmitJob extends JobExecutor {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private List<ICreditSubmitService> creditSubmitServiceList;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private ApplyCenterFeignClient applyCenterFeignClient;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiCreditApplySubmitJob executing...externalData:{}", externalData);
        final List<JSONObject> objects = JSONArray.parseArray(externalData).toJavaList(JSONObject.class);
        for (JSONObject object : objects) {
            final String applyNo = object.getString("applyNo");
            final String channel = object.getString("channel");
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
            if (userApplyLog != null) {
                final String applyInfo = userApplyLog.getApplyInfo();
                final CreditApplyRequest creditApplyRequest = JSON.parseObject(applyInfo, CreditApplyRequest.class);
                creditApplyRequest.setUid(userApplyLog.getUid());
                HttpReqContextLocal.creation();
                HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
                // 影像件处理
                if (CollectionUtils.isNotEmpty(creditSubmitServiceList)) {
                    HttpReqContextLocal.creation();
                    HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
                    creditSubmitServiceList.stream()
                            .filter(iCreditSubmitService -> iCreditSubmitService.getCreditChannel().equals(channel))
                            .findFirst()
                            .ifPresent(iCreditSubmitService -> iCreditSubmitService.beforeCreditSubmit(creditApplyRequest));
                }
                // 授信提交
                this.riskCreditApplySubmit(creditApplyRequest, userApplyLog.getUid(), userApplyLog.getLawId(), channel);
            }
        }


        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void riskCreditApplySubmit(CreditApplyRequest applyRequest, String uid, String lawId, String channel) {
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        CreditConfig creditConfig = channelConfig.getCreditConfig();
        String applyTemplate = creditConfig.getCreditTemplate();
        ParameterThreadLocal.setRequestChannel(channel);
        if (StringUtils.isBlank(applyTemplate)) {
            log.error("授信申请,渠道:{} 授信模板未配置..", channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        }
        String applyChannel = creditConfig.getApplyChannel();
        if (StringUtils.isBlank(applyChannel)) {
            log.error("授信申请,渠道:{}申请渠道未配置..", channel);
            throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        }
        boolean diversionFlag = false;
        CreditApplyRequest applyInfoBO = JSONObject.parseObject(JSONObject.toJSONString(applyRequest), CreditApplyRequest.class);
        if (applyInfoBO.getExtendData() != null) {
            diversionFlag = applyInfoBO.getExtendData().get("diversionFlag") != null && (Boolean) applyInfoBO.getExtendData().get("diversionFlag");
            applyInfoBO.getExtendData().remove("originRequest");
        }
        JSONObject body = new JSONObject();
        body.put("uid", uid);
        body.put("lawId", lawId);
        body.put("applyInfoBO", applyInfoBO);
        body.put("applyChannel", applyChannel);
        body.put("applyTemplate", applyTemplate);
        body.put("async", false);
        body.put("decisionInfo", null);
        body.put("apiChannel", channel);
        body.put("diversionFlag", diversionFlag);

        // 扩展信息(直接透传给风险)
        Map<String, Object> extendInfo = new HashMap<>();
        Object pid = applyRequest.getChannelParams() == null ? "" : applyRequest.getChannelParams().get("api_appen_audit_bryc_pid");
        extendInfo.put("api_appen_audit_bryc_pid", pid);
        body.put("extendInfo", extendInfo);
        boolean isNewContract = creditConfig.isNewContract();
        if (isNewContract) {
            body.put("appName", "api");
        }
        log.info("授信提交信息:{}", body.toJSONString());
        try {
            applyCenterFeignClient.channelApply(body);
        } catch (Exception e) {
            log.error("调用ac系统#channelApply接口异常", e);
        }
    }
}
