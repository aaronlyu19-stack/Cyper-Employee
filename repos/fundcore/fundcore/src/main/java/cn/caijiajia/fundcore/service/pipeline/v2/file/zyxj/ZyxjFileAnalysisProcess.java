package cn.caijiajia.fundcore.service.pipeline.v2.file.zyxj;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ZyxjFileAnalysisProcess extends AutoNameProcess<FileTransferBo> {

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileGenBo) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenBo.getFileGenType());
        FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory
                .getSupportService(fileGenBo.getFileGenType());
        StringBuilder fileContent = new StringBuilder();
        try {
            List<String> orderNos = fileGenAndTransferFlowService.getGenInfos(fileGenBo.getBank(), fileGenBo.getExecDate());
            if (CollectionUtils.isNotEmpty(orderNos)) {
                int sumBs = 0;
                BigDecimal deductedAmt = new BigDecimal(0);
                StringBuilder fileBody = new StringBuilder();
                for (int i=0;i<orderNos.size();i++) {
                    String item = orderNos.get(i);
                    String contentStr = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                    if (i != orderNos.size()-1) {
                        fileBody.append(contentStr)
                                .append(System.getProperty("line.separator"));
                    } else {
                        fileBody.append(contentStr);
                    }
                    deductedAmt=deductedAmt.add(getDeductedAmt(contentStr));
                    sumBs++;
                }
                fileContent.append(getFileHead(fileGenBo.getExecDate(),sumBs,deductedAmt))
                        .append(System.getProperty("line.separator"))
                        .append(fileBody);
            }else{
                fileContent.append(getFileHead(fileGenBo.getExecDate(), 0, new BigDecimal(0)));
            }
        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败");
        }
        try {
            // 上传文件流
            if (!s3FileTransferService.uploadStrings(fileGenBo.getFileName(),
                    fileGenBo.getContentType(), fileContent.toString())) {
                log.warn("上传S3失败");
                return createPausedProcessResult("上传S3失败");
            }
            context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("文件写入失败", e);
            return createPausedProcessResult("文件写入失败");
        }
    }

    private String getFileHead(Date execDate, int sumBs, BigDecimal deductedAmt) {
        JSONObject fileHead = new JSONObject();
        fileHead.put("sum_date",new DateTime(execDate.getTime()).plusDays(1).toString(DateStyle.YYYY_MM_DD.getValue()));
        fileHead.put("sum_bs",sumBs);
        fileHead.put("deducted_amt",deductedAmt.toString());
        return fileHead.toJSONString();
    }

    private BigDecimal getDeductedAmt(String contentStr) {
        if (StringUtils.isEmpty(contentStr)) {
            return new BigDecimal(0);
        }
        JSONObject jsonObject = JSONObject.parseObject(contentStr);
        String repayAmt = jsonObject.getString("act_repay_amt");
        if(StringUtils.isEmpty(repayAmt)){
            return new BigDecimal(0);
        }
        return new BigDecimal(repayAmt);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
