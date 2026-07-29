package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.channelcore.difference.defaults.processor.job.*;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.ResultHandleJobParams;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;


/**
 * 用户job自测
 *
 * @author wangtaotao
 */
@Controller
public class JobTestContoller extends BaseController {
    @Resource
    private UserApplySubmitJob userApplySubmitJob;

    @RequestMapping(value = "/testUserApplySubmitJob", method = RequestMethod.POST)
    @ResponseBody
    public JobResult testUserApplySubmitJob(String param) {
        return userApplySubmitJob.execute(param);

    }

    @Autowired
    private LendResultHandleJob lendResultHandleJob;

    @Autowired
    private RepayResultHandleJob repayResultHandleJob;

    @Autowired
    private LendResultHandleV2Job lendResultHandleV2Job;

    @Autowired
    private RepayResultHandleV2Job repayResultHandleV2Job;

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private OrderTransferJob orderTransferJob;

    @Autowired
    private OfflineAccessJob offlineAccessJob;

    @RequestMapping(value = "/testJob", method = RequestMethod.POST)
    @ResponseBody
    public JobResult testJob(@RequestBody String param) {
        JSONObject params = JSON.parseObject(param);
        String jobName = params.getString("jobName");
        if ("lendResultHandleJob".equals(jobName)) {
            ResultHandleJobParams resultHandleJobParams = params.getObject("params", ResultHandleJobParams.class);
            return lendResultHandleJob.execute(JSON.toJSONString(resultHandleJobParams));
        } else if ("repayResultHandleJob".equals(jobName)) {
            ResultHandleJobParams resultHandleJobParams = params.getObject("params", ResultHandleJobParams.class);
            return repayResultHandleJob.execute(JSON.toJSONString(resultHandleJobParams));
        } else if ("bizFlowShardingRestoreJob".equals(jobName)) {
            JSONObject jsonObject = params.getJSONObject("params");
            bizFlowClient.restoreBizFlowAndRun(jsonObject.getString("bizKey"), jsonObject.getString("bizSerial"));
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } else if ("lendResultHandleV2Job".equals(jobName)) {
            ResultHandleJobParams resultHandleJobParams = params.getObject("params", ResultHandleJobParams.class);
            return lendResultHandleV2Job.execute(JSON.toJSONString(resultHandleJobParams));
        } else if ("repayResultHandleV2Job".equals(jobName)) {
            ResultHandleJobParams resultHandleJobParams = params.getObject("params", ResultHandleJobParams.class);
            return repayResultHandleV2Job.execute(JSON.toJSONString(resultHandleJobParams));
        } else if ("orderTransferJob".equals(jobName)) {
            return orderTransferJob.execute(params.getString("params"));
        }else if ("offlineAccessJob".equals(jobName)) {
            return offlineAccessJob.execute(params.getString("params"));
        } else {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
    }

    @Autowired
    private SyncChannelAssetBankJob syncChannelAssetBankJob;

    @RequestMapping(value = "/syncChannelAssetBankJob", method = RequestMethod.POST)
    @ResponseBody
    public JobResult syncChannelAssetBankJob(@RequestBody String param) {
        return syncChannelAssetBankJob.execute(param);
    }


}
