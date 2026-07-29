package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.TradeBatchFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.TradeBatchFile;
import cn.caijiajia.channelcore.enums.TradeBatchFileTransfer;
import cn.caijiajia.channelcore.enums.TradeBatchProcessStatusEnum;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmOfflineAccessExecData;
import cn.caijiajia.channelcore.openapi.service.dxm.file.DxmOfflineAccessService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

import static cn.caijiajia.channelcore.openapi.entity.dxm.DxmOfflineAccessExecData.DOWNLOAD;
import static cn.caijiajia.channelcore.openapi.entity.dxm.DxmOfflineAccessExecData.UPLOAD;

/**
 * 离线撞库文件下载
 *
 * @author wuxiaoxing
 * @date 2023/8/13 0:12
 */
@JobInfo
@Slf4j
public class DxmOfflineAccessFileJob extends JobExecutor {

    /**
     * 离线撞库文件类型: 离线撞库文件
     */
    private static final String FILE_TYPE = "offlineAccess";

    @Autowired
    private DxmOfflineAccessService dxmOfflineAccessService;
    @Autowired
    private TradeBatchFileWrapMapper tradeBatchFileWrapMapper;


    /**
     * 执行作业的 方法
     * 该方法负责处理外部数据，根据批次号和限制数量下载离线访问文件
     *
     * @param externalData 包含批次号和限制数量等信息的外部数据字符串
     * @return JobResult 作业执行结果，包括成功代码和消息
     */
    @Override
    public JobResult execute(String externalData) {
        DxmOfflineAccessExecData offlineAccessExecData = JSON.parseObject(externalData, DxmOfflineAccessExecData.class);

        Integer limit = offlineAccessExecData.getLimit();
        String type = offlineAccessExecData.getType();

        if (UPLOAD.equals(type)) {
            String batchNo = getBatchNo(offlineAccessExecData);
            if (StringUtils.isBlank(batchNo)) {
                log.warn("未获取到批次号，本次不执行，externalData:{}", externalData);
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            dxmOfflineAccessService.uploadOfflineAccessFile(batchNo, limit);
        }

        if (DOWNLOAD.equals(type)) {
            // 获取批次号，未传入批次号时使用当前日期作为批次号
            String batchNo = StringUtils.isBlank(offlineAccessExecData.getBatchNo())
                    ? DateUtil.convert2Str(new Date(), DateUtil.NYR) : offlineAccessExecData.getBatchNo();
            dxmOfflineAccessService.downloadOfflineAccessFile(batchNo, limit);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 获取批次号
     * 1. 入参中包含批次号，则使用外部数据中的批次号；
     * 2. 未传入批次号，则查询最新处理中的批次文件输入对应的批次号；
     * 3. 其他，默认使用当前日期作为批次号；
     *
     * @param offlineAccessExecData job 入参
     * @return 批次号
     */
    private String getBatchNo(DxmOfflineAccessExecData offlineAccessExecData) {
        if (StringUtils.isNotBlank(offlineAccessExecData.getBatchNo())) {
            return offlineAccessExecData.getBatchNo();
        }
        TradeBatchFile tradeBatchFile = tradeBatchFileWrapMapper.findLastByChannelAndFileTypeAndFileTransfer(
                SystemConstant.DXM_ROUTENAME, FILE_TYPE, TradeBatchFileTransfer.I.name(), TradeBatchProcessStatusEnum.P.name()
        );
        return tradeBatchFile == null ? "" : tradeBatchFile.getBatchNo();
    }
}
