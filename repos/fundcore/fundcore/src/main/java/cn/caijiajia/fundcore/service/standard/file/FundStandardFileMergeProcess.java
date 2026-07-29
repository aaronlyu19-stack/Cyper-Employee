package cn.caijiajia.fundcore.service.standard.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 标准化-文件在S3上合并
 *
 * @author liuchenglong
 * @date 2022/07/22/14:14
 */
@Service
public class FundStandardFileMergeProcess extends AbstractStandardBizFlowProcess<FileTransferBo> {

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        try {
            boolean isMergeSuccess = s3FileTransferService.mergeFiles(fileTransferBo.getSubFileNames(),
                    fileTransferBo.getAfterMergedFilename(), fileTransferBo.getContentType());
            if (isMergeSuccess) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("标准化-文件合并失败", true);
        } catch (Exception e) {
            return createPausedProcessResult("标准化-文件合并异常", true);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
