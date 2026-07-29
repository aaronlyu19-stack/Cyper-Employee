package cn.caijiajia.channelcore.difference.yqg.job;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.yqg.service.credit.YqgCreditSubmitServiceImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 洋钱罐影像件修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "yqgImgFixJob")
public class YqgImgFixJob extends JobExecutor {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired(required = false)
    private YqgCreditSubmitServiceImpl yqgCreditSubmitService;

    @Override
    public JobResult execute(String externalData) {
        log.info("yqgImgFixJob executing...externalData:{}", externalData);
        final String applyNo = JSON.parseObject(externalData).getString("applyNo");
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, SystemConstant.YQG_ROUTENAME);
        if (userApplyLog != null) {
            final String applyInfo = userApplyLog.getApplyInfo();
            final CreditApplyRequest creditApplyRequest = JSON.parseObject(applyInfo, CreditApplyRequest.class);
            yqgCreditSubmitService.beforeCreditSubmit(creditApplyRequest);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
