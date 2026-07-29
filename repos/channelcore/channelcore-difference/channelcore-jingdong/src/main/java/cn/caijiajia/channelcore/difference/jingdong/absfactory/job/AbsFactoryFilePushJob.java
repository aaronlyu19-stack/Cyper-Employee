package cn.caijiajia.channelcore.difference.jingdong.absfactory.job;

import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.file.ReconFileBO;
import cn.caijiajia.channelcore.service.file.ReconFileService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

/**
 * <pre>
 * 云工厂对账文件
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/25
 */
@JobInfo
public class AbsFactoryFilePushJob extends JobExecutor {

    @Autowired
    private ReconFileService fileService;

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return JobResult.fail("参数为空");
        }
        final ReconFileBO reconFileBO = JSONObject.parseObject(externalData, ReconFileBO.class);
        String batchNo = Optional.ofNullable(reconFileBO.getBatchNo()).orElse(DateFormatUtils.format(DateUtil.getDateAddN(new Date(), -1), "yyyyMMdd"));
        final String channel = Optional.ofNullable(reconFileBO.getChannel()).orElseThrow(() -> new IllegalArgumentException("channel is null"));
        final String tradeFileType = Optional.ofNullable(reconFileBO.getTradeFileType()).orElseThrow(() -> new IllegalArgumentException("tradeFileType is null"));
        final Indicator supportEmptyFile = Optional.ofNullable(reconFileBO.getSupportEmptyFile()).map(Indicator::valueOf).orElse(Indicator.N);
        final String delimiter = Optional.ofNullable(reconFileBO.getDelimiter()).orElse(",");
        fileService.handleTradeBatchFile(batchNo, channel, tradeFileType, supportEmptyFile, delimiter);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
