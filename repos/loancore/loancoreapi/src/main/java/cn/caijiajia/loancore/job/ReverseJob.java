package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.req.LoanCodeReverseReq;
import cn.caijiajia.loancore.component.bo.common.ReverseFixBo;
import cn.caijiajia.loancore.component.service.LoanCodeReverseService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * ReverseJob
 * @description: ReverseJob
 * @author: zfl
 * @create: 2025-10-28 19:53
 **/
@Slf4j
@JobInfo(jobName = "reverseJob")
public class ReverseJob extends JobExecutor {

    @Autowired
    private LoanCodeReverseService loanCodeReverseService;

    private static final String FUND = "FUND";

    private static final String CUSTOMER = "CUSTOMER";

    /**
     * 反冲
     * @param externalData externalData
     * @return JobResult
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            ReverseFixBo reverseFixBo = JSON.parseObject(externalData, ReverseFixBo.class);
            LoanCodeReverseReq req = new LoanCodeReverseReq();
            req.setUid(reverseFixBo.getUid());
            req.setBizSerial(reverseFixBo.getBizSerial());
            if (StringUtils.isEmpty(reverseFixBo.getRepairOrderType()) || !FUND.equals(reverseFixBo.getRepairOrderType())) {
                loanCodeReverseService.reverse(req);
            }
            if (StringUtils.isEmpty(reverseFixBo.getRepairOrderType()) || !CUSTOMER.equals(reverseFixBo.getRepairOrderType())) {
                loanCodeReverseService.fundReverse(req);
            }
        } catch (Exception e) {
            log.error("反冲失败", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "反冲失败" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
