package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.split.FileSplitServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.support.BfFlowParam;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 文件内容拆解
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 15:01
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileSplitProcess extends AutoNameProcess<FileTransferBo> {

    private static final String FILE_TRANSFER = "file_transfer";

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private FileSplitServiceFactory splitServiceFactory;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowService bfFlowService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        try {
            String bank = fileTransferBo.getBank();
            IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                    .getSupportService(fileTransferBo.getFileGenType());
            FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory
                    .getSupportService(fileTransferBo.getFileGenType());

            //TODO:这里最好还要做分页
            List<String> orderNos = fileGenAndTransferFlowService.getGenInfos(bank, fileTransferBo.getExecDate());
            if (CollectionUtils.isEmpty(orderNos)) {
                log.warn("无待上传内容");
                return createSuccessProcessResult();
            } else {
                List<BfFlowParam> bfFlowParams = Lists.newArrayList();
                for (String item : orderNos) {
                    //获取lendForm值,上传文件服务中参数涉及
                    BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(stageOrderService.getStageOrderByStageOrderNo(item).getBizSerial(),
                            BizFlowStatus.SUCCESS);
                    List<String> fileContent = Lists.newArrayList();
                    fileContent.add(fileAnalysisService.analysis(bank, item));
                    FileTransferNode node = splitServiceFactory.getSupportService(fileTransferBo.getFileGenType())
                            .splitToTransferNode(fileContent, bfFlowInfo != null ?
                                    JSONObject.parseObject(JSONObject.parseObject(bfFlowInfo.getRequestParam()).getString("value"), LendTransBo.class).getLendForm() : null);
                    Map<String, Object> ext = node.getExt();
                    FileTransferBo newBo = FileTransferBo.builder()
                            .first(node)
                            .bank(fileTransferBo.getBank())
                            .build();
                    fileTransferBo.setFirst(node);
                    BfFlowParam param = BfFlowParam.builder().bsKey(FILE_TRANSFER).bizSerial(UuidUtils.getUuid())
                            .bo(newBo).facts(Maps.newHashMap())
                            .build();
                    bfFlowParams.add(param);
                }
                // TODO 批量插入上千条数据，大事务
                bizFlowFactory.createBizFlowBatch(bfFlowParams);
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("文件拆分异常", e);
            return createPausedProcessResult("文件拆分异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
