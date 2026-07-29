package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.domain.RepayLogExample;
import cn.caijiajia.hbloandeal.mapper.RepayLogMapper;
import cn.caijiajia.hbloandeal.producer.DataAnalysisProducer;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
@JobInfo(jobName = "RepaymentSuccessRateJob")
@Slf4j
public class RepaymentSuccessRateJob extends JobExecutor {
    @Autowired
    private RepayLogMapper repayLogMapper;

    @Autowired
    private DataAnalysisProducer dataAnalysisProducer;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String s) {
        try {
            log.info("RepaymentSuccessRateJob 执行开始");
            Integer timeIntervalRepayment = configs.getTimeIntervalRepayment();
            long beforeTime = timeIntervalRepayment*60*1000;

            int paySuccessNum = 0;
            int processingNum = 0;
            Date now = new Date();
            Date beforeDate = new Date(now.getTime() - beforeTime);

            RepayLogExample repayLogExample = new RepayLogExample();
            RepayLogExample.Criteria criteriaX = repayLogExample.createCriteria();
            criteriaX.andCreatedAtBetween(beforeDate,now);
            criteriaX.andParentLogIdEqualTo("");
            criteriaX.andStatusEqualTo(TransStatusEnum.PAY_SUCCESS.name());

            RepayLogExample.Criteria criteriaXX = repayLogExample.createCriteria();
            criteriaXX.andCreatedAtBetween(beforeDate,now);
            criteriaXX.andParentLogIdIsNull();
            criteriaXX.andStatusEqualTo(TransStatusEnum.PAY_SUCCESS.name());
            repayLogExample.or(criteriaXX);

            List<RepayLog> paySuccessRepayLogs = repayLogMapper.selectByExample(repayLogExample);


            RepayLogExample example = new RepayLogExample();
            RepayLogExample.Criteria criteria1 = example.createCriteria();
            criteria1.andCreatedAtBetween(beforeDate,now);
            criteria1.andParentLogIdEqualTo("");

            RepayLogExample.Criteria criteria2 = example.createCriteria();
            criteria2.andCreatedAtBetween(beforeDate,now);
            criteria2.andParentLogIdIsNull();

            example.or(criteria2);

            List<RepayLog> processingRepayLogs = repayLogMapper.selectByExample(example);

            if (CollectionUtils.isNotEmpty(paySuccessRepayLogs) && CollectionUtils.isNotEmpty(processingRepayLogs)){
                 paySuccessNum = paySuccessRepayLogs.size();
                 processingNum = processingRepayLogs.size();

                if (processingNum != 0){
                    double successRate = (double) paySuccessNum / (double) processingNum;
                    BigDecimal b = BigDecimal.valueOf(successRate);
                    successRate = b.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    String uid = processingRepayLogs.get(0).getUid();
                    dataAnalysisProducer.sendRepaymentRuccessRateMsg(successRate,uid,paySuccessNum,processingNum);
                }
            }
            log.info("RepaymentSuccessRateJob 执行结束，" + "主动还款成功数：" + paySuccessNum  +"，主动还款数："+processingNum);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }catch (Exception e){
            log.error("execute RepaymentSuccessRateJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
