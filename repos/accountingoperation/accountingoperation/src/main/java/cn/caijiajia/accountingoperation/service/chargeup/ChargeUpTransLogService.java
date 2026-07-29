package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.req.ConfirmChargeUpReq;
import cn.caijiajia.accountingoperation.common.req.SingleChargeUpReq;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeUpPendingLog;
import cn.caijiajia.accountingoperation.domain.ChargeUpTransLog;
import cn.caijiajia.accountingoperation.domain.ChargeUpTransLogExample;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.mapper.ChargeUpTransLogMapper;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Date:2018/11/23
 * Time:上午10:50
 *
 * @author:lilongsheng
 */
@Service
public class ChargeUpTransLogService {

    @Autowired
    private ChargeUpTransLogMapper chargeUpTransLogMapper;

    @Autowired
    private ExcelUtil excelUtil;

    public Integer saveChargeUpTransLog(ConfirmChargeUpReq confirmChargeUpReq, List<ChargeUpPendingLog> chargeUpPendingLogs) {
        List<ChargeUpTransLog> chargeUpTransLogs = Lists.newArrayList();
        for (ChargeUpPendingLog log : chargeUpPendingLogs) {
            ChargeUpTransLog chargeUpTransLog = new ChargeUpTransLog();
            ChargeUpTransLog insertChargeTransLog = setChargeUpTransLog(confirmChargeUpReq.getChannel(), chargeUpTransLog, log);
            chargeUpTransLogs.add(insertChargeTransLog);
        }

        //历史bankSerial删除--驳回时
        List<String> historySerialList = chargeUpPendingLogs.stream()
                .map(ChargeUpPendingLog::getTransSerial).collect(Collectors.toList());
        ChargeUpTransLogExample example = new ChargeUpTransLogExample();
        example.createCriteria().andTransSerialIn(historySerialList);
        chargeUpTransLogMapper.deleteByExample(example);

        return chargeUpTransLogMapper.batchInsert(chargeUpTransLogs);
    }

    private ChargeUpTransLog setChargeUpTransLog(String channel, ChargeUpTransLog chargeUpTransLog, ChargeUpPendingLog log) {
        chargeUpTransLog.setBizSerial(log.getBizSerial());
        chargeUpTransLog.setTransSerial(excelUtil.getUuid());
        chargeUpTransLog.setBankSerial(log.getBankSerial());
        chargeUpTransLog.setStatus(ChargeUpStatusEnum.PREPARING.name());
        chargeUpTransLog.setChargeUpId(log.getChargeUpId());
        chargeUpTransLog.setTransAmount(log.getTransAmount());
        chargeUpTransLog.setTransDate(log.getTransDate());
        chargeUpTransLog.setAbstr(log.getAbstr());
        chargeUpTransLog.setFileName(log.getFileName());
        chargeUpTransLog.setPaymentName(log.getPaymentName());
        chargeUpTransLog.setPaymentAccount(log.getPaymentAccount());
        chargeUpTransLog.setChannel(channel);
        chargeUpTransLog.setDebitOrderNo(log.getDebitOrderNo());
        chargeUpTransLog.setAccountBank(log.getAccountBank());
        return chargeUpTransLog;
    }

    public List<String> checkBankSerial(List<ChargeUpPendingLog> logs) {
        List<String> bankSerials = Lists.newArrayList();
        for (ChargeUpPendingLog log : logs) {
            bankSerials.add(log.getBankSerial());
        }
        Set<String> existSerial = chargeUpTransLogMapper.selectExistSerial(bankSerials);
        return new ArrayList<>(existSerial);
    }

    public void saveChargeUpTransLog(SingleChargeUpReq singleChargeUpReq) {
        ChargeUpTransLog chargeUpTransLog = new ChargeUpTransLog();
        chargeUpTransLog.setTransAmount(singleChargeUpReq.getTransAmount());
        chargeUpTransLog.setChannel(singleChargeUpReq.getChannel());
        chargeUpTransLog.setPaymentAccount(singleChargeUpReq.getPaymentAccount());
        chargeUpTransLog.setPaymentName(singleChargeUpReq.getPaymentName());
        chargeUpTransLog.setAbstr(singleChargeUpReq.getAbstr());
        chargeUpTransLog.setBankSerial(singleChargeUpReq.getBankSerial());
        chargeUpTransLog.setChargeUpId(ParameterThreadLocal.getName());
        chargeUpTransLog.setTransSerial(excelUtil.getUuid());

        String transTotalTime = singleChargeUpReq.getTransDate() + " " + singleChargeUpReq.getTransTime();
        if (StringUtils.isNotEmpty(singleChargeUpReq.getTransTime())) {
            LocalDateTime localDateTime = DateTransUtil.stringToLocalDateTime(transTotalTime.trim(), ChargeUpConstants.FORMAT2_DATE_TIME);
            chargeUpTransLog.setTransDate(DateTransUtil.localDateTimeToDate(localDateTime));
        } else {
            LocalDate localDate = DateTransUtil.stringToLocalDate(transTotalTime.trim(), ChargeUpConstants.FORMAT_DATE);
            chargeUpTransLog.setTransDate(DateTransUtil.localDateToDate(localDate));
        }
        chargeUpTransLogMapper.insertSelective(chargeUpTransLog);
    }

    public List<ChargeUpTransLog> getChargeUpTransLogByBizSerial(String bizSerial) {
        ChargeUpTransLogExample transLogExample = new ChargeUpTransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(bizSerial);
        return chargeUpTransLogMapper.selectByExample(transLogExample);
    }

    public List<ChargeUpTransLog> getChargeUpTransLogByBankSerail(String bankSerail) {
        ChargeUpTransLogExample transLogExample = new ChargeUpTransLogExample();
        transLogExample.createCriteria().andBankSerialEqualTo(bankSerail);
        return chargeUpTransLogMapper.selectByExample(transLogExample);
    }

    public void updateChargeUpTransLogByBizSerial(String bizSerial, ChargeUpTransLog transLog) {
        ChargeUpTransLogExample transLogExample = new ChargeUpTransLogExample();
        transLogExample.createCriteria().andBizSerialEqualTo(bizSerial);
        chargeUpTransLogMapper.updateByExampleSelective(transLog, transLogExample);
    }
}
