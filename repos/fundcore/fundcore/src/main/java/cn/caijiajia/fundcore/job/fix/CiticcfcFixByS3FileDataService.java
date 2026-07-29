package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.ReconciliationConstant;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.joda.time.DateTime;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.Date;
import java.util.Queue;
import java.util.concurrent.*;

/**
 * Created by huangshimin on 2020-06-30.
 */
@Slf4j
@Service
public class CiticcfcFixByS3FileDataService {

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private CommonService commonService;
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BizFlowFactory bizFlowFactory;

    private static ExecutorService excutorService= new ThreadPoolExecutor(10, 20,60L, TimeUnit.SECONDS,new ArrayBlockingQueue(200000));

    private static Queue<String> queue=new ArrayBlockingQueue<>(10000);

    @Async
    public void uploadFile(String bank,Date date,String supportEnum,String file) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(bank).name());
        // 约定下载路径为：Reconciliation_资方名称/对账类型/日期，日期就是文件名
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(String.format(ReconciliationConstant.RECONCILIATION_PATH, bank)).append("/");
        fileNameBuilder.append("credit").append("/");
        fileNameBuilder.append(new DateTime(date).toString("yyyyMMdd")).append("/");
        fileNameBuilder.append(file);
        // S3对账文件路径
        String fileName = fileNameBuilder.toString();
        log.info("CiticcfcFixByS3FileDataService fileName={}",fileName);
        if (s3Service.doesObjectExist(bucketName, fileName)) {
            analysisFile(fileName,supportEnum,bank);
        } else {
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    public void analysisFile(String filePath,String supportEnum,String bank) {
        String localPath = commonService.getLocalPath(filePath);
        try {
            boolean read2LocalSuc = downloadFile2Local(filePath, localPath);
            log.info("CiticcfcFixByS3FileDataService analysisFile={}",read2LocalSuc);
            if (read2LocalSuc) {
                handleRepayPlanFile(localPath,supportEnum,bank);
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponse.FTP_DOWNLOAD_FILE_ERR_CODE, ErrorResponse.FTP_DOWNLOAD_FILE_ERR_MSG);
        } finally {
            commonService.deleteTempFile(localPath);
        }
    }

    public boolean handleRepayPlanFile(String localPath,String supportEnum,String bank) {
        String line = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(localPath))) {
            log.info("CiticcfcFixByS3FileDataService line");
            while ((line = reader.readLine()) != null) {
                CiticcfcFixTaskConsumer taskConsumer=new CiticcfcFixTaskConsumer(line,supportEnum,stageOrderMapper,creditInfoService,bizFlowFactory,bank);
                 excutorService.submit(taskConsumer);
//                if(taskResult.get()!=null){
//                    log.info("CiticcfcFixByS3FileDataService get*"+taskResult.get());
//                    queue.poll();
//                }
            }
        } catch (Exception e) {
            queue.add(line);
            log.warn("读取本地文件失败,{},{}", supportEnum,line, e);
        }finally {
//            excutorService.shutdown();
//            try {
//                while(!excutorService.awaitTermination(20,TimeUnit.SECONDS)){ //20s
//                    log.info("[CiticcfcFixByS3FileDataService] 文件子任务尚未跑完={}",localPath);
//                }
//            } catch (Throwable e) {
//                excutorService.shutdownNow();
//                log.warn("[CiticcfcFixByS3FileDataService] 文件子任务等待异常={},error={}",localPath,e.getMessage());
//                throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.UNKNOWN_ERROR_MSG);
//            }
            log.info("[CiticcfcFixByS3FileDataService] 文件子任务执行结束 queue={},localPath={}",queue,localPath);
            queue.clear();
        }
        return false;
    }

    /**
     * 从S3下载文件到本地
     *
     * @param filePath
     * @param localPath
     * @return
     */
    public boolean downloadFile2Local(String filePath, String localPath) {
        try (InputStream in = s3Service.downloadFile(bucketName, filePath); OutputStream out = new FileOutputStream(localPath)) {
            IOUtils.copy(in, out);
            return true;
        } catch (Exception e) {
            log.warn("{},下载待补件文件失败", DbKeyThreadlocalStore.getBankThreadLocal(), e);
        }
        return false;
    }
}