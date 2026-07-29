package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.service.repayreserve.EmailOfflineReserveRepayHandleService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * <pre>
 * 系统未自动销账的预约信息发送邮件
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/29
 */
@Slf4j
@JobInfo(jobName = "emailOfflineReserveRepayInfoJob")
public class EmailOfflineReserveRepayInfoJob extends BaseJob<Integer> {

    @Autowired
    private EmailOfflineReserveRepayHandleService emailOfflineReserveRepayHandleService;

    @Override
    protected List<Integer> queryNeedHandleData(Integer shardingTotal, Integer shardingItem, int limit) {
        return Collections.singletonList(1);
    }

    @Override
    protected String distributedLockKey(Integer bo) {
        return "AO:OR:emailOfflineReserveRepayInfoJob:";
    }

    /**
     * 处理逻辑
     */
    @Override
    protected void process(Integer integer) {
        log.info("emailOfflineReserveRepayInfoJob，开始处理逻辑");
        // 发送邮箱
        emailOfflineReserveRepayHandleService.sendEmail();
    }

}
