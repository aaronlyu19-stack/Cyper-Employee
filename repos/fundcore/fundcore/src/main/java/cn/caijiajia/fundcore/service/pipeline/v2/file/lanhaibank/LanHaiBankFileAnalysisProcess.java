package cn.caijiajia.fundcore.service.pipeline.v2.file.lanhaibank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.util.*;

/**
 * 文件内容解析
 *
 * @Author wuhw
 * @Date 2022-05-04 11:43
 * @Version 1.0
 **/
@Slf4j
@Service
public class LanHaiBankFileAnalysisProcess extends AutoNameProcess<FileTransferBo> {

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

    /**
     * 总本金占位符
     */
    public static final String TOTAL_PRINCIPAL_FLAG;


    static {
        FILE_FIRST_FLAG = "file_head";
        FILE_END_FLAG = "file_finish";

        TOTAL_AMOUNT_FLAG = "totalAmt";
        TOTAL_COUNT_FLAG = "totalCount";
        TOTAL_PRINCIPAL_FLAG = "totalPrincipal";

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
        String newFileName = "";
        String newFilePath = "";
        Map<String,String> fileMap = new HashMap<>();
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
                BigDecimal totalPrincipal = new BigDecimal("0.00");
                //还款总笔数
                int totalCount = 0;

                DateTime fileDate = DateUtil.offsetDay(fileGenBo.getExecDate(),1);
                for (String item : orderNos) {
                    String analysis = "";
                    try {
                        Map<String,Object> ext = new HashMap<>(2);
                        ext.put("fileDate", DateUtil.format(fileDate,"yyyyMMdd"));
                        analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item, ext);
                    } catch (Exception e) {
                        log.warn("lanhaibank还款文件解析异常,{}",item,e);
                        continue;
                    }
                    if (LanHaiBankFileAnalysisProcess.FILE_FIRST_FLAG.equals(item)) {
                        // 文件首行
                        firstLineCon = analysis;
                        newFileName = (String) CollectionUtils.get(StringUtils.split(analysis, "|"), 3);
                        String format = DateUtil.format(new Date(), "yyyyMMdd");
                        newFilePath = String.join("/",fileGenBo.getBank(),fileGenBo.getFileGenType().toString(),format);
                        fileGenBo.setFileName(String.join("/",newFilePath,newFileName));
                        continue;
                    }

                    if (LanHaiBankFileAnalysisProcess.FILE_END_FLAG.equals(item)) {
                        // 文件尾行
                        endLineCon = analysis;
                        continue;
                    }

                    if (StringUtils.isNotBlank(analysis)) {
                        totalCount++;
                        if(!FileGenTypeEnum.LIQUIDATION.name().equals(fileGenBo.getFileGenType().name())) {
                            // 当前订单还款总金额
                            String repayAmt = (String) CollectionUtils.get(StringUtils.split(analysis, "|"), 4);
                            totalAmt = totalAmt.add(new BigDecimal(repayAmt));
                            // 当前订单还款总本金
                            String repayPrincipal = (String) CollectionUtils.get(StringUtils.split(analysis, "|"), 8);
                            totalPrincipal = totalPrincipal.add(new BigDecimal(repayPrincipal));
                        }
                        fileContent.append(analysis).append(CommonConstant.LINE_SEPERATOR);
                    }
                }

                // 首行
                // 剩余应还本金总和
//                BigDecimal sumPrincipalYuan = null;
//                try {
//                    Long countPrincipal = stagePlanService.sumPrincipalByExample(fileGenBo.getExecDate());
//                    if (countPrincipal == null) {
//                        countPrincipal = new Long("0");
//                    }
//                    BigDecimal countPrincipalBD = new BigDecimal(countPrincipal);
//                    sumPrincipalYuan = countPrincipalBD.divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
//                } catch (Exception e) {
//                    log.warn("execDate={}, sumPrincipalByExample error, ", DateUtils.getDate(fileGenBo.getExecDate()), e);
//                }
//
//                if (sumPrincipalYuan == null) {
//                    sumPrincipalYuan = new BigDecimal("0");
//                }
                firstLineCon = StringUtils.replace(firstLineCon, TOTAL_AMOUNT_FLAG, totalAmt.toString());
                firstLineCon = StringUtils.replace(firstLineCon, TOTAL_PRINCIPAL_FLAG, totalPrincipal.toString());
                firstLineCon = StringUtils.replace(firstLineCon, TOTAL_COUNT_FLAG, String.valueOf(totalCount));

                fileContent.insert(0, firstLineCon + CommonConstant.LINE_SEPERATOR);

                // 尾行
                endLineCon = StringUtils.replace(endLineCon, TOTAL_COUNT_FLAG, String.valueOf(totalCount));
                fileContent.append(endLineCon);

                //构造md5以及OK文件
                String md5Content = DigestUtils.md5DigestAsHex(fileContent.toString().trim().getBytes());
                String okFileContent = generateOK(newFileName,fileGenBo.getFileGenType());
                String okMd5Content = DigestUtils.md5DigestAsHex(okFileContent.trim().getBytes());
                fileMap.put(String.join("/",newFilePath,newFileName),fileContent.toString().trim());
                fileMap.put(String.join("/",newFilePath,newFileName.replace(".txt",".md5")), md5Content.trim());
                fileMap.put(String.join("/",newFilePath,newFileName.replace(".txt","OK.txt")), okFileContent.trim());
                fileMap.put(String.join("/",newFilePath,newFileName.replace(".txt","OK.md5")), okMd5Content.trim());
            }

        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
            return createPausedProcessResult("生成文件内容失败");
        }
        try {
            // 上传文件流
            Set<Map.Entry<String, String>> entries = fileMap.entrySet();
            for (Map.Entry<String, String> entry:entries) {
                if (!s3FileTransferService.uploadStrings(entry.getKey(),
                        fileGenBo.getContentType(), entry.getValue())) {
                    log.warn("上传S3失败");
                    return createPausedProcessResult("上传S3失败");
                }
            }
            context.addFact(DecisionInputConstant.FACT_CONTENT_TO_GEN, YesNoEnum.NO);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("上传S3失败", e);
            return createPausedProcessResult("上传S3失败");
        }
    }

    private String generateOK(String newFileName, FileGenTypeEnum fileGenType) {
        //H域
        StringBuilder builder = new StringBuilder("H").append("|");
        //ok文件流水号
        builder.append(StringUtils.remove(UUID.randomUUID().toString(), "-")).append("|");
        String[] names = newFileName.split("_");
        // 合作方标识
        builder.append(names[1]).append("|");
        // 文件名
        builder.append(newFileName.replace(".txt","OK.txt")).append("|");
        //文件类型
        builder.append(names[3].split("\\.")[0]).append("OK").append("|");
        builder.append("1").append("|");
        builder.append(names[2]);
        builder.append(CommonConstant.LINE_SEPERATOR);
        //D域
        builder.append("D").append("|");
        builder.append(newFileName).append("|");
        builder.append(CommonConstant.LINE_SEPERATOR);
        //F域
        builder.append("F").append("|");
        builder.append("1").append("|");
        return builder.toString();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
