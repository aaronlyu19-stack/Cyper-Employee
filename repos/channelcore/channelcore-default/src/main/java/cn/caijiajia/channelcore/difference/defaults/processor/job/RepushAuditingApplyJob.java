package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.DeviceInfoReq;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.integration.http.feign.applycenter.ApplyCenterFeignClient;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import com.xiaoleilu.hutool.date.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * 卡件重新推送
 * */
@JobInfo
public class RepushAuditingApplyJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ApplyCenterFeignClient applyCenterFeignClient;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public JobResult execute(String externalData) {
        PageInfo<UserApply> pageList = null;
        Date beginTime = null;
        Date endTime = null;
        String channel = null;
        Integer pageSize = null;
        if (StringUtils.isNotBlank(externalData)) {
            JSONObject exterArgument = null;
            try {
                exterArgument = JSON.parseObject(externalData);
                String starStr = exterArgument.getString("startTime");
                beginTime = DateUtil.parse(starStr);
                String endtr = exterArgument.getString("endTime");
                endTime = DateUtil.parse(endtr);
                channel = exterArgument.getString("channel");
                pageSize = exterArgument.getInteger("pageSize");
            } catch (Exception e) {
            }
        }

        if (SystemChannel.contain(channel)) {
            logger.info("channel:{} 是新流程渠道", channel);
            return new JobResult(JobCodeMessages.SUCCESS_CODE
                    , JobCodeMessages.SUCCESS_MESSAGE);
        }

        if (pageSize == null) pageSize = 10;
        int page = 1;
        do {
            try {
                pageList = this.selectPage(channel, beginTime, endTime, page, pageSize);
            } catch (Exception e) {
                logger.warn("分页查询异常....", e);
                page++;
                continue;
            }

            for (UserApply userApply :
                    pageList.getList()) {
                try {
                    UserApplyLog applyLog = userApplyLogWrapMapper
                            .getUserApplyLogByUidLatest(userApply.getUid(), userApply.getChannel());
                    if (applyLog == null) {
                        logger.info("serial:{} 获取不到进件信息", userApply.getSerial());
                        continue;
                    }
                    CreditApplyRequest applyRequest = JSON.parseObject(applyLog.getApplyInfo(), CreditApplyRequest.class);
                    DeviceInfoReq deviceInfoReq = applyRequest.getDeviceInfoBO();
                    //imei最长限制32
                    if (StringUtils.isNotBlank(deviceInfoReq.getImei()) && deviceInfoReq.getImei().length() > 32) {
                        deviceInfoReq.setImei(deviceInfoReq.getImei().substring(deviceInfoReq.getImei().length() - 32));
                    }
                    //brand最长限制30
                    if (StringUtils.isNotBlank(deviceInfoReq.getBrand()) && deviceInfoReq.getBrand().length() > 29) {
                        deviceInfoReq.setBrand(deviceInfoReq.getBrand().substring(0,29));
                    }
                    //ssid最长限制50
                    if (StringUtils.isNotBlank(deviceInfoReq.getSsid()) && deviceInfoReq.getSsid().length() > 49) {
                        deviceInfoReq.setSsid(deviceInfoReq.getSsid().substring(0,49));
                    }
                    logger.info("重新推送卡件数据报文：{}", JSON.toJSON(applyRequest));
                    ApplyResp applyResp = riskCreditApply(applyRequest, userApply.getUid(), userApply.getLawid(), userApply.getChannel());
                    logger.info("重新推送卡件数据响应：{}", JSON.toJSON(applyResp));
                } catch (Exception e) {
                    logger.warn("重新推送授信异常", e);
                }
            }

            page++;
        } while (pageList != null && pageList.isHasNextPage());

        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }

    //查找卡件的记录
    private PageInfo<UserApply> selectPage(String channel, Date beginTime,
                                           Date endTime, int page, int size) {
        PageMethod.startPage(page, size);
        List<UserApply> list = userApplyWrapMapper.findAuditingByChannelOrCreatedTimePageDescId(channel, beginTime, endTime);
        logger.info("查询到卡件的授信记录数目：{}", list.size());
        return new PageInfo<>(list);
    }

    private ApplyResp riskCreditApply(CreditApplyRequest applyRequest, String uid, String lawId, String channel) {
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        String applyTemplate = channelParam.getString("creditTemplate");
        String applyChannel = channelParam.getString("applyChannel");

        JSONObject body = new JSONObject();
        body.put("uid", uid);
        body.put("lawId", lawId);
        body.put("applyInfoBO", applyRequest);
        body.put("applyChannel", applyChannel);
        body.put("applyTemplate", applyTemplate);
        body.put("async", false);
        body.put("decisionInfo", null);
        body.put("apiChannel", channel);

        // 扩展信息(直接透传给风险)
        Map<String,Object> extendInfo=new HashMap<>();
        Object pid=applyRequest.getChannelParams()==null?""
                : applyRequest.getChannelParams().get("api_appen_audit_bryc_pid");
        extendInfo.put("api_appen_audit_bryc_pid",pid);
        body.put("extendInfo",extendInfo);

        Boolean isNewContract = channelParam.getBoolean("isNewContract");
        if (null != isNewContract && isNewContract) {
            body.put("appName", "api");
        }
        logger.info("授信提交信息:{}", body);
        return applyCenterFeignClient.channelApply(body);
    }
}
