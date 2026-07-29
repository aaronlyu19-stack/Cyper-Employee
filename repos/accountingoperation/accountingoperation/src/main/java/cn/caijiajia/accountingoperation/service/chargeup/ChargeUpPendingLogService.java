package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.req.GetPendingByPageReq;
import cn.caijiajia.accountingoperation.common.resp.ChargeUpPendingLogResp;
import cn.caijiajia.accountingoperation.common.resp.GetPendingByPageResp;
import cn.caijiajia.accountingoperation.constant.ChargeUpConstants;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeUpPendingLog;
import cn.caijiajia.accountingoperation.domain.ChargeUpPendingLogExample;
import cn.caijiajia.accountingoperation.mapper.ChargeUpPendingLogMapper;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.PageHelper;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Date:2018/11/21
 * Time:下午11:18
 *
 * @author:lilongsheng
 */
@Slf4j
@Service
public class ChargeUpPendingLogService {
    @Autowired
    private ChargeUpPendingLogMapper chargeUpPendingLogMapper;

    private static final List<String> CHARGE_UP_FAIL_LIST = Lists.newArrayList(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name());
    private static final List<String> CHARGE_UP_ALL_LIST = Lists.newArrayList(ChargeUpStatusEnum.CHARGRE_UP_FAIL.name(), ChargeUpStatusEnum.PREPARING.name());
    public static final String STRING_FORMAT = "银行流水号有问题%s，请核对";

    public GetPendingByPageResp getChargeUpPendingLogByPage(GetPendingByPageReq getPendingByPageReq) {
        List<ChargeUpPendingLogResp> chargeUpPendingLogResps = Lists.newArrayList();
        ChargeUpPendingLogExample pendingLogExample = getChargeUpPendingLogExample(getPendingByPageReq.getBizSerial(),
                Lists.newArrayList(ChargeUpStatusEnum.PREPARING.name()));
        List<ChargeUpPendingLog> pendingLogs = chargeUpPendingLogMapper.selectByExample(pendingLogExample);
        int totalAmount = pendingLogs.stream().mapToInt(ChargeUpPendingLog::getTransAmount).sum();
        List<ChargeUpPendingLog> logList;
        Integer totalSize;
        Integer totalErrorSize;
        PageHelper.startPage(getPendingByPageReq.getCurrentPage(), getPendingByPageReq.getPageSize(), false);
        if (getPendingByPageReq.isOnlyShowErrorFlag()) {
            logList = getPendingByPage(getPendingByPageReq.getBizSerial(), CHARGE_UP_FAIL_LIST);
        } else {
            logList = getPendingByPage(getPendingByPageReq.getBizSerial(), CHARGE_UP_ALL_LIST);
        }
        totalSize = chargeUpPendingLogMapper.countByExample(getChargeUpPendingLogExample(getPendingByPageReq.getBizSerial(), CHARGE_UP_ALL_LIST));
        totalErrorSize = chargeUpPendingLogMapper.countByExample(getChargeUpPendingLogExample(getPendingByPageReq.getBizSerial(), CHARGE_UP_FAIL_LIST));
        if (CollectionUtils.isNotEmpty(logList)) {
            for (ChargeUpPendingLog chargeUpPendingLog : logList) {
                ChargeUpPendingLogResp resp = new ChargeUpPendingLogResp();
                BeanUtils.copyProperties(chargeUpPendingLog, resp);
                setTransDate(chargeUpPendingLog, resp);
                chargeUpPendingLogResps.add(resp);
            }
        }
        return GetPendingByPageResp.builder()
                .chargeUpPendingLogResps(chargeUpPendingLogResps)
                .totalSize(totalSize)
                .totalErrorSize(totalErrorSize)
                .totalAmount(totalAmount)
                .build();
    }

    private List<ChargeUpPendingLog> getPendingByPage(String bizSerial, List<String> statusList) {
        ChargeUpPendingLogExample example = getChargeUpPendingLogExample(bizSerial, statusList);
        return chargeUpPendingLogMapper.selectByExample(example);
    }

    private ChargeUpPendingLogExample getChargeUpPendingLogExample(String bizSerial, List<String> statusList) {
        ChargeUpPendingLogExample example = new ChargeUpPendingLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial).andStatusIn(statusList);
        example.setOrderByClause(" `trans_date`");
        return example;
    }

    private void setTransDate(ChargeUpPendingLog chargeUpPendingLog, ChargeUpPendingLogResp resp) {
        Date transDate = chargeUpPendingLog.getTransDate();
        if (transDate != null) {
            LocalDateTime localDateTime = DateTransUtil.dateToLocalDateTime(transDate);
            String date = DateTransUtil.localDateToString(localDateTime.toLocalDate(), ChargeUpConstants.FORMAT_DATE);
            String time = DateTransUtil.localTimeToString(localDateTime.toLocalTime(), ChargeUpConstants.FORMAT_TIME);
            resp.setTransDate(date);
            resp.setTransTime(time);
        }
    }

    public String saveChargeUpPendingLog(List<ChargeUpPendingLog> chargeUpPendingLogs) {
        chargeUpPendingLogMapper.batchInsert(chargeUpPendingLogs);
        return chargeUpPendingLogs.get(0).getBizSerial();
    }

    private static void splitDuplicateKeyException(DuplicateKeyException e) {
        String message;
        try {
            String[] split = e.getMessage().split("Duplicate entry")[1].split("\n")[0].split("for key");
            String bankSerial = split[0].split("-")[0];
            message = String.format(STRING_FORMAT, bankSerial);
        } catch (Exception e1) {
            throw new CjjClientException(10001, "增加重复，请核对数据");
        }
        throw new CjjClientException(10001, message);
    }

    /**
     * 物理删除
     *
     * @param bizSerial
     * @param bankSerials
     */
    public void deleteRecords(String bizSerial, List<String> bankSerials) {
        Preconditions.checkNotNull(bizSerial);
        ChargeUpPendingLogExample example = new ChargeUpPendingLogExample();
        ChargeUpPendingLogExample.Criteria criteria = example.createCriteria().andBizSerialEqualTo(bizSerial);

        if (CollectionUtils.isNotEmpty(bankSerials)) {
            criteria.andBankSerialIn(bankSerials);
        }

        Integer result = chargeUpPendingLogMapper.deleteByExample(example);
        log.info("挂销账临时数删除记录.requestId:{}, bizSerial:{}, num:{}", bizSerial, result, ParameterThreadLocal.getRequestId());
    }

    public List<ChargeUpPendingLog> getChargeUpPendingLog(String bizSerial) {
        ChargeUpPendingLogExample example = new ChargeUpPendingLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<ChargeUpPendingLog> chargeUpPendingLogs = chargeUpPendingLogMapper.selectByExample(example);
        return chargeUpPendingLogs;
    }

    public void deleteByBizSerial(String bizSerial) {
        ChargeUpPendingLogExample example = new ChargeUpPendingLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        chargeUpPendingLogMapper.deleteByExample(example);
    }

    public void deleteByBankSerial(List<String> bankSerials, String bizSerial) {
        ChargeUpPendingLogExample example = new ChargeUpPendingLogExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial).andBankSerialIn(bankSerials);
        chargeUpPendingLogMapper.deleteByExample(example);
    }

    public List<String> getBankSerials(List<ChargeUpPendingLog> logs) {
        ArrayList<String> arrayList = Lists.newArrayList();
        for (ChargeUpPendingLog log : logs) {
            arrayList.add(log.getBankSerial());
        }
        return arrayList;
    }

    public List<String> getBizSerials(List<ChargeUpPendingLog> logs) {
        ArrayList<String> arrayList = Lists.newArrayList();
        for (ChargeUpPendingLog log : logs) {
            arrayList.add(log.getBizSerial());
        }
        return arrayList;
    }

    public void checkChargeUpPending(List<String> bankSerials, List<String> bizSerials) {
        Map<String, Object> stringObjectMap = chargeUpPendingLogMapper.selectExistSerials(bankSerials, bizSerials);
        if (MapUtils.isNotEmpty(stringObjectMap)) {
            throw new CjjClientException(ChargeUpConstants.UPLOAD_EXCEL_BIZSERIAL_ERROR_CODE, ChargeUpConstants.UPLOAD_EXCEL_BIZSERIAL_ERROR_MESSAGE);
        }
    }

    public void updateStatusByBankSerialAndBizSerial(String targetStatus, ArrayList<String> sourceStatus, String errorReason, List<String> existBankSerials, String bizSerial) {
        chargeUpPendingLogMapper.updateStatusByBankSerialAndBizSerial(targetStatus, sourceStatus, errorReason, existBankSerials, bizSerial);
    }
}
