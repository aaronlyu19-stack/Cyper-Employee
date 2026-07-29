package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.job.esign.zjrcbank.ContractReUploadDto;
import cn.caijiajia.fundcore.job.lpr.aibank.AIBankExcelPropertyIndexMode;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.EasyExcelUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2023/7/5
 */
@Slf4j
@JobInfo(jobName = "aibankDcpContractReUploadJob")
public class AibankDcpContractReUploadJob extends JobExecutor {
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;

    @Autowired
    private ESignProducer eSignProducer;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private ContractLogService contractLogService;

    @Autowired
    private FileTransferService fileTransferService;


    @Override
    public JobResult execute(String json) {
        try {
            List<StageOrder> stageOrderList = new ArrayList<>();
            List<String> creditApplyNoList=new ArrayList<>();
            ContractReUploadDto reUploadDto = JSONObject.toJavaObject(JSONObject.parseObject(json), ContractReUploadDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(reUploadDto.getBank());
            switch (reUploadDto.getModel()) {
                case "1":
                    Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getStartDate());
                    Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getEndDate());
                    stageOrderList = stageOrderService.querySuccessStageOrderByScope(startDate, endDate);
                    break;
                case "2":
                    Date reallyDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getReallyDate());
                    stageOrderList = stageOrderService.querySuccessStageOrder(reallyDate);
                    break;
                case "3":
                    stageOrderList = stageOrderService.queryOrders(reUploadDto.getStageOrderNoList());
                    break;
                case "4":
                    stageOrderList =  stageOrderService.queryOrders(readOssFile(reUploadDto.getOssFilePath()));
                    break;
                case "5":
                    creditApplyNoList =  readOssFile(reUploadDto.getOssFilePath());
                    for(String rsv1:creditApplyNoList){
                        CreditInfo creditInfo = creditInfoService.getCreditInfoByRsv1(rsv1);
                        if(creditInfo!=null){
                            List <StageOrder> tempList =stageOrderService.getSuccessStageOrderByUidLimitByIdASC(creditInfo.getUid());
                            if(tempList!=null && tempList.size()>0){
                                stageOrderList.add(tempList.get(0));
                            }
                        }
                    }
                    break;
            }
            log.info("本次资方"+reUploadDto.getBank()+"需补传的订单数量为"+stageOrderList.size());
            int successCount=0;
            int failedCount=0;
            for(StageOrder stageOrder:stageOrderList){
                ContractLog contractLog= contractLogService.queryContractLog(stageOrder.getStageOrderNo(), reUploadDto.getContractType());
                CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                        .assetId(stageOrder.getAssetId()).build());
                //上传资方
                if(contractLog==null){
                    log.warn("订单号"+stageOrder.getStageOrderNo()+"对应的"+reUploadDto.getContractType()+"合同未生成!");
                    //TODO 这里后续可以去生成合同
                    failedCount++;
                    //生成并传输模式
                    continue;
                }
                //调用网关直接执行上传逻辑
                //直接传输模式 担保合同，借据凭证
                Map<String, Object> exts = Maps.newHashMap();
                if("u.aibankdcp.jkjjpz".equals(reUploadDto.getInterfaceId()) || "u.aibankdcp.bzhtzsph".equals(reUploadDto.getInterfaceId())) {
                    exts.put("dateStr", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
                    exts.put("stageOrderNo", stageOrder.getStageOrderNo());
                }
//                if("u.aibankdcp.bzhtzsph".equals(reUploadDto.getInterfaceId())) {
//                    exts.put("dateStr", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
//                    exts.put("fileNo", creditInfo.getRsv1());
//                }
                // 授信借款合同，个人信息使用授权书,征信授权书
                if("u.aibankdcp.xxcxjsysqs".equals(reUploadDto.getInterfaceId())
                        ||"u.aibankdcp.jkedht".equals(reUploadDto.getInterfaceId())
                        ||"u.aibankdcp.zxsqs".equals(reUploadDto.getInterfaceId())){
                    exts.put("dateStr", creditInfo.getRsv1().substring(11,19));
                    exts.put("fileNo", creditInfo.getRsv1());
                }
//                if("".equals(reUploadDto.getInterfaceId())) {
//                    exts.put("dateStr", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
//                    exts.put("stageOrderNo", stageOrder.getStageOrderNo());
//                }

                FileTransferNode tmpNode = FileTransferNode.builder().bizSerial(UUID.randomUUID().toString().replaceAll("-", ""))
                        .interfaceId(reUploadDto.getInterfaceId())
                        .fileName(contractLog.getS3Path())
                        .bank(reUploadDto.getBank())
                        .ext(exts)
                        .build();
                FileTransferResultBo result = fileTransferService.executeFileTransfer(tmpNode);
                if (result.getStatus() == StatusEnum.SUCCESS) {
                    successCount++;
                } else {
                    failedCount++;
                    log.info("补传合同--传输失败,node:{}", JSONObject.toJSONString(tmpNode));
                }
            }
            log.info("本次补传任务成功数量为："+successCount+"失败数量为"+failedCount);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("合同文件补上传异常" + e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private List<String> readOssFile(String filePath) {
        boolean isExist = s3Service.doesObjectExist(bucketName, filePath);
        log.info("读取文件是否存在，文件{}, {}", filePath, isExist);
        if (isExist) {
            InputStream inputStream = s3Service.downloadFile(bucketName, filePath);
            List<Object> objectList = EasyExcelUtil.readExcelWithModel(inputStream, AIBankExcelPropertyIndexMode.class, ExcelTypeEnum.XLSX);
            List<AIBankExcelPropertyIndexMode> aiBankFileExcelList = (List) objectList;
            return aiBankFileExcelList.stream().map(AIBankExcelPropertyIndexMode::getOuterOrderId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

}
