package cn.caijiajia.accountingoperation.service.writeoff;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.delegator.LoanFeignDelegator;
import cn.caijiajia.accountingoperation.domain.StageOrderWriteOffLog;
import cn.caijiajia.accountingoperation.domain.WriteOffTransLog;
import cn.caijiajia.accountingoperation.domain.WriteOffTransLogExample;
import cn.caijiajia.accountingoperation.mapper.StageOrderWriteOffLogMapper;
import cn.caijiajia.accountingoperation.mapper.WriteOffTransLogMapper;
import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.constants.WriteOffStatusEnum;
import cn.caijiajia.loan.common.req.writeoff.WriteOffBaseReq;
import cn.caijiajia.loan.common.req.writeoff.WriteOffReq;
import cn.caijiajia.loan.common.resp.writeoff.WriteOffResp;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author LiLinZhi
 * @date 2018-08-30 下午2:50
 */
@Slf4j
@Service
public class WriteOffService {

    @Autowired
    private S3Service s3Service;

    @Autowired
    private WriteOffTransLogMapper writeOffTransLogMapper;

    @Autowired
    private StageOrderWriteOffLogMapper stageOrderWriteOffLogMapper;

    @Autowired
    private LoanFeignDelegator loanFeignDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private LoanFeignClient loanFeignClient;

    private static final String WRITE_OFF = "WRITE_OFF";

    /**
     * 核销或者出让
     *
     * @param writeOffInfo
     */
    public void writeOffOrSold(String[] writeOffInfo) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        WriteOffStatusEnum transType = WriteOffStatusEnum.valueOf(writeOffInfo[0]);
        if (writeOffInfo.length <= 6) {
            log.warn("参数异常{}", JSON.toJSONString(writeOffInfo));
            throw new CjjClientException(12001, "参数异常,请核对");
        }
        String bucketName = writeOffInfo[1];
        String filePath = writeOffInfo[2];
        String fileName = writeOffInfo[3];
        String soldTo = null;
        Date soldTime = null;

        if (WriteOffStatusEnum.SOLD.equals(transType)) {
            soldTo = writeOffInfo[4];
            try {
                soldTime = format.parse(writeOffInfo[5]); //2018-08-30 10:10:10
            } catch (Exception e) {
                log.error("时间格式转换出错，writeOffInfo : " + JSON.toJSONString(writeOffInfo), e);
                throw new CjjClientException(ErrorResponseConstants.DATE_FORMAT_ERROR_CODE, ErrorResponseConstants.DATE_FORMAT_ERROR_MSG);
            }
        }

        String batchNo = fileName.trim().split("_")[0];

        checkWriteOffLog(batchNo, transType);

        List<String> orderNoList = getOrderNoList(bucketName, filePath, fileName);
        Integer limit = configs.getCommonWorkOrder().getInteger(WRITE_OFF);
        List<List<String>> orderNosList = Lists.partition(orderNoList, limit);

        final String sold = soldTo;
        final Date soldDate = soldTime;

        orderNosList.forEach(orderNos -> {
            String transSerial = getTransSerial();
            List<StageOrderWriteOffLog> writeOffLogList = getStageOrderWriteOffLogs(transType, transSerial, batchNo, orderNos);
            for (List<StageOrderWriteOffLog> writeOffLogs : divideList(writeOffLogList)) {
                stageOrderWriteOffLogMapper.batchInsert(writeOffLogs);
            }
            WriteOffTransLog transLog = new WriteOffTransLog();
            transLog.setBatchNo(batchNo);
            transLog.setTransSerial(transSerial);
            transLog.setSoldTo(sold);
            transLog.setSoldTime(soldDate);
            transLog.setTransType(transType.toString());
            transLog.setOrderCount(writeOffLogList.size());
            writeOffTransLogMapper.insertSelective(transLog);

            WriteOffReq req = WriteOffReq.builder()
                    .soldTime(soldDate)
                    .soldTo(sold)
                    .writeOffStatus(transType)
                    .stageOrderNos(orderNos)
                    .build();
            req.setBatchNo(batchNo);
            req.setTransSerial(transSerial);
            log.warn("当前起始订单号:{}", orderNos.get(0));
//            WriteOffResp resp = loanFeignDelegator.writeOff(req);
            WriteOffResp resp = loanFeignClient.writeOff(req);
            updateWriteOffTransLog(transSerial, resp.getTransResult().toString(), resp.getFailReason());
        });
    }

    private void checkWriteOffLog(String batchNo, WriteOffStatusEnum transType) {
        WriteOffTransLog soldLog = getWriteOffTransLog(batchNo, WriteOffStatusEnum.SOLD);
        if (soldLog != null) {
            throw new CjjClientException(ErrorResponseConstants.BATCH_NO_SOLD_SUCCESS_CODE,
                    ErrorResponseConstants.BATCH_NO_SOLD_SUCCESS_MSG);
        }

//        if (WriteOffStatusEnum.WRITE_OFF.equals(transType)) {
//            WriteOffTransLog writeOffLog = getWriteOffTransLog(batchNo, transType);
//            if (writeOffLog != null) {
//                throw new CjjClientException(ErrorResponseConstants.BATCH_NO_WRITE_OFF_SUCCESS_CODE,
//                        ErrorResponseConstants.BATCH_NO_WRITE_OFF_SUCCESS_MSG);
//            }
//        }

    }

    private List<StageOrderWriteOffLog> getStageOrderWriteOffLogs(WriteOffStatusEnum transType, String transSerial,
                                                                  String batchNo, List<String> orderNoList) {
        List<StageOrderWriteOffLog> writeOffLogList = new ArrayList<>(orderNoList.size());
        for (String orderNo : orderNoList) {
            StageOrderWriteOffLog writeOffLog = new StageOrderWriteOffLog();
            writeOffLog.setBatchNo(batchNo);
            writeOffLog.setTransSerial(transSerial);
            writeOffLog.setStageOrderNo(orderNo);
            writeOffLog.setTransType(transType.toString());

            writeOffLogList.add(writeOffLog);
        }
        return writeOffLogList;
    }

    private List<String> getOrderNoList(String bucketName, String filePath, String fileName) {
        InputStream is = s3Service.downloadFile(bucketName, filePath + "/" + fileName);
        BufferedReader reader = null;
        List<String> orderNoList = Lists.newArrayList();
        try {
            reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String str;
            while ((str = reader.readLine()) != null) {
                if (str != null && !"".equals(str)) {
                    orderNoList.add(str);
                }
            }

        } catch (Exception e) {
            log.error("文件解析失败:", e);
            throw new CjjServerException(ErrorResponseConstants.FILE_PARSE_ERROR_CODE, ErrorResponseConstants.FILE_PARSE_ERROR_MSG);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    log.error("io错误", e);
                }
            }
        }

        return orderNoList;
    }

    /**
     * 核销到出让
     *
     * @param writeOffBatchNo
     * @param soldTo
     * @param soldTime
     */
    public void writeOffToSoldOrder(String writeOffBatchNo, String soldTo, Date soldTime) {
        WriteOffTransLog writeOffLog = getWriteOffTransLog(writeOffBatchNo, WriteOffStatusEnum.WRITE_OFF);
        if (writeOffLog == null) {
            throw new CjjClientException(ErrorResponseConstants.WRITE_OFF_TO_SOLE_ERROR_CODE,
                    ErrorResponseConstants.WRITE_OFF_TO_SOLE_ERROR_MSG);
        }
//        WriteOffTransLog soldLog = getWriteOffTransLog(writeOffBatchNo, WriteOffStatusEnum.SOLD);
//        if (soldLog != null) {
//            throw new CjjClientException(ErrorResponseConstants.BATCH_NO_SOLD_SUCCESS_CODE,
//                    ErrorResponseConstants.BATCH_NO_SOLD_SUCCESS_MSG);
//        }

        String transSerial = getTransSerial();

        WriteOffTransLog undoWriteOffLog = new WriteOffTransLog();
        undoWriteOffLog.setBatchNo(writeOffBatchNo);
        undoWriteOffLog.setTransSerial(transSerial);
        undoWriteOffLog.setSoldTo(soldTo);
        undoWriteOffLog.setSoldTime(soldTime);
        undoWriteOffLog.setOrderCount(writeOffLog.getOrderCount());
        undoWriteOffLog.setTransType(WriteOffStatusEnum.SOLD.toString());
        writeOffTransLogMapper.insertSelective(undoWriteOffLog);

        WriteOffReq req = WriteOffReq.builder()
                .soldTime(soldTime)
                .soldTo(soldTo)
                .writeOffStatus(WriteOffStatusEnum.SOLD)
                .build();
        req.setBatchNo(writeOffBatchNo);
        req.setTransSerial(transSerial);

//        WriteOffResp resp = loanWriteOffRpc.writeOff(req);
        WriteOffResp resp = loanFeignClient.writeOff(req);
        updateWriteOffTransLog(transSerial, resp.getTransResult().toString(), resp.getFailReason());
    }

    /**
     * 撤销核销
     *
     * @param batchNo
     */
    public void undoWriteOff(String batchNo) {
        WriteOffTransLog writeOffLog = getWriteOffTransLog(batchNo, WriteOffStatusEnum.WRITE_OFF);
        if (writeOffLog == null) {
            throw new CjjClientException(ErrorResponseConstants.UNDO_WRITE_OFF_ERROR_CODE, ErrorResponseConstants.UNDO_WRITE_OFF_ERROR_MSG);
        }

        String transSerial = getTransSerial();

        WriteOffTransLog undoWriteOffLog = new WriteOffTransLog();
        undoWriteOffLog.setBatchNo(batchNo);
        undoWriteOffLog.setTransSerial(transSerial);
        undoWriteOffLog.setOrderCount(writeOffLog.getOrderCount());
        undoWriteOffLog.setTransType(WriteOffStatusEnum.UNDO_WRITE_OFF.toString());
        writeOffTransLogMapper.insertSelective(undoWriteOffLog);

        WriteOffBaseReq req = new WriteOffBaseReq();
        req.setBatchNo(batchNo);
        req.setTransSerial(transSerial);

//        WriteOffResp resp = loanWriteOffRpc.undoWriteOff(req);
//        WriteOffResp resp = loanFeignDelegator.undoWriteOff(req);
        WriteOffResp resp = loanFeignClient.undoWriteOff(req);
        updateWriteOffTransLog(transSerial, resp.getTransResult().toString(), resp.getFailReason());
    }

    private WriteOffTransLog getWriteOffTransLog(String batchNo, WriteOffStatusEnum transType) {
        WriteOffTransLogExample example = new WriteOffTransLogExample();
        example.createCriteria().andBatchNoEqualTo(batchNo)
                .andTransTypeEqualTo(transType.toString())
                .andTransResultEqualTo(TransResultStatus.SUCCESS.toString());
        List<WriteOffTransLog> writeOffTransLogs = writeOffTransLogMapper.selectByExample(example);

        if (CollectionUtils.isNotEmpty(writeOffTransLogs)) {
            return writeOffTransLogs.get(0);
        }

        return null;
    }

    private void updateWriteOffTransLog(String transSerial, String result, String failReason) {
        WriteOffTransLogExample example = new WriteOffTransLogExample();
        example.createCriteria().andTransSerialEqualTo(transSerial);

        WriteOffTransLog updateLog = new WriteOffTransLog();
        updateLog.setTransSerial(transSerial);
        updateLog.setTransResult(result);
        updateLog.setFailReason(failReason);

        writeOffTransLogMapper.updateByExampleSelective(updateLog, example);
    }

    private String getTransSerial() {
        return UUID.randomUUID().toString();
    }

    private <T> List<List<T>> divideList(List<T> totalLists) {
        List<List<T>> listArr = Lists.newArrayList();
        int lastTotal = totalLists.size();
        int newTotal = 0;
        int size = 1000;
        //获取被拆分的数组个数
        int arrSize = totalLists.size() % size == 0 ? totalLists.size() / size : totalLists.size() / size + 1;
        for (int i = 0; i < arrSize; i++) {
            List<T> sub = Lists.newArrayList();
            //把指定索引数据放入到list中
            for (int j = i * size; j <= size * (i + 1) - 1; j++) {
                if (j <= totalLists.size() - 1) {
                    sub.add(totalLists.get(j));
                }
            }
            listArr.add(sub);
            newTotal += sub.size();
        }

        if (lastTotal == newTotal) {
            return listArr;
        }
        throw new CjjServerException(ErrorResponseConstants.DATA_DIVIDE_ERROR_CODE,
                ErrorResponseConstants.DATA_DIVIDE_ERROR_MSG, lastTotal + "==" + newTotal);
    }
}
