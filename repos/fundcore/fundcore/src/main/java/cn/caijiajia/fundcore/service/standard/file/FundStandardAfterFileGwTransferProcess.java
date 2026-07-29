package cn.caijiajia.fundcore.service.standard.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.service.fundcore.file.standard.FilePersonalizationServiceFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 标准化-文件传输后流程
 *
 * @author liuchenglong
 * @date 2022/07/22/14:14
 */
@Slf4j
@Service
public class FundStandardAfterFileGwTransferProcess extends AbstractStandardBizFlowProcess<FileTransferBo> {

    @Autowired
    private FilePersonalizationServiceFactory personalizationServiceFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        try {
            personalizationServiceFactory.afterFileGwTransfer(fileTransferBo);
            return createSuccessProcessResult();
        } catch (Exception e) {
            return createPausedProcessResult("标准化-文件传输后流程异常，待重试", true);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
