package cn.caijiajia.paymentengine.service.job;

import cn.caijiajia.paymentengine.repository.dto.PayTransLog;
import cn.caijiajia.paymentengine.service.banlance.IBanlanceService;
import cn.caijiajia.paymentengine.service.pay.impl.PayTransLogService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/10 15:45
 */
@Slf4j
@JobInfo(jobName = "payResultQueryJob")
//@RestController
//@RequestMapping("/jobTest")
public class PayResultQueryJob extends JobExecutor {

    @Autowired
    private IBanlanceService banlanceService;
    @Autowired
    private PayTransLogService payTransLogService;



    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        PayResultQueryJob.SelectJobParams selectJobParams = StringUtils.isNotBlank(externalData) ?
                JSON.parseObject(externalData, PayResultQueryJob.SelectJobParams.class) : new PayResultQueryJob.SelectJobParams();
        Integer shardingItem = shardingContext.getShardingItem();
        Integer shardingTotal = shardingContext.getShardingTotal();
        selectJobParams.setShardingTotal(shardingTotal == null ? 1 : shardingTotal);
        selectJobParams.setShardingItem(shardingItem == null ? 0 : shardingItem);
        dealData(selectJobParams);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void dealData(SelectJobParams selectJobParams) {

        List<PayTransLog> payTransLogList = payTransLogService.queryForResultJob(
                selectJobParams.getPayType(), selectJobParams.getResultStatusList(),
                selectJobParams.getStartUpdDate(), selectJobParams.getSize());
        if(CollectionUtils.isEmpty(payTransLogList)){
            return;
        }
        payTransLogList.forEach(item -> {
            try {
                banlanceService.schedulerQueryResult(item.getBizSerial());
            }catch (Exception e){
                log.warn("payResultQueryJob执行异常:bizSerial={},{}",item.getBizSerial(),e.getMessage());
            }

        });
    }


    @Data
    protected static class SelectJobParams {
        private String startUpdDate;

        private List<String> resultStatusList;

        private String payType;

        private Integer size;
        // 总分片数
        private Integer shardingTotal;
        // 当前分片
        private Integer shardingItem;
    }
}
