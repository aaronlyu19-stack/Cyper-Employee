package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.domain.BatchJobStatus;
import cn.caijiajia.fundcore.domain.BatchJobStatusKey;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.BatchExecuteService;
import cn.caijiajia.fundcore.service.fundcore.common.BatchJobStatusService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.AnalysisCompositeService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisProcessService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.IAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.OrderIAnalysisProcessWarp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


@Service
@Slf4j
public class BatchJobSynService {

    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private AnalysisCompositeService analysisCompositeService;
    @Autowired
    private BatchExecuteService batchExecuteService;
    @Autowired
    private BankDockingProducer producer;
    @Autowired
    private OrderIAnalysisProcessWarp orderIAnalysisProcessWarp;
    @Autowired
    private BatchJobStatusService batchJobStatusService;

    private static final List<String> EMPTY_FILE_BANK_LIST = Lists.newArrayList(BankEnum.HAIERCFC.name(), BankEnum.YGXJCFC.name(), BankEnum.HAIERCASH.name());

    public JobResult executeJob(String jobTypes, Date date) {
        return executeJobUncheck(jobTypes, date, false);
    }

    public JobResult executeJobUncheck(String jobTypes, Date date, Boolean uncheck) {
        BatchJobStatusKey key = new BatchJobStatusKey(date, jobTypes, DbKeyThreadlocalStore.getBankThreadLocal());
        BatchJobStatus batchJobStatus = batchJobStatusService.selectLastOneByPrimaryKey(key);
        try {
            if (canStart(batchJobStatus)) {
                initBatchJobStatus(batchJobStatus, date, jobTypes);
                run(date, jobTypes, uncheck);
                updateStatus("DONE", date, jobTypes);
            }
        } catch (Exception e) {
            log.warn("跑批任务出错", e);
            batchJobStatusService.deleteByPrimaryKey(key);
            throw new CjjServerException(e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    private static boolean canStart(BatchJobStatus batchJobStatus) {
        return batchJobStatus == null;
    }

    public void updateStatus(String status, Date today, String type) {
        BatchJobStatus batchJobStatus = new BatchJobStatus();
        batchJobStatus.setDate(today);
        batchJobStatus.setJobType(type);
        batchJobStatus.setStatus(status);
        batchJobStatus.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
        batchJobStatusService.updateByPrimaryKeySelective(batchJobStatus);
    }

    private BatchJobStatus initBatchJobStatus(BatchJobStatus batchJobStatus, Date today, String type) {
        if (batchJobStatus == null) {
            batchJobStatus = new BatchJobStatus();
            batchJobStatus.setDate(today);
            batchJobStatus.setStatus("RUNNING");
            batchJobStatus.setLastStartAt(new Date());
            batchJobStatus.setJobType(type);
            batchJobStatus.setMaxNo("0");
            batchJobStatus.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            batchJobStatusService.insertSelective(batchJobStatus);
        }
        return batchJobStatus;
    }


    protected void run(Date date, String type, Boolean uncheck) {

        String dateStr = findReconFile(new DateTime(date).toString("yyyyMMdd"), type);
        IAnalysisService iAnalysisService = parseFile(dateStr, type);
        if (iAnalysisService instanceof IAnalysisProcessService) {
            IAnalysisProcessService iAnalysisProcessService = orderIAnalysisProcessWarp.warp((IAnalysisProcessService) iAnalysisService, uncheck);
            String bankThreadLocal = DbKeyThreadlocalStore.getBankThreadLocal();

            List<JSONObject> jsonObjects = iAnalysisProcessService.parseFile(dateStr, type);
            Boolean execute = batchExecuteService.execute(jsonObjects, job -> {
                DbKeyThreadlocalStore.setBankThreadLocal(bankThreadLocal);
                iAnalysisProcessService.process(job);
                return true;
            }, null, jsonObjects.size());
            if (!execute) {
                throw new CjjServerException(1001, "批量分期同步失败");
            } else {
                producer.sendPlanSynSuccess();
            }
        } else {
            throw new CjjServerException(1001, "对应类" + iAnalysisService.getClass().getSimpleName() + "未实现IAnalysisProcessService");
        }
    }


    public String findReconFile(String dateStr, String type) {
        try {
            // TODO 获取S3对账文件内容，S3文件通过文件网关从资方下载
            // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            StringBuilder fileNameBuilder = new StringBuilder();
            fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
            fileNameBuilder.append(type).append("/");
            fileNameBuilder.append(dateStr);
            // S3对账文件路径
            String fileName = fileNameBuilder.toString();
            log.info("对账文件路径:[{}]", fileName);
            String fileContent = s3FileTransferService.downloadString(fileName, "UTF-8");
            if (Strings.isNullOrEmpty(fileContent) && !EMPTY_FILE_BANK_LIST.contains(bank)) {
                throw new CjjServerException(ErrorResponse.REPAY_ERR_CODE, "文件获取失败");
            }
//            log.info("下载对账文件内容：{}", fileContent);
            return fileContent;
        } catch (Exception e) {
            log.warn("对账文件获取失败", e);
            throw new CjjServerException(e);
        }
    }


    public IAnalysisService parseFile(String fileStr, String type) {
        return analysisCompositeService.findAnalysisService(fileStr, type);
    }

}
