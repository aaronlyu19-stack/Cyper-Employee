package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileGenAndTransferService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * 合并文件
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 15:53
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileMergeProcess extends AutoNameProcess<FileTransferBo> {

    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private Configs configs;

    /**
     * 查询的文件内容进行合并
     *
     * @param context
     * @param param
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo param) {
        try {
            // 查询文件生成子流程是否完全处理完成
            IFileGenAndTransferService fileGenAndTransferService = fileGenAndTransferFactory.getSupportService(param.getFileGenType());
            boolean isAllFileGenFinished = fileGenAndTransferService.isFileGenFinished(param.getBank(),
                    param.getFgBsKey(), param.getFgBizSerials());
            if (!isAllFileGenFinished) {
                return createPausedProcessResult("子文件未完全处理完成，暂停等待");
            }
            boolean isMergeSuccess = s3FileTransferService.mergeFiles(param.getSubFileNames(), param.getFileName(), param.getContentType());
            if (!isMergeSuccess) {
                log.warn("文件合并失败");
                return createPausedProcessResult("文件合并失败");
            }
//            log.info("s3FileTransferService.downloadString=[{}], fileName=[{}]", s3FileTransferService.downloadString(param.getFileName(), "GBK"), param.getFileName());

            StringBuilder sBuilder = new StringBuilder();
            sBuilder.append("u.").append(param.getBank()).append(".").append(param.getFileGenType());
            String interfaceId = sBuilder.toString().toLowerCase();
            //西藏授信信息特殊处理
            if("u.xztrustv2.custinfo".equals(interfaceId) && !"XZTRUSTV2_1".equals(param.getAssetId())){
                interfaceId="u.xztrustv2.custinfo"+"."+param.getAssetId().toLowerCase();
            }
            Map<String, Object> ext = Maps.newHashMap();
            ext.put("id", param.getBank());
            ext.put("execDateMonth", DateUtils.dateToString(param.getExecDate(),"yyyyMM"));
            ext.put("execDate", DateUtils.dateToString(param.getExecDate(),"yyyyMMdd"));
            ext.put("execDatePlusOne", DateUtils.dateToString(DateUtils.addDay(param.getExecDate(), 1),"yyyyMMdd"));
            ext.put("zjrcFileName", DateUtils.dateToString(param.getExecDate(),"yyyy-MM-dd"));
            if (StringUtils.isNotBlank(param.getAssetId())) {
                ext.put("projNo", configs.getFundAssetId().get(param.getAssetId()));
            }
            FileTransferNode node = FileTransferNode.builder()
                    .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                    .fileName(param.getFileName()).interfaceId(interfaceId)
                    .ext(ext)
                    .build();
            param.setFirst(node);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件合并失败", e);
            return createPausedProcessResult("文件合并失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
