package cn.caijiajia.paymentengine.service.job;

import cn.caijiajia.paymentengine.service.contract.IContractService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 协议生成结果查询任务
 * @description: 协议生成结果查询任务
 * @author: wuqingwu
 * @create: 2024/07/08 19:47
 */
@Slf4j
@JobInfo(jobName = "contractResultQueryJob")
//@RestController
//@RequestMapping("/jobTest")
public class ContractResultQueryJob extends JobExecutor {

    @Autowired
    private IContractService contractService;

    /**
     * 协议生成结果查询任务
     * @param externalData 外部参数
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        ContractResultQueryJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, ContractResultQueryJob.SelectJobParams.class) : new ContractResultQueryJob.SelectJobParams();
        if(selectJobParams.getSize() == null || selectJobParams.getSize() <= 0){
            selectJobParams.setSize(100);
        }
        contractService.contractResultQueryJob(selectJobParams.getSize(),selectJobParams.getDayNum(),selectJobParams.getTransSerialList());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }




    @Data
    protected static class SelectJobParams {
        private List<String> transSerialList;
        //每次处理数据量大小
        private Integer size;
        //每次处理前几天内的数据
        private Integer dayNum;
    }
}
