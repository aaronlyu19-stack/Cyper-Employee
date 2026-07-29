package cn.caijiajia.fundcore.job.workorder;

import cn.caijiajia.customerportal.common.req.FileAddressReq;
import cn.caijiajia.customerportal.common.req.workorder.WorkOrderAddLogByCapitalReq;
import cn.caijiajia.customerportal.common.resp.CommonResp;
import cn.caijiajia.customerportal.feignclient.WorkOrderCapitalFeignClient;
import cn.caijiajia.fundcore.bo.workorder.DownloadFileGwResp;
import cn.caijiajia.fundcore.bo.workorder.HandleResultReq;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.WorkOrderInfo;
import cn.caijiajia.fundcore.domain.WorkOrderInfoExample;
import cn.caijiajia.fundcore.domain.WorkOrderOperateLog;
import cn.caijiajia.fundcore.domain.WorkOrderOperateLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.WorkOrderOparateEnum;
import cn.caijiajia.fundcore.enums.WorkOrderStatusEnum;
import cn.caijiajia.fundcore.mapper.WorkOrderInfoMapper;
import cn.caijiajia.fundcore.mapper.WorkOrderOperateLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.workorder.WorkOrderService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 客服工单追加任务处理
 */
@Slf4j
@JobInfo(jobName = "workOrderSupplementJob")
public class WorkOrderSupplementJob extends JobExecutor {

    @Resource(name = "commonThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private WorkOrderOperateLogMapper workOrderOperateLogMapper;

    @Autowired
    private WorkOrderInfoMapper workOrderInfoMapper;

    @Autowired
    private WorkOrderService workOrderService;

    @Autowired
    private WorkOrderCapitalFeignClient workOrderCapitalFeignClient;

    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行工单追加任务定时job");
        try {
            JSONObject object = JSONObject.parseObject(externalData);
            String channel = object.getString("channel");
            DbKeyThreadlocalStore.setBankThreadLocal(channel);
            WorkOrderOperateLogExample example = new WorkOrderOperateLogExample();
            example.createCriteria()
                    .andOperateTypeEqualTo(WorkOrderOparateEnum.SUPPLEMENT.name())
                    .andOperateStatusEqualTo(WorkOrderStatusEnum.INIT.name());
            
            List<WorkOrderOperateLog> pendingLogs = workOrderOperateLogMapper.selectByExample(example);
            
            if (CollectionUtils.isEmpty(pendingLogs)) {
                log.info("没有待执行的工单追加任务");
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            
            log.info("查询到待执行的工单追加任务数量:{}", pendingLogs.size());
            
            ThreadPoolExecutor executor = threadPoolTaskExecutor.getThreadPoolExecutor();
            int activeCount = executor.getActiveCount();
            int queueSize = executor.getQueue().size();
            int maxPoolSize = executor.getMaximumPoolSize();
            int availableCapacity = maxPoolSize - activeCount - queueSize;
            
            log.info("线程池状态 - 活跃线程:{}, 队列任务:{}, 最大线程数:{}, 可用容量:{}", 
                    activeCount, queueSize, maxPoolSize, availableCapacity);
            
            for (WorkOrderOperateLog operateLog : pendingLogs) {
                try {
                    int currentActive = executor.getActiveCount();
                    int currentQueue = executor.getQueue().size();
                    
                    if (currentActive + currentQueue >= maxPoolSize * 0.9) {
                        log.warn("线程池接近满载(活跃:{}, 队列:{}), 暂停提交新任务", currentActive, currentQueue);
                        break;
                    }
                    
                    threadPoolTaskExecutor.execute(() -> workOrderSupplementTask(channel,operateLog));
                    log.info("成功提交工单追加任务到线程池, 操作记录ID:{}, 资方工单号:{}", 
                            operateLog.getId(), operateLog.getChannelWorkOrderNo());
                    
                } catch (RejectedExecutionException e) {
                    log.error("线程池队列已满,无法提交任务, 操作记录ID:{}", operateLog.getId(), e);
                    break;
                } catch (Exception e) {
                    log.error("提交任务到线程池异常, 操作记录ID:{}", operateLog.getId(), e);
                }
            }
            
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            
        } catch (Exception e) {
            log.error("执行工单追加任务定时job异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "执行异常:" + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void workOrderSupplementTask(String bank, WorkOrderOperateLog operateLog) {
        log.info("开始执行工单追加任务, 操作记录ID:{}, 资方工单号:{}", 
                operateLog.getId(), operateLog.getChannelWorkOrderNo());

        DbKeyThreadlocalStore.setBankThreadLocal(bank);
        WorkOrderInfoExample example = new WorkOrderInfoExample();
        example.createCriteria().andChannelWorkOrderNoEqualTo(operateLog.getChannelWorkOrderNo());
        List<WorkOrderInfo> workOrderInfoList = workOrderInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            log.error("未查询到工单信息, 资方工单号:{}", operateLog.getChannelWorkOrderNo());
            WorkOrderOperateLog updateLog = new WorkOrderOperateLog();
            updateLog.setId(operateLog.getId());
            updateLog.setOperateStatus(WorkOrderStatusEnum.FAILED.name());
            updateLog.setUpdatedAt(new Date());
            workOrderOperateLogMapper.updateByPrimaryKeySelective(updateLog);
            return;
        }
        WorkOrderInfo workOrderInfo = workOrderInfoList.get(0);
        String channel = workOrderInfo.getChannel();
        log.info("查询到工单信息, 资方:{}", channel);

        if (!StringUtils.equals(channel, bank)) {
            log.info("工单资方与当前任务资方不一致, 跳过处理, 资方工单号:{}, 工单资方:{}, 任务资方:{}",
                    operateLog.getChannelWorkOrderNo(), channel, bank);
            return;
        }
        try {
            WorkOrderOperateLog updateLog = new WorkOrderOperateLog();
            updateLog.setId(operateLog.getId());
            updateLog.setOperateStatus(WorkOrderStatusEnum.PROCESSING.name());
            updateLog.setUpdatedAt(new Date());
            workOrderOperateLogMapper.updateByPrimaryKeySelective(updateLog);

            JSONObject operateInfo = JSONObject.parseObject(operateLog.getOperateInfo());
            String channelWorkOrderNo = operateInfo.getString("channelWorkOrderNo");
            String channelFileInfo = operateInfo.getString("channelFileInfo");
            //资方附件信息不为空的话，调用资方下载附件接口，下载到oss
            DownloadFileGwResp downloadFileGwResp = null;
            if (StringUtils.isNotBlank(channelFileInfo)) {
                downloadFileGwResp = workOrderService.downloadFiles(channel, channelWorkOrderNo, channelFileInfo);
                if (downloadFileGwResp == null || !StatusEnum.SUCCESS.equals(downloadFileGwResp.getStatus())) {
                    log.warn("工单号：{}，附件下载失败, resp:{}", channelWorkOrderNo, downloadFileGwResp);
                    return;
                }
            }

            //组装报文调用客服系统追加接口
            String content = operateInfo.getString("content");
            WorkOrderAddLogByCapitalReq req = new WorkOrderAddLogByCapitalReq();
            req.setCapitalWorkOrderNo(operateLog.getChannelWorkOrderNo());
            req.setChannelCategory(convertChannelCategory(channel));
            req.setLogContent(content);
            List<FileAddressReq> fileList = new ArrayList<>();
            if (downloadFileGwResp != null && downloadFileGwResp.getFileList() != null) {
                downloadFileGwResp.getFileList().forEach(item -> {
                    FileAddressReq file = new FileAddressReq();
                    BeanUtils.copyProperties(item, file);
                    fileList.add(file);
                });
            }
            req.setFileList(fileList);
            if (!CollectionUtils.isEmpty(fileList) &&StringUtils.isBlank(content)) {
                req.setLogContent("追加工单附件");
            }
            CommonResp<Void> resp = workOrderCapitalFeignClient.addLogByCapital(req);
            if (CommonResp.DEFAULT_SUCCESS_CODE != resp.getCode()) {
                log.warn("调用客服系统追加接口失败，资方工单号：{}", operateLog.getChannelWorkOrderNo());
                return;
            }
            updateLog = new WorkOrderOperateLog();
            updateLog.setId(operateLog.getId());
            updateLog.setOssInfo(JSONObject.toJSONString(downloadFileGwResp != null ? downloadFileGwResp.getFileList() : "{}"));
            updateLog.setOperateStatus(WorkOrderStatusEnum.COMPLETED.name());
            updateLog.setUpdatedAt(new Date());
            workOrderOperateLogMapper.updateByPrimaryKeySelective(updateLog);
            
            log.info("工单追加任务执行成功, 操作记录ID:{}", operateLog.getId());
            
        } catch (Exception e) {
            log.error("工单追加任务执行失败, 操作记录ID:{}", operateLog.getId(), e);
            WorkOrderOperateLog updateLog = new WorkOrderOperateLog();
            updateLog.setId(operateLog.getId());
            updateLog.setOperateStatus(WorkOrderStatusEnum.INIT.name());
            updateLog.setUpdatedAt(new Date());
            workOrderOperateLogMapper.updateByPrimaryKeySelective(updateLog);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private String convertChannelCategory(String channel) {
        Map<String, Map<String, Map<String, Object>>> workOrderConfig = configs.getWorkOrderConfig();
        Map<String, Map<String, Object>> customerToFundcore = workOrderConfig.get("fundcore_to_customer");
        Map<String, Object> channelConfig = customerToFundcore.get(channel);
        return channelConfig.get("channel").toString();
    }
}
