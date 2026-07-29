package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.bo.chargeup.ChargeUpUpdateLogExtent;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordBo;
import cn.caijiajia.accountingoperation.constant.EditStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeUpUpdateLog;
import cn.caijiajia.accountingoperation.domain.ChargeUpUpdateLogExample;
import cn.caijiajia.accountingoperation.mapper.ChargeUpUpdateLogMapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Date 2019/2/15
 * @Time 下午4:06
 * @Author LiLongsheng
 */
@Service
public class ChargeUpUpdateLogService {
    @Autowired
    private ChargeUpUpdateLogMapper chargeUpUpdateLogMapper;

    private static final String TRANS_DATE = "transDate";
    private static final String TRANS_AMOUNT = "transAmount";
    private static final String ABSTR = "abstr";
    private static final String PAYMENT_NAME = "paymentName";
    private static final String PAYMENT_ACCOUNT = "paymentAccount";
    private static final String CHANNEL = "channel";
    private static final String REMARK = "remark";
    private static final String MATCH_REMARK = "matchRemark";


    private static ChargeUpUpdateLog buildChargeUpUpdateLog(String parameter, String beforeUpdate, String afterUpdate, String bankSerial) {
        ChargeUpUpdateLog chargeUpUpdateLog = new ChargeUpUpdateLog();
        setPublicParameter(chargeUpUpdateLog);
        chargeUpUpdateLog.setBankSerial(bankSerial);
        chargeUpUpdateLog.setUpdateParameter(parameter);
        chargeUpUpdateLog.setBeforeUpdateValue(beforeUpdate);
        chargeUpUpdateLog.setAfterUpdateValue(afterUpdate);
        return chargeUpUpdateLog;
    }

    private static void setPublicParameter(ChargeUpUpdateLog chargeUpUpdateLog) {
        chargeUpUpdateLog.setStatus(EditStatusEnum.DONE.name());
        chargeUpUpdateLog.setOperator(StringUtils.isBlank(ParameterThreadLocal.getName()) ? "admin" : ParameterThreadLocal.getName());
    }

    public void insertChargeUpUpdateLog(EditChargeUpRecordBo bo) {
        List<ChargeUpUpdateLog> chargeUpUpdateLogs = Lists.newArrayList();

        if (StringUtils.isNotBlank(bo.getTransDate()) && !StringUtils.equals(bo.getTransDate(), bo.getBeforeTransDate())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(TRANS_DATE, bo.getBeforeTransDate(), bo.getTransDate(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getAbstr()) && !StringUtils.equals(bo.getAbstr(), bo.getBeforeAbstr())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(ABSTR, bo.getBeforeAbstr(), bo.getAbstr(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getPaymentName()) && !StringUtils.equals(bo.getPaymentName(), bo.getBeforePaymentName())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(PAYMENT_NAME, bo.getBeforePaymentName(), bo.getPaymentName(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getPaymentAccount()) && !StringUtils.equals(bo.getPaymentAccount(), bo.getBeforePaymentAccount())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(PAYMENT_ACCOUNT, bo.getBeforePaymentAccount(), bo.getPaymentAccount(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getChannel()) && !StringUtils.equals(bo.getChannel(), bo.getBeforeChannel())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(CHANNEL, bo.getBeforeChannel(), bo.getChannel(), bo.getBankSerial()));
        }
        if (Objects.nonNull(bo.getTransAmount()) && bo.getTransAmount().intValue() != bo.getBeforeTransAmount().intValue()) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(TRANS_AMOUNT, bo.getBeforeTransAmount().toString(), bo.getTransAmount().toString(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getRemark()) && !StringUtils.equals(bo.getRemark(), bo.getBeforeRemark())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(REMARK, bo.getBeforeRemark(), bo.getRemark(), bo.getBankSerial()));
        }
        if (StringUtils.isNotBlank(bo.getMatchRemark()) && !StringUtils.equals(bo.getMatchRemark(), bo.getBeforeMatchRemark())) {
            chargeUpUpdateLogs.add(buildChargeUpUpdateLog(MATCH_REMARK, bo.getBeforeMatchRemark(), bo.getMatchRemark(), bo.getBankSerial()));
        }
        chargeUpUpdateLogs.forEach(e -> this.enhanceChargeUpUpdateLog(e, bo));
        if (CollectionUtils.isNotEmpty(chargeUpUpdateLogs)) {
            chargeUpUpdateLogMapper.batchInsert(chargeUpUpdateLogs);
        }
    }

    private void enhanceChargeUpUpdateLog(ChargeUpUpdateLog e, EditChargeUpRecordBo bo) {
        ChargeUpUpdateLogExtent chargeUpUpdateLogExtent = new ChargeUpUpdateLogExtent();
        chargeUpUpdateLogExtent.setWorkOrderNo(bo.getWorkOrderNo());
        chargeUpUpdateLogExtent.setDepartment(bo.getDepartment());
        e.setRsv1(JSON.toJSONString(chargeUpUpdateLogExtent));
        e.setOperator(bo.getOperator());
    }

    public List<ChargeUpUpdateLog> queryChargeUpUpdateLogByBankSerial(String bankSerial) {
        final ChargeUpUpdateLogExample example = new ChargeUpUpdateLogExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial);
        return chargeUpUpdateLogMapper.selectByExample(example);
    }

    public List<ChargeUpUpdateLog> queryStatusByOperator(String status, String operator) {
        final ChargeUpUpdateLogExample example = new ChargeUpUpdateLogExample();
        example.createCriteria().andStatusEqualTo(status).andOperatorEqualTo(operator);
        return chargeUpUpdateLogMapper.selectByExample(example);
    }

    public void savePreEdit(String bankSerial) {
        final ChargeUpUpdateLog chargeUpUpdateLog = new ChargeUpUpdateLog();
        chargeUpUpdateLog.setOperator(StringUtils.isBlank(ParameterThreadLocal.getName())? "admin" : ParameterThreadLocal.getName());
        chargeUpUpdateLog.setStatus(EditStatusEnum.INIT.name());
        chargeUpUpdateLog.setBankSerial(bankSerial);
        chargeUpUpdateLogMapper.insertSelective(chargeUpUpdateLog);
    }

    public void removeInitStatusByBankSerialAndOperator(String sourceStatus, String bankSerial, String operator, String targetStatus) {

        final ChargeUpUpdateLogExample example = new ChargeUpUpdateLogExample();
        example.createCriteria().andBankSerialEqualTo(bankSerial).andStatusEqualTo(sourceStatus).andOperatorEqualTo(StringUtils.isBlank(operator)? "admin" : operator);
        final ChargeUpUpdateLog updateLog = new ChargeUpUpdateLog();
        updateLog.setStatus(targetStatus);
        chargeUpUpdateLogMapper.updateByExampleSelective(updateLog, example);
    }

    public void batchInsert(List<ChargeUpUpdateLog> updateLogs) {
        chargeUpUpdateLogMapper.batchInsert(updateLogs);
    }

}
