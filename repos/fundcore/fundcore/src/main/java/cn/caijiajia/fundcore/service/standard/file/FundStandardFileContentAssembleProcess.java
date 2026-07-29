package cn.caijiajia.fundcore.service.standard.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static cn.caijiajia.fundcore.constant.CommonConstant.LINE_SEPERATOR;

/**
 * 文件内容组装，上传S3
 *
 * @author liuchenglong
 * @date 2022/07/21/16:45
 */
@Slf4j
@Service
public class FundStandardFileContentAssembleProcess extends AbstractStandardBizFlowProcess<FileTransferBo> {

    @Autowired
    protected FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<FileTransferBo> context, FileTransferBo fileTransferBo) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileTransferBo.getFileGenType());
        String bank = fileTransferBo.getBank();
        Date externalData = fileTransferBo.getExecDate();
        try {
            List<String> dataList = fileAnalysisService.getSourceData(bank, externalData);
            if (Objects.isNull(dataList)) {
                // 避免list为空，无法遍历
                dataList = new ArrayList<>();
            }
            BigDecimal totalAmount = BigDecimal.ZERO;
            String singleAssembleResultJson;
            List<String> contentList = new ArrayList<>();
            for (String sourceData : dataList) {
                // 组装文件内容
                singleAssembleResultJson = fileAnalysisService.analysis(bank, sourceData);

                if (StringUtils.isBlank(singleAssembleResultJson)) {
                    // 组装结果为空，跳过
                    continue;
                }
                SingleAssembleResult singleAssembleResult = JSON.parseObject(singleAssembleResultJson, SingleAssembleResult.class);
                List<String> singleContentList = singleAssembleResult.getContentList();
                if (CollectionUtils.isEmpty(singleContentList)) {
                    // 组装内容为空，跳过
                    continue;
                }

                BigDecimal singleTotalAmount = Objects.isNull(singleAssembleResult.getTotalAmount())
                        ? BigDecimal.ZERO : singleAssembleResult.getTotalAmount();
                totalAmount = totalAmount.add(singleTotalAmount);
                contentList.addAll(singleContentList);
            }
            String fileContent = String.join(LINE_SEPERATOR, contentList);
            fileTransferBo.setContentLineNum(contentList.size());
            fileTransferBo.setTotalAmount(totalAmount);
            String fileHead = fileAnalysisService.assembleFileHead(fileTransferBo);
            String fileTail = fileAnalysisService.assembleFileTail(fileTransferBo);
            if (StringUtils.isNotBlank(fileHead)) {
                fileContent = StringUtils.isBlank(fileContent) ? fileHead : fileHead + LINE_SEPERATOR + fileContent;
            }
            if (StringUtils.isNotBlank(fileTail)) {
                fileContent = StringUtils.isBlank(fileContent) ? fileTail : fileContent + LINE_SEPERATOR + fileTail;
            }

            // 上传文件流
            if (!s3FileTransferService.uploadStrings(fileTransferBo.getGeneratedFilename(),
                    fileTransferBo.getContentType(), fileContent.trim())) {
                log.warn("上传S3失败");
                return createPausedProcessResult("上传S3失败", true);
            }
            context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
        } catch (Exception e) {
            log.warn("标准化-文件内容组装失败", e);
            return createPausedProcessResult("标准化-文件内容组装失败", true);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
