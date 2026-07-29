package cn.caijiajia.repayengine.service.job;

import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 还款异常数据修复job
 * @author: wuqingwu
 * @create: 2024/02/20 13:58
 */
@Slf4j
@JobInfo(jobName = "repayExceptionDataFixJob")
//@RestController
//@RequestMapping("/job")
public class RepayExceptionDataFixJob extends JobExecutor {

    @Autowired
    private IRepayApplyService repayApplyService;

    @Override
    public JobResult execute(String externalData) {
        if(StringUtils.isBlank(externalData) ){
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空");
        }
        RepayExceptionDataFixJob.JobParams jobParams = JSON.parseObject(externalData, RepayExceptionDataFixJob.JobParams.class);
        if(jobParams == null){
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "job执行参数不能为空");
        }
        try {
            repayApplyService.dealRepayExceptionData(jobParams.getWithinHour(), jobParams.getWithoutHour(), jobParams.getRepayStatusList(), jobParams.getSize());

        } catch (Exception e){
            log.warn("repayExceptionDataFixJob执行异常,{}",e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

//    @RequestMapping("/dojob")
//    public void dojob(@RequestBody JobParams jobParams){
//        repayApplyService.dealRepayExceptionData(jobParams.getWithinHour(), jobParams.getWithoutHour(), jobParams.getRepayStatusList(), jobParams.getSize());
//
//    }




    @Getter
    @Setter
    protected static class JobParams {
        /**
         * x小时内数据
         */
        private Integer withinHour;

        /**
         * x小时外数据
         */
        private Integer withoutHour;

        /**
         * 还款状态
         */
        private List<String> repayStatusList;

        /**
         * 每次执行job查询的数据量  limit size;
         */
        private Integer size;


    }
}
