package cn.caijiajia.channelcoreapi.api.job.recon;

import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.ReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.ReconFileService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 通用对账文件推送
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/27
 */
public abstract class BaseReconFileJob extends JobExecutor {

    @Autowired
    private ReconFileService reconFileService;

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "入参不能为空");
        }
        final ReconFileBO reconFileBO = JSON.parseObject(externalData, ReconFileBO.class);
        if (StringUtils.isBlank(reconFileBO.getBatchNo())) {
            reconFileBO.setBatchNo(DateUtil.format(DateUtil.yesterday(), "yyyyMMdd"));
        }
        reconFileBO.setFileType(this.getFileType());
        ValidateUtil.validate(reconFileBO);
        // 协议对账文件单独处理,其他对账文件统一逻辑
        List<TradeBatchFileType> contractTypeList = TradeBatchFileType.contractTypeList();
        if (contractTypeList.contains(reconFileBO.getFileType())) {
            reconFileService.handleContractTradeBatchFile(reconFileBO);
        } else {
            reconFileService.handleSingleTradeBatchFile(reconFileBO);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    protected abstract TradeBatchFileType getFileType();
}
