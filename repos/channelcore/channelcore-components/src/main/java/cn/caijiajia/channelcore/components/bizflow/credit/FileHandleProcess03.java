package cn.caijiajia.channelcore.components.bizflow.credit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.credit.CreditContext;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditDbService;
import cn.caijiajia.channelcore.components.service.credit.CreditFileService;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import cn.caijiajia.channelcore.constants.enums.SubmitStatusEnum;
import cn.caijiajia.channelcore.components.domain.credit.CreditApplyInfoBo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * 功能描述：授信-用户注册
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class FileHandleProcess03 extends BaseProcess<CreditContext> {
    @Autowired
    private CreditFileService creditFileService;

    @Autowired
    private FileIntegrationService fileIntegrationService;

    @Autowired
    private CreditDbService creditDbService;

    @Override
    public String getName() {
        return "授信-文件转存";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<CreditContext> processContext, CreditContext context) {
        // 获取下载的文件
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        List<FileInfoBo> fileList = creditFileService.getFileList(creditApplyInfoBo.getChannel(), creditApplyInfoBo.getApplyInfo());
        // 文件处理
        fileIntegrationService.sftpToOss(creditApplyInfoBo.getChannel(), creditApplyInfoBo.getUid(),creditApplyInfoBo.getOpenId(), creditApplyInfoBo.getLawId(), fileList, context.getConfigBo());
        creditApplyInfoBo.setFileInfoBoList(fileList);
        return createSuccessProcessResult();
    }

    @Override
    protected void handCjjServerExceptionBizStatus(CreditContext context, CjjServerException exception) {
        log.info("fileHandle error", exception);
        CreditApplyInfoBo creditApplyInfoBo = context.getCreditApplyInfoBo();
        creditApplyInfoBo.setErrorMessage(exception.getMessage());
        creditApplyInfoBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(creditApplyInfoBo.getApplyNo(), creditApplyInfoBo.getChannel(), SubmitStatusEnum.PROCESSING, SubmitStatusEnum.FAIL, exception.getMessage(), String.valueOf(exception.getCode()));
    }

    @Override
    protected void handExceptionBizStatus(CreditContext context, Exception exception) {
        log.info("fileHandle error", exception);
        CreditApplyInfoBo bizData = context.getCreditApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.CREDIT_ERROR);
        bizData.setErrorMessage("文件转存异常");
        // 更新结果为失败
        creditDbService.updateApplyLogStatus(bizData.getApplyNo(), bizData.getChannel(), SubmitStatusEnum.PROCESSING, SubmitStatusEnum.FAIL, bizData.getErrorMessage(), ChannelBusinessErrorEnum.CREDIT_ERROR.getCode());
    }
}
