package cn.caijiajia.channelcore.components.bizflow.lend.submit;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.components.bizflow.BaseProcess;
import cn.caijiajia.channelcore.components.domain.file.FileInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendApplyInfoBo;
import cn.caijiajia.channelcore.components.domain.lend.LendContext;
import cn.caijiajia.channelcore.components.service.file.FileIntegrationService;
import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.constants.enums.LendSubmitStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 功能描述：授信-用户注册
 * @author 夏宇
 * @date 2024/8/14 13:38
 */
@Service
@Slf4j
public class FileHandleProcess extends BaseProcess<LendContext> {

    @Autowired
    private FileIntegrationService fileIntegrationService;


    @Autowired
    private LendDbService lendDbService;

    @Override
    public String getName() {
        return "借款-文件转存";
    }

    /**
     * 处理授信审核处理中
     * @param processContext 流程上下文
     * @param context   提审数据上下文
     * @return 处理结果，如果处理成功流程继续执行，失败会hold住
     */
    @Override
    public ProcessResult process(ProcessContext<LendContext> processContext, LendContext context) {
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        // 获取下载的文件
        List<FileInfoBo> fileList = fileIntegrationService.getContractInfoList(lendApplyInfoBo.getChannel(), lendApplyInfoBo.getContractSnapshots());
        // 文件转存
        fileIntegrationService.sftpToOss(lendApplyInfoBo.getChannel(), lendApplyInfoBo.getUid(), lendApplyInfoBo.getOpenId(), lendApplyInfoBo.getLendSerial(), fileList, context.getConfigBo());
        lendApplyInfoBo.setFileInfoBoList(fileList);
        return createSuccessProcessResult();
    }


    @Override
    protected void handCjjServerExceptionBizStatus(LendContext context, CjjServerException exception) {
        log.info("fileHandle error", exception);
        LendApplyInfoBo lendApplyInfoBo = context.getLendApplyInfoBo();
        lendApplyInfoBo.setErrorMessage(exception.getMessage());
        lendApplyInfoBo.setErrorEnum(ChannelBusinessErrorEnum.instance(exception.getCode()));
        // 更新结果为失败
        lendDbService.updateLendOrderInfoStatus(lendApplyInfoBo.getLendSerial(), lendApplyInfoBo.getChannel(), null, LendSubmitStatusEnum.FAIL, exception.getMessage(), String.valueOf(exception.getCode()));
    }

    @Override
    protected void handExceptionBizStatus(LendContext context, Exception exception) {
        LendApplyInfoBo bizData = context.getLendApplyInfoBo();
        bizData.setErrorEnum(ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL);
        bizData.setErrorMessage("文件转存异常");
        lendDbService.updateLendOrderInfoStatus(bizData.getLendSerial(), bizData.getChannel(), null, LendSubmitStatusEnum.FAIL, bizData.getErrorMessage(), ChannelBusinessErrorEnum.LEND_SUBMIT_FAIL.getCode());
    }

    @Override
    protected boolean retryOnException(ProcessContext<LendContext> processContext, LendContext bizData, CjjServerException exception) {
        return true;
    }
}
