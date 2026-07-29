package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.bankgateway.common.constant.ReconDifType;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.ReconciliationDifLogMapper;
import cn.caijiajia.fundcore.mapper.ReconciliationSummaryMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Description: 放款对账文件
 * @Author: zhanghua
 * @CreateDate: 2019-09-03 16:35
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-03 16:35
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.LENDRECON)
public class JmxLendReconFileAndTransServiceImpl implements JmxFileAndTransService {

    @Autowired
    private S3FileTransferService s3FileTransferService;

    @Autowired
    protected SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;

    private static final String U_LENDRECON_FILE = "d.%s.reconcil.lend.recon";

    private static final String S3_DIFF_PATH = "Reconciliation_JMX/%s/diff/lend";

    private static final String FILE_SPLIT = ",";
    //①放款：
    //   pay_result_same_yyyyMMdd
    //   pay_result_different_yyyyMMdd
    private static final String FILE_NAME = "pay_result_%s_%s.csv";

    @Autowired
    private ReconciliationDifLogMapper reconciliationDifLogMapper;
    @Autowired
    private ReconciliationSummaryMapper reconciliationSummaryMapper;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;


    @Override
    public FileTransferNode createTransFile(FileTransferBo fileGenBo) {
        FileTransferNode finalNode = null;
        FileTransferNode transferNode = null;
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            FileGenTypeEnum fileGenType = fileGenBo.getFileGenType();
            Map<String, String> result = checkDiffFile(fileGenBo.getExecDate());
            if (!result.isEmpty()) {
                for (Map.Entry<String, String> maps : result.entrySet()) {
                    // 上传文件流
                    if (!s3FileTransferService.uploadStrings(new StringBuilder().append(String.format(S3_DIFF_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(maps.getKey()).toString(),
                            "csv", maps.getValue().trim())) {
                        log.warn("{}上传S3失败", fileGenType);
                    }
                    Map<String, Object> ext = Maps.newHashMap();
                    ext.put("fileName", maps.getKey());
                    FileTransferNode tmpNode = FileTransferNode.builder()
                            .bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                            .interfaceId(String.format(U_LENDRECON_FILE, bank.toLowerCase()))
                            .fileName(new StringBuilder().append(String.format(S3_DIFF_PATH, DateUtils.dateToString(DateUtils.addDay(fileGenBo.getExecDate(), 1), DateStyle.YYYYMMDD))).append("/").append(maps.getKey()).toString())
                            .ext(ext)
                            .build();
                    if (transferNode == null) {
                        finalNode = tmpNode;
                    } else {
                        transferNode.setNext(tmpNode);
                    }
                    transferNode = tmpNode;
                }
            }
            if (transferNode == null) {
                log.warn("当前无信息上传");
            }

        } catch (Exception e) {
            log.warn("金美信放款对账结果文件生成异常", e);
        }
        return finalNode;
    }

    //放款对账文件
    private Map<String, String> checkDiffFile(Date externalData) {
        Map<String, String> result = Maps.newHashMap();
        String fileName = String.format(FILE_NAME, "same", DateUtils.dateToString(DateUtils.addDay(externalData, 1), DateStyle.YYYYMMDD));
        ReconciliationDifLogExample reconciliationDifLogExample = new ReconciliationDifLogExample();
        reconciliationDifLogExample.createCriteria().andOrderDateEqualTo(new DateTime(externalData).withTimeAtStartOfDay().toDate())
                .andTradeTypeEqualTo("LOAN");
        List<ReconciliationDifLog> reconciliationDifLogList = reconciliationDifLogMapper.selectByExample(reconciliationDifLogExample);
        ReconciliationSummaryExample reconciliationSummaryExample = new ReconciliationSummaryExample();
        reconciliationSummaryExample.createCriteria().andSummaryOrderDateEqualTo(new DateTime(externalData).withTimeAtStartOfDay().toDate()).andTypeEqualTo("LOAN");
        List<ReconciliationSummary> reconciliationSummaries = reconciliationSummaryMapper.selectByExample(reconciliationSummaryExample);
        StringBuffer sbf = new StringBuffer("\ufeff");
        if (CollectionUtils.isNotEmpty(reconciliationDifLogList)) {
            fileName = String.format(FILE_NAME, "different", DateUtils.dateToString(DateUtils.addDay(externalData, 1), DateStyle.YYYYMMDD));
            //文件内容  “还款对账结果不一致，具体详见下方”表格中将双方不一致的明细给出来，并多一列备注写明不一致的情况
            sbf.append("（还呗金美信）放款对账文件有差异").append(System.getProperty("line.separator")).append(DateUtils.dateToString(DateUtils.addDay(externalData, 1), DateStyle.YYYYMMDD)).append(System.getProperty("line.separator"))
                    .append("还呗总笔数:").append(reconciliationSummaries.get(0).getOrderSumCountHb()).append(System.getProperty("line.separator")).append("金美信总笔数:")
                    .append(reconciliationSummaries.get(0).getOrderSumCountBank()).append("差异笔数:").append(reconciliationDifLogList.size())
                    .append(System.getProperty("line.separator"))
                    .append("还呗总金额:").append(new BigDecimal(reconciliationSummaries.get(0).getAmountHb()).divide(new BigDecimal(100)))
                    .append(System.getProperty("line.separator"))
                    .append("金美信总金额:").append(new BigDecimal(reconciliationSummaries.get(0).getAmountBank()).divide(new BigDecimal(100)))
                    .append(System.getProperty("line.separator"))
                    .append("差异金额:").append(Math.abs((new BigDecimal(reconciliationSummaries.get(0).getAmountHb()).divide(new BigDecimal(100)).subtract(
                    new BigDecimal(reconciliationSummaries.get(0).getAmountBank()).divide(new BigDecimal(100)))).floatValue())).append(System.getProperty("line.separator")).append("明细如下:")
                    .append(System.getProperty("line.separator"));
            reconciliationDifLogList.stream().forEach(reconciliationDifLog -> {
                //资方掉单
                if (reconciliationDifLog.getHbStageOrderNo() != null) {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(reconciliationDifLog.getHbStageOrderNo());
                    UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(stageOrder.getUid());
                    sbf.append(stageOrder.getTransSerial())
                            .append(FILE_SPLIT)
                            .append(stageOrder.getLoanReceiptNo()).append(FILE_SPLIT).append(userApplyInfoResp != null ? userApplyInfoResp.getName() : "*****").append(FILE_SPLIT)
                            .append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT).append(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT)
                            .append(new BigDecimal(stageOrder.getAmount()).divide(new BigDecimal(100))).append(FILE_SPLIT)
                            .append(stageOrder.getTotalStage()).append(FILE_SPLIT)
                            .append("18.2").append(FILE_SPLIT)
                            .append(ReconDifType.valueOf(reconciliationDifLog.getType()).getDescribe()).append(System.getProperty("line.separator"));
                } else {
                    //还呗掉单
                    JSONObject jsonObject = JSONObject.parseObject(reconciliationDifLog.getBankOriginalData());
                    sbf.append(jsonObject.getString("originData").split("\\,")[0]).append(FILE_SPLIT)
                            .append(jsonObject.getString("originData").split("\\,")[2]).append(FILE_SPLIT).append(jsonObject.getString("originData").split("\\,")[4]).append(FILE_SPLIT)
                            .append(DateUtils.dateToString(reconciliationDifLog.getReconDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT).append(DateUtils.dateToString(reconciliationDifLog.getOrderDate(), DateStyle.YYYYMMDD)).append(FILE_SPLIT)
                            .append(new BigDecimal(jsonObject.getString("transAmt")).divide(new BigDecimal(100))).append(FILE_SPLIT)
                            .append(jsonObject.getString("originData").split("\\,")[8]).append(FILE_SPLIT)
                            .append("18.2").append(FILE_SPLIT)
                            .append(ReconDifType.valueOf(reconciliationDifLog.getType()).getDescribe()).append(System.getProperty("line.separator"));
                }


            });
        } else {
            if (CollectionUtils.isNotEmpty(reconciliationSummaries)) {
                sbf.append("放款对账结果一致").append(System.getProperty("line.separator")).append("总共").append(reconciliationSummaries.get(0).getOrderSumCountHb()).append("笔").append(System.getProperty("line.separator"))
                        .append("总放款").append(new BigDecimal(reconciliationSummaries.get(0).getAmountHb()).divide(new BigDecimal(100)))
                        .append("元").append(System.getProperty("line.separator")).append("放款时间").append(DateUtils.dateToString(externalData, DateStyle.YYYYMMDD));
            } else {
                log.warn("ReconciliationSummary缺失{}数据", DateUtils.dateToString(externalData, DateStyle.YYYYMMDD));
            }
        }
        result.put(fileName, sbf.toString());
        return result;
    }
}

