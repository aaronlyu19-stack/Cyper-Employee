package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME;


/**
 * <pre>
 * API影像件修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiImgFixJob")
public class ApiImgFixJob extends JobExecutor {

    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private List<ICreditSubmitService> creditSubmitServiceList;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiImgFixJob executing...externalData:{}", externalData);
        final String applyNo = JSON.parseObject(externalData).getString("applyNo");
        final String channel = JSON.parseObject(externalData).getString("channel");
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(applyNo, channel);
        if (userApplyLog != null) {
            final String applyInfo = userApplyLog.getApplyInfo();
            final CreditApplyRequest creditApplyRequest = JSON.parseObject(applyInfo, CreditApplyRequest.class);
            if (CollectionUtils.isNotEmpty(creditSubmitServiceList)) {
                HttpReqContextLocal.creation();
                HttpReqContextLocal.getArgs().put(HANDLER_REQUESTROUTENAME, channel);
                creditSubmitServiceList.stream()
                        .filter(iCreditSubmitService -> iCreditSubmitService.getCreditChannel().equals(channel))
                        .findFirst()
                        .ifPresent(iCreditSubmitService -> iCreditSubmitService.beforeCreditSubmit(creditApplyRequest));
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
