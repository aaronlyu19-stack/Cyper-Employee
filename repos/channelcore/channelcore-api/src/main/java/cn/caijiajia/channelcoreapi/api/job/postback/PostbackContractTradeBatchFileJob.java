package cn.caijiajia.channelcoreapi.api.job.postback;

import cn.caijiajia.channelcoreapi.api.job.recharge.BaseRechargeReconFileJob;
import cn.caijiajia.channelcoreapi.config.PostbackContractConfigs;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.contract.ContractSubScene;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileTransfer;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import cn.caijiajia.channelcoreapi.domain.file.RechargeReconFileBO;
import cn.caijiajia.channelcoreapi.service.file.impl.RechargeReconTradeBatchFileService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;

/**
 * 协议回传任务
 *
 * @author shaowei.duan
 * @date 2025-06-15
 */
@JobInfo(jobName = "postbackContractTradeBatchFileJob")
public class PostbackContractTradeBatchFileJob extends BaseRechargeReconFileJob {
//    // 协议模版Code
//    private static final List<String> FILE_CONTRACT_TEMPLATE_CODE = Arrays.asList("jsyhmydc.dbh");

    @Autowired
    private PostbackContractConfigs postbackConfigs;

    @Autowired
    private RechargeReconTradeBatchFileService rechargeReconTradeBatchFileService;

    @Override
    protected JobResult handle(RechargeReconFileBO reconFileBO) {
        reconFileBO.setPostbackContractScene(Arrays.asList(ContractSubScene.LEND_BANK_AS));
        reconFileBO.setPostbackContractTemplateCode(postbackConfigs
                .getPostbackContractConfigs()
                .get(reconFileBO.getChannel())
                .get(ContractSubScene.LEND_BANK_AS.getContractScene().name()));
        rechargeReconTradeBatchFileService.handleTradeBatchFile(reconFileBO);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    protected List<TradeBatchFileType> getFileType() {
        return Arrays.asList(TradeBatchFileType.CONTRACT_FILE);
    }

    @Override
    protected String getBatchNo(RechargeReconFileBO reconFileBO) {
        return StrUtil.format("{}-{}-{}", reconFileBO.getChannel(),
                TradeBatchFileTransfer.O.name(),
                DateUtil.format(DateUtil.yesterday(), "yyyyMMdd"));
    }

    @Override
    protected Indicator isSharding() {
        return Indicator.N;
    }

    @Override
    protected TradeBatchFileTransfer getFileTransfer() {
        return TradeBatchFileTransfer.O;
    }

}
