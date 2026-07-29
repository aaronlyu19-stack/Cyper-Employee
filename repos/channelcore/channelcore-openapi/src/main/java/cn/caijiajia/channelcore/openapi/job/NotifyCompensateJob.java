package cn.caijiajia.channelcore.openapi.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendResultService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultService;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/11/10 14:21
 */
@JobInfo
@Slf4j
public class NotifyCompensateJob extends JobExecutor {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private List<IRepayResultService> repayResultServiceList;
    @Autowired
    private List<ILendResultService> lendResultServiceList;
    @Autowired
    private ILendBasicService lendBasicService;
    @Override
    public JobResult execute(String externalData) {
        JSONObject jsonObject = JSON.parseObject(externalData);
        String type = jsonObject.getString("type");
        String channel = jsonObject.getString("channel");

        HttpReqContextLocal.creation();
        HttpReqContextLocal.getArgs().put(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, channel);

        if ("credit".equals(type)) {
            ICreditApplyNotifyService creditApplyNotifyService = (ICreditApplyNotifyService) restFulServiceContext.fetchRestFulService(channel, RestFulServices.CREDIT_APPLY_NOTIFY.getServiceId());
            if (creditApplyNotifyService != null) {
                String applyNo = jsonObject.getString("applyNo");
                UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
                UserApply ua = userApplyWrapMapper.getUserApply(userApplyLog.getUid(), channel);
                creditApplyNotifyService.notify(ua.getStatus(), new UserApiAccountOutBo(), ua, userApplyLog);
            }
        } else if ("repay".equals(type)) {
            String repaySerial = jsonObject.getString("repaySerial");
            RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaySerial, channel);
            if (Objects.nonNull(repayOrder)) {
                for (int i = 0; (repayResultServiceList != null
                        && i < repayResultServiceList.size()); i++) {
                    if (channel.equals(repayResultServiceList.get(i).getCreditChannel())) {
                        repayResultServiceList.get(i).repayResultNotify(repayOrder);
                    }
                }
            }
        } else if ("lend".equals(type)) {
            String lendSerial = jsonObject.getString("lendSerial");
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(lendSerial, channel);
            if (Objects.nonNull(lendOrder)) {
                for (int i = 0; (lendResultServiceList != null
                        && i < lendResultServiceList.size()); i++) {
                    if (channel.equals(lendResultServiceList.get(i).getCreditChannel())) {
                        lendResultServiceList.get(i).lendAuditResultNotify(lendSerial, channel);
                    }
                }
            }
        }

        HttpReqContextLocal.clear();

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
