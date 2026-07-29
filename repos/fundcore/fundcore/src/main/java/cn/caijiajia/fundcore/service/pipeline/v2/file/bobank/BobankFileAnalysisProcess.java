package cn.caijiajia.fundcore.service.pipeline.v2.file.bobank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 文件内容解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 11:43
 * @Version 1.0
 **/
@Slf4j
@Service
public class BobankFileAnalysisProcess extends AutoNameProcess<FileTransferBo> {

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private StagePlanService stagePlanService;
    /**
     * 文件首行标记
     */
    public static final String FILE_FIRST_FLAG;
    /**
     * 文件尾行标记
     */
    public static final String FILE_END_FLAG;
    /**
     * 总金额占位符
     */
    public static final String TOTAL_AMOUNT_FLAG;
    /**
     * 总订单占位符
     */
    public static final String TOTAL_COUNT_FLAG;
    /**
     * 剩余应还本金总额占位符
     */
    public static final String LAST_TOTAL_PRINCIPAL_FLAG;

    static {
        FILE_FIRST_FLAG = "file_first";
        FILE_END_FLAG = "file_end";

        TOTAL_AMOUNT_FLAG = "totalAmt";
        TOTAL_COUNT_FLAG = "totalCount";

        LAST_TOTAL_PRINCIPAL_FLAG = "lastTotalPrincipal";
    }

    /**
     * 文件内容解析
     *
     * @param context
     * @param fileGenBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileGenBo) {

        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenBo.getFileGenType());
        FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory
                .getSupportService(fileGenBo.getFileGenType());
        StringBuilder fileContent = new StringBuilder();
        try {

            List<String> orderNos = fileGenAndTransferFlowService.getGenInfos(fileGenBo.getBank(), fileGenBo.getExecDate());
            if (CollectionUtils.isEmpty(orderNos)) {
                orderNos = Lists.newArrayList(FILE_FIRST_FLAG, FILE_END_FLAG);
            } else {
                orderNos.add(0, FILE_FIRST_FLAG);
                orderNos.add(FILE_END_FLAG);
            }

            // 首行内容
            String firstLineCon = "";
            // 尾行内容
            String endLineCon = "";

            if (CollectionUtils.isNotEmpty(orderNos)) {
                // 还款总金额
                BigDecimal totalAmt = new BigDecimal("0.00");
                //还款总笔数
                int totalCount = 0;

                for (String item : orderNos) {
                    String analysis = "";
                    try {
                        analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                    } catch (Exception e) {
                        log.warn("bobank还款文件解析异常,{}",item,e);
                        continue;
                    }
                    if (BobankFileAnalysisProcess.FILE_FIRST_FLAG.equals(item)) {
                        // 文件首行
                        firstLineCon = analysis;
                        continue;
                    }

                    if (BobankFileAnalysisProcess.FILE_END_FLAG.equals(item)) {
                        // 文件尾行
                        endLineCon = analysis;
                        continue;
                    }

                    if (StringUtils.isNotBlank(analysis)) {
                        totalCount++;
                        // 当前订单还款总金额
                        String repayAmt = (String) CollectionUtils.get(StringUtils.split(analysis, "|"), 5);
                        totalAmt = totalAmt.add(new BigDecimal(repayAmt));
                        fileContent.append(analysis).append(CommonConstant.LINE_SEPERATOR);
                    }
                }

                // 首行
                // 剩余应还本金总和
                BigDecimal sumPrincipalYuan = null;
                try {
                    Long countPrincipal = stagePlanService.sumPrincipalByExample(fileGenBo.getExecDate());
                    if (countPrincipal == null) {
                        countPrincipal = new Long("0");
                    }
                    BigDecimal countPrincipalBD = new BigDecimal(countPrincipal);
                    sumPrincipalYuan = countPrincipalBD.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
                } catch (Exception e) {
                    log.warn("execDate={}, sumPrincipalByExample error, ", DateUtils.getDate(fileGenBo.getExecDate()), e);
                }

                if (sumPrincipalYuan == null) {
                    sumPrincipalYuan = new BigDecimal("0");
                }
                firstLineCon = StringUtils.replace(firstLineCon, LAST_TOTAL_PRINCIPAL_FLAG, sumPrincipalYuan.toString());
                firstLineCon = StringUtils.replace(firstLineCon, TOTAL_AMOUNT_FLAG, totalAmt.toString());
                firstLineCon = StringUtils.replace(firstLineCon, TOTAL_COUNT_FLAG, String.valueOf(totalCount));

                fileContent.insert(0, firstLineCon + CommonConstant.LINE_SEPERATOR);

                // 尾行
                endLineCon = StringUtils.replace(endLineCon, TOTAL_COUNT_FLAG, String.valueOf(totalCount));
                fileContent.append(endLineCon);
            }

        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败");
        }
        try {
            // 上传文件流
            if (!s3FileTransferService.uploadStrings(fileGenBo.getFileName(),
                    fileGenBo.getContentType(), fileContent.toString().trim())) {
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

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
