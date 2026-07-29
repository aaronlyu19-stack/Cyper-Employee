package cn.caijiajia.fundcore.service.pipeline.v2.file;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.FileAnalysisServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.IFileAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.FileGenAndTransferFactory;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileGenAndTransferFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.REPAY_SYMBOL_SPEC;
import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_SPEC;

/**
 * 文件内容解析
 *
 * @Author wangjingyuan
 * @Date 2019-06-12 11:43
 * @Version 1.0
 **/
@Slf4j
@Service
public class FileAnalysisProcess extends AutoNameProcess<FileTransferBo> {

    @Autowired
    private FileAnalysisServiceFactory fileAnalysisServiceFactory;
    @Autowired
    private FileGenAndTransferFactory fileGenAndTransferFactory;
    @Autowired
    private S3FileTransferService s3FileTransferService;

    private static final List<String> NEED_EXT_PARAM_FUND = Lists.newArrayList(BankEnum.XZTRUSTV2.name(), BankEnum.XZTRUST.name(), BankEnum.GMTRUST.name(), BankEnum.YGXJCFC.name(), BankEnum.SNCFC.name(), BankEnum.AJTRUST.name());

    /**
     * 文件内容解析
     *
     * @param context
     * @param fileGenBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<FileTransferBo> context, FileTransferBo fileGenBo) {
        IFileAnalysisService fileAnalysisService = fileAnalysisServiceFactory
                .getSupportService(fileGenBo.getFileGenType());
        FileGenAndTransferFlowService fileGenAndTransferFlowService = fileGenAndTransferFactory
                .getSupportService(fileGenBo.getFileGenType());
        StringBuilder fileContent = new StringBuilder();
        try {
            //TODO:这里最好还要做分页
            Integer totalAmt = 0;
            List<String> orderNos = fileGenAndTransferFlowService.getGenInfos(fileGenBo.getBank(), fileGenBo.getExecDate());
            //如果是西藏信托客户信息文件
            if (FileGenTypeEnum.CUSTINFO==fileGenBo.getFileGenType() && BankEnum.XZTRUSTV2.name().equals(fileGenBo.getBank())) {
                orderNos = fileGenAndTransferFlowService.getGenInfosByAssetId(fileGenBo.getBank(), fileGenBo.getExecDate(),fileGenBo.getAssetId());
            }
            int i = 0;
            int count = 0;
            Map<String, Object> map = Maps.newHashMap();
            map.put("assetId", fileGenBo.getAssetId());
            map.put("fileDate", fileGenBo.getExecDate());
            if (CollectionUtils.isNotEmpty(orderNos)) {
                for (String item : orderNos) {
                    try {
                        String analysis;
                        if (NEED_EXT_PARAM_FUND.contains(fileGenBo.getBank())) {
                            analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item, map);
                            if (StringUtils.isBlank(analysis)) continue;
                            JSONObject jsonObject = JSONObject.parseObject(analysis);
                            totalAmt += jsonObject.getInteger("totalAmt") != null ? jsonObject.getInteger("totalAmt") : 0;
                            analysis = StringUtils.isNotBlank(jsonObject.getString("analysis")) ? jsonObject.getString("analysis") : null;
                        } else if (BankEnum.ZYXFBANK.name().equals(fileGenBo.getBank()) || BankEnum.ZYXFBANKV4.name().equals(fileGenBo.getBank())) {
                            analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                            if (StringUtils.isNotEmpty(analysis)) {
                                if (FileGenTypeEnum.REPAYDETAIL.name().equals(fileGenBo.getFileGenType().name())) {
                                    JSONObject jsonObject = JSONObject.parseObject(analysis);
                                    totalAmt += jsonObject.get("act_repay_amt") != null ? jsonObject.getInteger("act_repay_amt") : 0;
                                    analysis = jsonObject.getString("analysis");
                                }
                            }
                        } else if (BankEnum.ZYXJBANK.name().equals(fileGenBo.getBank())) {
                            analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                            if (StringUtils.isNotEmpty(analysis)) {
                                if (FileGenTypeEnum.REPAYDETAIL.name().equals(fileGenBo.getFileGenType().name())) {
                                    JSONObject jsonObject = JSONObject.parseObject(analysis);
                                    totalAmt += jsonObject.get("act_repay_amt") != null ? jsonObject.getInteger("act_repay_amt") : 0;
                                    analysis = jsonObject.getString("analysis");
                                }
                            }
                        } else if (BankEnum.MSFUND.name().equals(fileGenBo.getBank())) {
                            analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                            if (StringUtils.isNotEmpty(analysis) && analysis.split(SPLIT_SYMBOL_SPEC) != null) {
                                if (FileGenTypeEnum.REPAYDETAIL.name().equals(fileGenBo.getFileGenType().name())) {
                                    totalAmt += analysis.split(SPLIT_SYMBOL_SPEC)[6] != null ? new BigDecimal(analysis.split(SPLIT_SYMBOL_SPEC)[6]).multiply(new BigDecimal(100)).intValue() : 0;
                                }
                            }
                        } else {


                            analysis = fileAnalysisService.analysis(fileGenBo.getBank(), item);
                        }

                        if (StringUtils.isNotBlank(analysis)) {
                            // todo 这边后续要在标准化里去做优化。暂时先苟且
                            if (BankEnum.SNCFC.name().equals(fileGenBo.getBank())) {
                                analysis = new StringBuilder().append(++count).append(analysis).toString();
                            }
                            if (BankEnum.SNBANK.name().equals(fileGenBo.getBank())) {
                                ++count;
                            }
                            fileContent.append(analysis).append(CommonConstant.LINE_SEPERATOR);
                            if (BankEnum.AJTRUST.name().equals(fileGenBo.getBank())) {
//                                i += Splitter.on(",").splitToList(analysis).size();
                                ++count;
                            } else {
                                i += Splitter.on(CommonConstant.LINE_SEPERATOR).splitToList(analysis).size();
                            }
                        }
                    } catch (Exception e) {
                        log.warn("{}对应的文件内容生成失败", item, e);
                        throw e;
                    }
                }
            }

            if (BankEnum.YILLION.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append("TOTAL_COUNT|").append(i).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }

            if (BankEnum.XZTRUSTV2.name().equals(fileGenBo.getBank()) || BankEnum.XZTRUST.name().equals(fileGenBo.getBank()) || BankEnum.GMTRUST.name().equals(fileGenBo.getBank())) {
                // 西藏的还款流水文件是到借据的维度。还款清单是到期的维度
                fileContent = new StringBuilder().append(i).append("|").append(MoneyUtil.fen2Yuan(totalAmt)).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.AJTRUST.name().equals(fileGenBo.getBank()) && ((FileGenTypeEnum.MARGINFILE.name().equals(fileGenBo.getFileGenType().name())) || FileGenTypeEnum.REPAYDETAIL.name().equals(fileGenBo.getFileGenType().name()))) {
                fileContent = new StringBuilder().append(DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYY_MM_DD))
                        .append(",").append(count)
                        .append(",").append(MoneyUtil.fen2Yuan(totalAmt))
                        .append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.ZYXFBANK.name().equals(fileGenBo.getBank()) || BankEnum.ZYXFBANKV4.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(getFileHead(fileGenBo, i, totalAmt)).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.ZYXJBANK.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(getFileHead(fileGenBo, i, totalAmt)).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.MSFUND.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(i).append(REPAY_SYMBOL_SPEC).append(MoneyUtil.fen2Yuan(totalAmt)).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.SNCFC.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append("|")
                        .append(count).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.ZXBANK.name().equals(fileGenBo.getBank()) ||
                    BankEnum.ZXXWDBANK.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(getFileFirstLine(fileGenBo.getBank(), fileGenBo.getFileGenType().name(), DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYYMMDD), CollectionUtils.isNotEmpty(orderNos) ? orderNos.size() : 0))
                        .append(CommonConstant.LINE_SEPERATOR).append(fileContent).append(CommonConstant.LINE_SEPERATOR).append(getFileEndLine(CollectionUtils.isNotEmpty(orderNos) ? orderNos.size() : 0));
            }
            if (BankEnum.SNBANK.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)).append("|")
                        .append(count).append(CommonConstant.LINE_SEPERATOR).append(fileContent);
            }
            if (BankEnum.ZBBANK.name().equals(fileGenBo.getBank())) {
                fileContent = new StringBuilder().append("借据号|@|期序|@|贷款本金|@|前置费用|@|应还日期|@|实还日期|@|应还本金|@|应还利息|@|应还本息外费用|@|应还总金额|@|实还本金|@|实还利息|@|实还本息外费用|@|实还总金额|@|剩余应还本金|@|剩余应还利息|@|剩余应还本息外费用|@|剩余应还总金额|@|还款类型")
                        .append(CommonConstant.LINE_SEPERATOR).append(fileContent);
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

    private String getFileHead(FileTransferBo fileGenBo, int sum, Integer totalAmt) {
        JSONObject headJson = new JSONObject();
        headJson.put("sum_bs", sum);
        if (FileGenTypeEnum.REPAYDETAIL.name().equals(fileGenBo.getFileGenType().name())) {
            headJson.put("sum_date", DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));
            headJson.put("deducted_amt", MoneyUtil.fen2Yuan(totalAmt));
        } else {
            headJson.put("sum_dt", DateUtils.dateToString(fileGenBo.getExecDate(), DateStyle.YYYY_MM_DD.getValue()));
        }
        return headJson.toJSONString();
    }

    /**
     * 文件首行
     *
     * @param bank,fileDate,size
     * @return
     */
    private String getFileFirstLine(String bank, String fileGenType, String fileDate, Integer size) {
        // 文件首行
        StringBuilder fileFirstLine = new StringBuilder("H").append("|");
        // 流水号
        fileFirstLine.append(bank.toLowerCase()).append("_").append(fileGenType.toLowerCase()).append("_").append(fileDate).append("|");
        // 渠道编号
        fileFirstLine.append(bank.equals(BankEnum.ZXBANK.name()) ? "HBA" : "HBB").append("|");
        // 对账日期
        fileFirstLine.append(fileDate).append("|");
        // 还款总笔数
        fileFirstLine.append(size).append("|");
        // 同步时间
        fileFirstLine.append(DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_HH_MM_SS));
        return fileFirstLine.toString();
    }

    /**
     * 文件尾行
     *
     * @return
     */
    private String getFileEndLine(Integer size) {

        // 文件尾行
        StringBuilder fileEndLine = new StringBuilder("F").append("|");
        // 还款总笔数
        fileEndLine.append(size);

        return fileEndLine.toString();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
