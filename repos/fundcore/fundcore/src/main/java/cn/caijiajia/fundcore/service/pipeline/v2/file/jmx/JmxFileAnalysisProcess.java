package cn.caijiajia.fundcore.service.pipeline.v2.file.jmx;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx.JmxFileAndTransService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx.JmxFileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文件上传
 *
 * @Description:
 * @Author: zhanghua
 * @CreateDate: 2019-09-02 09:59
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-02 09:59
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
public class JmxFileAnalysisProcess extends AutoNameProcess<FileTransferBo> {
    @Autowired
    JmxFileGenAndTransferFactory jmxFileGenAndTransferFactory;

    /**
     * 文件内容解析
     *
     * @param context
     * @param fileGenBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileGenBo) {
        try {
            JmxFileAndTransService jmxFileAndTransService = jmxFileGenAndTransferFactory
                    .getSupportService(fileGenBo.getFileGenType());
            fileGenBo.setFirst(jmxFileAndTransService.createTransFile(fileGenBo));
        } catch (Exception e) {
            context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.YES);
            log.warn("文件写入失败", e);
            return createPausedProcessResult("文件写入失败");
        }
        context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
