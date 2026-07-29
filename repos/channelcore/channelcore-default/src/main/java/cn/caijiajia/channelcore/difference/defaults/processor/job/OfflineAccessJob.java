package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.OfflineAccessWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.OfflineAccess;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.difference.defaults.handle.access.AccessHandlerService;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.access.AccessExtendRequest;
import cn.caijiajia.channelcore.enums.*;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.job.OfflineAccessExternalData;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 离线撞库执行
 *
 * @author wuxiaoxing
 * @date 2025/2/24 11:03
 */
@Slf4j
@JobInfo
public class OfflineAccessJob extends JobExecutor {

    @Autowired
    private OfflineAccessWrapMapper offlineAccessWrapMapper;

    @Autowired
    private AccessHandlerService accessHandlerService;
    @Autowired
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;

    /**
     * 文件类型: 离线撞库
     */
    private static final String FILE_TYPE = "offlineAccess";

    /**
     * 执行作业的方法
     * 该方法负责处理外部数据，通过调度器进行批量处理，并返回作业执行结果
     * <p>
     * {
     * "channel":"DXM",
     * "batchNo":"20250508",
     * "limit":1000,
     * "dependOnFile":"Y"
     * }
     * </p>
     *
     * @param externalData 外部传入的数据，包含作业执行所需的参数
     * @return JobResult 作业执行结果，包括状态码和消息
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData, String jobScheduleId) {
        if (Boolean.FALSE.equals(this.getRunningFlag(jobScheduleId))) {
            log.info("cancel job at loop, jobScheduleId:{}", jobScheduleId);
            return new JobResult(JobCodeMessages.CANCEL_CODE, JobCodeMessages.CANCEL_MESSAGE);
        }
        OfflineAccessExternalData offlineAccessExternalData = JSON.parseObject(externalData, OfflineAccessExternalData.class);
        String channel = offlineAccessExternalData.getChannel();
        Integer limit = offlineAccessExternalData.getLimit();
        if (StringUtils.isBlank(channel)) {
            log.error("渠道参数缺失");
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        String batchNo = getBatchNo(offlineAccessExternalData);
        if (StringUtils.isBlank(batchNo)) {
            log.warn("未获取到批次号，本次不执行，jobScheduleId:{}", jobScheduleId);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        SchedulerExt schedulerExt = SchedulerUtils.getSchedulerExt(
                offlineAccessExternalData.getOfflineExecuteThreadNum(),
                offlineAccessExternalData.getMaxWaitTaskCount()
        );
        batchDeal(shardingContext, schedulerExt, batchNo, channel, limit);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void batchDeal(ShardingContext shardingContext, SchedulerExt schedulerExt, String batchNo, String channel, Integer limit) {
        List<OfflineAccess> offlineAccessList = offlineAccessWrapMapper.queryDataByStatusWithSharding(
                batchNo, channel, OfflineAccessStatusEnum.INIT.name(),
                shardingContext.getShardingTotal(), shardingContext.getShardingItem(),
                limit
        );
        for (OfflineAccess offlineAccess : offlineAccessList) {
            try {
                SchedulerUtils.scheduler(schedulerExt, offlineAccess, this::doAccess);
            } catch (InterruptedException e) {
                log.warn("{}离线撞库执行异常", offlineAccess.getId(), e);
                Thread.currentThread().interrupt();
            }
        }
    }

    private void doAccess(OfflineAccess offlineAccess) {
        try {
            HttpReqContextLocal.creation();
            HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, offlineAccess.getChannel());
            AccessExtendRequest accessExtendRequest = new AccessExtendRequest();
            accessExtendRequest.setIdNoMd5(offlineAccess.getIdMd5());
            accessExtendRequest.setAccessWay(AccessWayEnum.OFFLINE.name());
            accessExtendRequest.setMobileMd5(offlineAccess.getMobileMd5());
            accessExtendRequest.setMd5Type(Md5TypeEnum.MD5_TYPE_MOBILECERTIFICATENO);
            accessExtendRequest.setMd5(StringUtils.isNotBlank(offlineAccess.getIdMd5()) ? offlineAccess.getIdMd5() : offlineAccess.getMobileMd5());
            accessExtendRequest.setUserId(offlineAccess.getCuid());
            accessExtendRequest.setChannel(offlineAccess.getChannel());
            DefaultResponseBody responseBody = accessHandlerService.handle(accessExtendRequest);
            if (RespChannelCoreCode.STATUS_S.getCode().equals(responseBody.getResult())) {
                offlineAccessWrapMapper.updateStatusAndSerialById(offlineAccess.getId(), OfflineAccessStatusEnum.SUCCESS.name(), offlineAccess.getCuid(), responseBody.getReasonMsg());
            } else {
                offlineAccessWrapMapper.updateStatusAndSerialById(offlineAccess.getId(), OfflineAccessStatusEnum.REJECT.name(), offlineAccess.getCuid(), responseBody.getReasonMsg());
            }
        } catch (Exception e) {
            log.warn("channel {}，idMd5 {}，mobileMd5 {}， 离线撞库失败！{}", offlineAccess.getChannel(), offlineAccess.getIdMd5(), offlineAccess.getMobileMd5(), e.getMessage());
            offlineAccessWrapMapper.updateStatusAndSerialById(offlineAccess.getId(), OfflineAccessStatusEnum.FAIL.name(), offlineAccess.getCuid(), StringUtils.substring(e.getMessage(), 0, 1000));
        } finally {
            HttpReqContextLocal.clear();
        }
    }

    /**
     * 获取批次号
     * 1. 入参中包含批次号，则使用外部数据中的批次号；
     * 2. 入参包含依赖文件标识，则查询最新处理中的批次文件输入对应的批次号；
     * 3. 其他，默认使用当前日期作为批次号；
     *
     * @param offlineAccessExternalData job 入参
     * @return 批次号
     */
    private String getBatchNo(OfflineAccessExternalData offlineAccessExternalData) {
        if (StringUtils.isNotBlank(offlineAccessExternalData.getBatchNo())) {
            return offlineAccessExternalData.getBatchNo();
        }
        String dependOnFile = offlineAccessExternalData.getDependOnFile();
        String channel = offlineAccessExternalData.getChannel();
        if (Objects.equals(dependOnFile, Indicator.Y.name())) {
            TradeBatchFile tradeBatchFile = tradeBatchFileWrapMapper.findLastByChannelAndFileTypeAndFileTransfer(
                    channel, FILE_TYPE, TradeBatchFileTransfer.I.name(), TradeBatchProcessStatusEnum.P.name()
            );
            return tradeBatchFile == null ? "" : tradeBatchFile.getBatchNo();
        }
        return DateUtil.convert2Str(new Date(), DateUtil.NYR);
    }
}
