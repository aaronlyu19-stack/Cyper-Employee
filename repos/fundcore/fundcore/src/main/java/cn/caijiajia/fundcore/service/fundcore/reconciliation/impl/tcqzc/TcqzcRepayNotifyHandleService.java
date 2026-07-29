package cn.caijiajia.fundcore.service.fundcore.reconciliation.impl.tcqzc;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.IRepayNotifyTransLogHandleService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Optional;
import java.util.UUID;

import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_CODE;
import static cn.caijiajia.fundcore.constant.ErrorResponse.PARSE_FILE_ERR_MSG;

@Slf4j
@Service
public class TcqzcRepayNotifyHandleService implements IRepayNotifyTransLogHandleService {
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public boolean supportBank(String bank) {
        return bank.equals(BankEnum.TCQZC.name());
    }

    @Override
    public void handleTransLog(RepayResult result) {
        log.info("TcqzcRepayNotifyHandleService-handleTransLog,{}",JSONObject.toJSONString(result));
        StageOrder stageOrder=stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        if(stageOrder==null){
            log.warn("TcqzcRepayNotifyHandleService stageOrder is null,{}",result.getLoanNo());
            return;
        }
        TransLog transLogResult= transLogService.getRepayTransLogsByStageOrder(stageOrder.getStageOrderNo(),Integer.valueOf(result.getRepayStartStage()));
        if(transLogResult!=null){
            log.info("TcqzcRepayNotifyHandleService stageOrder is not BATCH_DEDUCT{}", JSONObject.toJSONString(transLogResult));
            return;
        }
        try{
            TransLog transLog = new TransLog();
            transLog.setUid(stageOrder.getUid());
            transLog.setTransType(TransType.BATCH_DEDUCT.name());
            transLog.setSubTransType(TransType.BATCH_DEDUCT.name());
            transLog.setResult(result.getStatus().name());
            transLog.setMerchDate(result.getRepayTime());
            transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            transLog.setRespInfo(JSONObject.toJSONString(result));
            transLog.setDeductChannel(result.getBank());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setAmount(result.getRepayAmount().intValue());
            transLog.setBizSerial(StringUtils.isNotBlank(result.getRepayNo())?result.getRepayNo():UUID.randomUUID().toString());
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBeginStage(Integer.valueOf(result.getRepayStartStage()));
            transLog.setEndStage(Integer.valueOf(result.getRepayEndStage()));
            log.info("TcqzcRepayNotifyHandleService transLog，{}",JSONObject.toJSONString(transLog));
            transLogService.batchInsertBatchDeductData(transLog);
        }catch (Exception e){
            log.warn("TcqzcRepayNotifyHandleService-Exception,{}",e);
            throw new CjjClientException(PARSE_FILE_ERR_CODE, PARSE_FILE_ERR_MSG);
        }
    }
}
