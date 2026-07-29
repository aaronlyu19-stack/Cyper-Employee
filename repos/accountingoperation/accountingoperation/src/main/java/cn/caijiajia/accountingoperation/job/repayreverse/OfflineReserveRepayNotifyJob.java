package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.service.repayreserve.OfflineReserveRepayHandleService;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * <pre>
 * 线下还款预约失效提醒通知
 * 0~21点,查询AO未终态数据 关联loancore未结清分期的预约单
 * </pre>
 *
 * @author maxinyu
 * @date 2023/5/18
 */
@Slf4j
@JobInfo(jobName = "offlineReserveRepayNotifyJob")
public class OfflineReserveRepayNotifyJob extends JobExecutor {

    @Autowired
    private OfflineReserveRepayHandleService offlineReserveRepayHandleService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject json = JSONObject.parseObject(externalData);
        Date startDate = json.getDate("startDate");
        Date endDate = json.getDate("endDate");
        validateParam(startDate, endDate);

        offlineReserveRepayHandleService.offlineReserveRepayNotify(startDate, endDate);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 开始/结束时间全部传或全不传
     * @param stratDate
     * @param endDate
     */
    private void validateParam(Date stratDate, Date endDate) {
        if(stratDate != null && endDate == null) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "请求时间参数异常,请重试");
        } else if((stratDate == null && endDate != null)) {
            throw new CjjClientException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "请求时间参数异常,请重试");
        }
    }

}
