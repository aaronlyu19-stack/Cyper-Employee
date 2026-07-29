package cn.caijiajia.fundcore.job.settleCert.dybank;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.BatchExecuteService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;


@Slf4j
@JobInfo(jobName = "dybankSettleCertJob")
public class DybankSettleCertJob extends FundcoreJobExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BatchExecuteService batchExecuteService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private SettleCertService settleCertService;

    @Override
    protected void executeInternal(String externalData) {

        List<Date> applyTimeList = new ArrayList<>();
        if (StringUtils.isNotBlank(externalData)) {
            applyTimeList.add(DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD));
        } else {
            applyTimeList.add(DateTime.now().plusDays(-1).withTimeAtStartOfDay().toDate());
        }
        for (Date applyTime : applyTimeList) {
            List<SettleCert> settleCerts = settleCertService.querySettleCertByApplyTimeAndResult(applyTime, "PROCESS");

            if (CollectionUtils.isNotEmpty(settleCerts)) {
                run(settleCerts, applyTime, ReconciliationConstant.SETTLE_TYPE);
            }
        }
    }

    public String findReconFile(String loanNo, String dateStr, String type) {
        try {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            StringBuilder fileNameBuilder = new StringBuilder();
            fileNameBuilder.append(String.format(ReconciliationConstant.SETTLE_CERT_PATH, bank)).append("/");
            fileNameBuilder.append(type).append("/");
            fileNameBuilder.append(dateStr).append("/");
            fileNameBuilder.append(String.format(ReconciliationConstant.SETTLE_CERT_LOAN_PATH, loanNo));
            // S3对账文件路径
            String fileName = fileNameBuilder.toString();
            log.info("{}结清证明文件拼接路径:{}", loanNo, fileName);
            boolean fileContent = s3FileTransferService.isFileExist(fileName);
            if (!fileContent) {
                throw new CjjServerException(ErrorResponse.REPAY_ERR_CODE, "文件获取失败");
            }
            return fileName;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }

    protected void run(List<SettleCert> settleCerts, Date date, String type) {
        String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();
        Boolean execute = batchExecuteService.execute(settleCerts, settle -> {
            DbKeyThreadlocalStore.setBankThreadLocal(bankThreadLocal);
            process(settle, date, type);
            return true;
        }, null, settleCerts.size());
        if (!execute) {
            throw new CjjServerException(1001, "批量同步失败");
        } else {
            log.info("{}结清证明推送MQ完成", new DateTime(date).toString("yyyyMMdd"));
        }
    }

    public void process(SettleCert settleCert, Date date, String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(settleCert.getStageOrderNo());
        String dateTime = DateUtils.dateToString(DateUtils.addDay(stageOrder.getSettleUpAt(), 1), DateStyle.YYYYMMDD);
        String fileContent = findReconFile(stageOrder.getLoanReceiptNo(), dateTime, type);
        if (StringUtils.isNotBlank(fileContent)) {
            settleCert.setS3Path(fileContent);
            settleCert.setS3Bucket(bucketName);
            settleCert.setResult(StatusEnum.SUCCESS.name());
            settleCertService.updateByPrimaryKey(settleCert);
            sendMsg(settleCert);
        } else {
            log.warn("查询不到结清证明文件,{}", stageOrder.getStageOrderNo());
            throw new CjjServerException(1001, "查询不到结清证明文件" + stageOrder.getStageOrderNo());
        }
    }

    private void sendMsg(SettleCert settleCert) {
        Map<String, String> msg = new HashMap<>();
        msg.put("bank", settleCert.getFund());
        msg.put("orderNo", settleCert.getStageOrderNo());
        msg.put("s3Path", settleCert.getS3Path());
        msg.put("s3Bucket", bucketName);
        dockingProducer.sendSettleCertSuccessMsg(msg);
    }
}
