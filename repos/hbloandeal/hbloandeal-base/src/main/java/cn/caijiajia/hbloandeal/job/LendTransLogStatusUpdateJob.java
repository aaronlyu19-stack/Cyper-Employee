package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.StageOrderStatus;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.translog.TransLogSyncService;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.mapper.TransLogMapper;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@JobInfo(jobName = "LendTransLogStatusUpdateJob")
@Slf4j
public class LendTransLogStatusUpdateJob extends JobExecutor {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogSyncService transLogSyncService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private Configs configs;

    @Resource
    private TransLogMapper transLogMapper;

    @Override
    public JobResult execute(String s) {
        try {
            List<String> uidList = configs.getLendTransStatusUidList();
            int sum = 0;
            if (CollectionUtils.isNotEmpty(uidList)) {
                for (String uid : uidList) {
                    //查询借款失败流水
                    List<TransLog> transLogList = transLogService.getLendFailedTransLog(uid);
                    if (CollectionUtils.isEmpty(transLogList)) {
                        continue;
                    }
                    List<String> orderNoList = Lists.newArrayList(transLogList.stream().map(TransLog::getOrderNo).collect(Collectors.toSet()));
                    //查询订单信息
                    StageOrdersResp ordersInfo = null;
                    try {
                        ordersInfo = loanFeignClient.getOrdersInfo(uid, null,
                                orderNoList, null, false, false);
                    } catch (Exception e) {
                        log.warn("查询订单信息失败，uid: {}", uid);
                    }

                    //根据订单号归类
                    Map<String, String> orderStatusMap = Maps.newHashMap();
                    if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
                        ordersInfo.getOrdersInfoList().forEach(order -> orderStatusMap.put(order.getOrderNo(), order.getLendStatus()));
                    }
                    if (MapUtils.isEmpty(orderStatusMap)) {
                        continue;
                    }
                    int num = 0;
                    for (TransLog transLog : transLogList) {
                        if (StageOrderStatus.EXCEED.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.LENDING.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.PAY_OFF.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.WRITE_OFF.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.WRITING_OFF.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.SOLD.name().equals(orderStatusMap.get(transLog.getOrderNo()))) {
                            //更新交易状态
                            transLog.setStatus(TransStatusEnum.LEND_SUCCESS.name());
                            TransLog update = new TransLog();
                            update.setId(transLog.getId());
                            update.setStatus(transLog.getStatus());
                            //transLogMapper.updateByPrimaryKeySelective(update);
                            num += 1;
                        }
                        if (StageOrderStatus.THIRD_PAYING.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.CREATED.name().equals(orderStatusMap.get(transLog.getOrderNo()))
                                || StageOrderStatus.INVESTED.name().equals(orderStatusMap.get(transLog.getOrderNo()))) {
                            //更新交易状态
                            transLog.setStatus(TransStatusEnum.LEND_UNKNOWN.name());
                            TransLog update = new TransLog();
                            update.setId(transLog.getId());
                            update.setStatus(transLog.getStatus());
                           // transLogMapper.updateByPrimaryKeySelective(update);
                            num += 1;
                        }
                    }
                    sum += num;
                    log.info("当前更新用户：{}, 失败订单信息:{},订单笔数:{}", uid, JSONObject.toJSONString(transLogList.stream().map(TransLog::getOrderNo).collect(Collectors.toSet())), num);
                }
                log.info("本次更新交易流水总笔数:{}", sum);
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute RebuildTransLogByOrderNoJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
