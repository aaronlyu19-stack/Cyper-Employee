package cn.caijiajia.channelcore.service.common.datafix;

import brave.Tracing;
import cn.caijiajia.channelcore.dal.mybatis.dao.DataRepairRecordMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;
import cn.caijiajia.channelcore.service.common.file.IOssFileService;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.Map;
import java.util.function.Consumer;

/**
 * <pre>
 * API通用数据修复服务基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
public abstract class BaseApiDataFixService {

    @Autowired
    private IOssFileService ossFileService;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    protected RepairRecordService repairRecordService;
    @Autowired
    private DataRepairRecordMapper dataRepairRecordMapper;

    /**
     * 异步执行数据修复
     *
     * @param externalData
     * @param runnable
     */
    protected void fixAsync(String externalData, Runnable runnable) {
        threadPoolTaskExecutor.submit(Tracing.current().currentTraceContext().wrap(runnable));
    }

    /**
     * 从oss文件读取数据数据修复
     *
     * @param externalData
     * @param consumer
     */
    protected void fixFromOssFile(String externalData, Consumer<Map<String, String>> consumer) {
        final String bucketName = JSON.parseObject(externalData).getString("bucketName");
        final String filePath = JSON.parseObject(externalData).getString("filePath");
        final String fieldList = JSON.parseObject(externalData).getString("fieldList");
        final String ossAccount = StringUtils.defaultIfBlank(JSON.parseObject(externalData).getString("ossAccount"), "bigdata");
        final String ossFileDelimiter = StringUtils.defaultIfBlank(JSON.parseObject(externalData).getString("ossFileDelimiter"), ",");
        final Integer nThread = JSON.parseObject(externalData).getInteger("nThread");
        final Integer maxWaitTaskCount = JSON.parseObject(externalData).getInteger("maxWaitTaskCount");
        final SchedulerExt schedulerExt = SchedulerUtils.getSchedulerExt(nThread, maxWaitTaskCount);
        ossFileService.readFile(bucketName, filePath, ossAccount, fieldList, ossFileDelimiter, consumer, schedulerExt);
    }

    /**
     * 保存修复记录
     */
    protected void saveRepairRecord(String batchNo, String uid, String channel, String status, String desc, String fixType) {
        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setBatchNo(batchNo);
        dataRepairRecord.setBizKey(fixType);
        dataRepairRecord.setUid(uid);
        dataRepairRecord.setChannel(channel);
        dataRepairRecord.setDealStatus(status);
        dataRepairRecord.setMsg(desc);
        dataRepairRecordMapper.insertSelective(dataRepairRecord);
    }

    /**
     * 保存修复记录
     */
    protected void saveRepairRecord(DataRepairRecord dataRepairRecord) {
        dataRepairRecordMapper.insertSelective(dataRepairRecord);
    }

}
