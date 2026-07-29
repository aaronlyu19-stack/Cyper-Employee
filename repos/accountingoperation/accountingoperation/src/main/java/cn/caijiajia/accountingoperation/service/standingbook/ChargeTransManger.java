package cn.caijiajia.accountingoperation.service.standingbook;

import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeTypeEnum;
import cn.caijiajia.accountingoperation.constant.standingbook.PledgeHandleStatus;
import cn.caijiajia.accountingoperation.constant.standingbook.ReIncomeFlagEnum;
import cn.caijiajia.accountingoperation.domain.ChargeTransLog;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.mapper.ChargeTransLogMapper;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruiihai
 * @create: 2021-07-14 20:37
 **/
@Component
public class ChargeTransManger {
    @Autowired
    private OverFlowPaymentMapper overFlowPaymentMapper;

    @Autowired
    private ChargeTransLogMapper chargeTransLogMapper;

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public void dealReIncomeTag(List<OverFlowPayment> overFlowPayments, ChargeTypeEnum chargeTypeEnum){
        List<Integer> ids = overFlowPayments.stream().map(it ->it.getId()).collect(Collectors.toList());

        overFlowPaymentMapper.batchUpdateReIncomeFlag(ids, new Date());
        List<ChargeTransLog> chargeTransLogs = overFlowPayments.stream().map(item ->{
            //转收入变动值为0，余额为overFlowAmount
            return convertChargeTransLog(item, chargeTypeEnum.name(), null, ReIncomeFlagEnum.OUT_TABLE_1.getValue(), 0);
        }).collect(Collectors.toList());
        chargeTransLogMapper.batchInsert(chargeTransLogs);
      //  buildChargeTransLog(overFlowPayment, ChargeTransEnum.CHARGE_UP.name(), ReIncomeFlagEnum.OUT_TABLE_1.getValue(), flowPayment.getOverFlowAmount());
    }

    public void buildChargeTransLog(OverFlowPayment overFlowPayment, String chargeType, String chargeSubType, Integer reIncomeFlag, Integer chargeAmt){
        ChargeTransLog chargeTransLog = convertChargeTransLog(overFlowPayment, chargeType, chargeSubType, reIncomeFlag, chargeAmt);
        chargeTransLogMapper.insertSelective(chargeTransLog);
    }

    private ChargeTransLog convertChargeTransLog(OverFlowPayment overFlowPayment, String chargeType, String chargeSubType, Integer reIncomeFlag, Integer chargeAmt){

        ChargeTransLog chargeTransLog = new ChargeTransLog();
        chargeTransLog.setBizSerial(UUID.randomUUID().toString());
        chargeTransLog.setHandleStatus(PledgeHandleStatus.U.name());
        chargeTransLog.setBankSerial(overFlowPayment.getBankSerial());
        chargeTransLog.setUid(overFlowPayment.getUid());
        chargeTransLog.setTransDate(overFlowPayment.getTransDate());
        chargeTransLog.setTransAmount(overFlowPayment.getTransAmount());
        chargeTransLog.setAbstr(overFlowPayment.getAbstr());
        chargeTransLog.setPaymentName(overFlowPayment.getPaymentName());
        chargeTransLog.setPaymentAccount(overFlowPayment.getPaymentAccount());
        chargeTransLog.setChannel(overFlowPayment.getChannel());
        chargeTransLog.setChargeUpDate(overFlowPayment.getChargeUpDate());
        chargeTransLog.setChargeUpId(overFlowPayment.getChargeUpId());
        chargeTransLog.setEnterAmount(overFlowPayment.getEnterAmount());
        chargeTransLog.setRefundAmount(overFlowPayment.getRefundAmount());
        chargeTransLog.setWorkNo(overFlowPayment.getWorkNo());
        chargeTransLog.setOverFlowAmount(overFlowPayment.getOverFlowAmount());
        chargeTransLog.setChargeOffDate(overFlowPayment.getChargeOffDate());
        chargeTransLog.setChargeOffId(overFlowPayment.getChargeOffId());
        chargeTransLog.setDebitOrderNo(overFlowPayment.getDebitOrderNo());
        chargeTransLog.setReincomeFlag(reIncomeFlag);
        chargeTransLog.setChargeDate(new Date());
        chargeTransLog.setChargeAmt(chargeAmt);
        chargeTransLog.setChargeType(chargeType);
        chargeTransLog.setChargeSubType(chargeSubType);

        return chargeTransLog;

    }

    /**
     * 查询需要处理的记录
     * @param count 查询数量
     * @param handleStatus 状态
     * @return list
     */
    public List<ChargeTransLog> queryNeedHandleLog(int count, String handleStatus){
        return chargeTransLogMapper.queryNeedHandleLogs(count, handleStatus);

    }

    /**
     * 更新记录
     * @param transLog 需要更新的记录
     */

    public void updateChargeTransLogHandleStatus( ChargeTransLog transLog){
        ChargeTransLog chargeTransLog = new ChargeTransLog();
        chargeTransLog.setId(transLog.getId());
        chargeTransLog.setHandleStatus(transLog.getHandleStatus());
        chargeTransLogMapper.updateByPrimaryKeySelective(chargeTransLog);
    }

    /**
     * 批量保存
     * @param overFlowPayments 需要保存的记录
     * @param chargeType 挂账类型
     * @param chargeSubType 挂账子类型
     */
    public void batchSaveTransLog(List<OverFlowPayment> overFlowPayments, ChargeTypeEnum chargeType, ChargeSubTypeEnum chargeSubType){
        if(CollectionUtils.isEmpty(overFlowPayments)){
            return;
        }
        overFlowPayments.forEach(item ->{
            buildChargeTransLog(item, chargeType.name(), chargeSubType.name(), ReIncomeFlagEnum.OUT_TABLE_0.getValue(), item.getOverFlowAmount());
        });


    }
}
