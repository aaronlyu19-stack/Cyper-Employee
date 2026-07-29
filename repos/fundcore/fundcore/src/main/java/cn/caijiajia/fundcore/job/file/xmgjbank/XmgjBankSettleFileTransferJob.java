package cn.caijiajia.fundcore.job.file.xmgjbank;

import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.SplitAmountConstant.SPLIT_SYMBOL_2;

/**
 * 放款日终文件
 */
@Slf4j
@JobInfo(jobName = "xmgjBankSettleFileTransferJob")
public class XmgjBankSettleFileTransferJob extends FundcoreJobExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private SettleCertService settleCertService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
        } else {
            date = DateTime.now().plusDays(-1).toDate();
        }
        Date startDate = new DateTime(date).withTimeAtStartOfDay().toDate();
        Date endDate = new DateTime(new DateTime(startDate).plusDays(1).toDate()).withTimeAtStartOfDay().toDate();
        parseFile(startDate, endDate);
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XMGJBANK.name());
        return externalData;
    }

    public void parseFile(Date startDate, Date endDate) {
//        TransLogExample transLogExample = new TransLogExample();
//        transLogExample.createCriteria()
//                .andCreatedAtBetween(startDate,endDate)
//                .andTransTypeEqualTo(TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.name())
//                .andResultEqualTo(TransResultStatus.UNKNOWN.toString());
//        List<TransLog> transLogList = transLogService.selectTransLogsWithBlobs(transLogExample);
        List<SettleCert> settleCerts = settleCertService.queryCertByResultAndApplyTimeBetween(startDate, endDate, "PROCESS");
        log.info("XmgjBankSettleFileTransferJob-settleCerts,{}", JSONObject.toJSONString(settleCerts));
        StringBuilder fileContent = new StringBuilder();
        String date = DateUtils.dateToString(startDate, DateStyle.YYYYMMDD);
        try {
            List<String> orderNos = settleCerts.stream().distinct().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(orderNos)) {
                for (String orderNo : orderNos) {
                    StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                    if (stageOrder == null) {
                        log.info("XmgjBankSettleFileTransferJob-orderNo订单号不存在，{}", orderNo);
                        continue;
                    }
                    fileContent.append(stageOrder.getTransSerial())
                            .append(SPLIT_SYMBOL_2)
                            .append(stageOrder.getLoanReceiptNo())
                            .append(SPLIT_SYMBOL_2)
                            .append(CommonConstant.LINE_SEPERATOR);
                }
            } else {
                log.info("XmgjBankSettleFileTransferJob-transLog没有需要开结清证明的订单，{},{}", date, DateUtils.dateToString(endDate, DateStyle.YYYYMMDD));
            }
        } catch (Exception e) {
            log.warn("生成文件内容失败", e);
        }
        log.info("XmgjBankSettleFileTransferJob-fileContent:{}", fileContent);
        //上传文件
        updatePlanFile(fileContent.toString(), date);
    }

    private void updatePlanFile(String content, String date) {
        // 上传文件流
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append("settel_xmgjbank").append("/").append(date).append("/").append("hb_clearance_ap_").append(date).append(".txt");
        if (!s3FileTransferService.uploadStrings(fileNameBuilder.toString(),
                ".text", content)) {
            log.warn("XmgjBankSettleFileTransferJob-上传S3失败:{}", fileNameBuilder);
        } else {
            log.info("XmgjBankSettleFileTransferJob-上传S3成功:{}", fileNameBuilder);
        }
    }
}
