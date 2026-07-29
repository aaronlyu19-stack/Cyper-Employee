package cn.caijiajia.accountingoperation.service.chargeup;

import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.*;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.BankTransFlowInfoMapper;
import cn.caijiajia.accountingoperation.mapper.ChargeUpWorkOrderMapper;
import cn.caijiajia.accountingoperation.producer.AccountingOperationProducer;
import cn.caijiajia.accountingoperation.service.PostLoanService;
import cn.caijiajia.accountingoperation.util.BeanCopyMapping;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Date:2018/11/20
 * Time:下午1:38
 *
 * @author:lilongsheng
 */
@Service
@Slf4j
public class ChargeUpTransactionService {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;
    @Autowired
    private ChargeUpTransLogService chargeUpTransLogService;
    @Autowired
    private ChargeUpWorkOrderMapper chargeUpWorkOrderMapper;
    @Autowired
    private BankTransFlowInfoMapper bankTransFlowInfoMapper;
    @Autowired
    private CardProxy cardProxy;
    @Autowired
    private PostLoanService postLoanService;
    @Autowired
    private Configs configs;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private ChargeUpUpdateLogService chargeUpUpdateLogService;
    @Autowired
    private AccountingOperationProducer accountingOperationProducer;
    private final String  CHARGE_UP_ID = "SYSTEM";
    private final String  DEFAULT_CHANNEL = "SHUHE_CMB_ACCOUNT";
    //账损挂账渠道
    private final String  SHUHE_COMPENSATION = "SHUHE_COMPENSATION";

    @Transactional(transactionManager = "transactionManager0")
    public void startChargeUp(ChargeUpWorkOrder chargeUpWorkOrder, ChargeSubTypeEnum chargeSubTypeEnum) {
        String bizSerial = chargeUpWorkOrder.getBizSerial();
        List<ChargeUpTransLog> chargeUpTransLogs = chargeUpTransLogService.getChargeUpTransLogByBizSerial(bizSerial);
        if (CollectionUtils.isEmpty(chargeUpTransLogs)) {
            log.error("审批通过,但没找到要挂帐的数据,请核实{}", chargeUpWorkOrder.getWorkOrderNo());
            Checker.throwClientException("审批通过,但没找到要挂帐的数据,请核实"+chargeUpWorkOrder.getWorkOrderNo());
        }
        updateChargeUpWorkOrder(chargeUpWorkOrder.getWorkOrderNo(), WorkOrderStatusEnum.FINISHED.name(), null);
        ChargeUpTransLog updateTransLog = new ChargeUpTransLog();
        updateTransLog.setStatus(ChargeUpStatusEnum.CHARGE_UP_SUCCESS.name());
        chargeUpTransLogService.updateChargeUpTransLogByBizSerial(bizSerial, updateTransLog);
        List<OverFlowPayment> overFlowPayments = Lists.newArrayList();
        List<String> onlineChannels = getOnlineRepayAccounts();
        Set<String> uidList = new HashSet<>();
        for (ChargeUpTransLog transLog : chargeUpTransLogs) {
            OverFlowPayment overFlowPayment = new OverFlowPayment();
            setOverFlowPayment(transLog, overFlowPayment, onlineChannels);
            overFlowPayments.add(overFlowPayment);
            if (StringUtils.isNotBlank(overFlowPayment.getRepayUid())) {
                uidList.add(overFlowPayment.getRepayUid());
            }
        }
        overFlowPaymentService.saveOverFlowPayment(overFlowPayments, chargeSubTypeEnum);
        //发送批量挂账消息,只有账损挂账时需要发送
        List<OverFlowPayment> compensatFlows = overFlowPayments.stream().filter(item -> SHUHE_COMPENSATION.equals(item.getChannel())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(compensatFlows)){
            accountingOperationProducer.sendChargeUpMsg(BeanCopyMapping.INSTANCE.convertBatchChargeUpMsgList(compensatFlows));
        }
        postLoanService.deletePostLoanQueryCache(new ArrayList<>(uidList));
    }

    private void setOverFlowPayment(ChargeUpTransLog transLog, OverFlowPayment overFlowPayment, List<String> onlineChannels) {
        overFlowPayment.setBankSerial(transLog.getBankSerial());
        overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
        overFlowPayment.setChargeUpId(transLog.getChargeUpId());
        overFlowPayment.setTransAmount(transLog.getTransAmount());
        overFlowPayment.setTransDate(transLog.getTransDate());
        overFlowPayment.setAbstr(transLog.getAbstr());
        overFlowPayment.setPaymentName(transLog.getPaymentName());
        overFlowPayment.setPaymentAccount(transLog.getPaymentAccount());
        overFlowPayment.setChannel(transLog.getChannel());
        overFlowPayment.setAccountBank(transLog.getAccountBank());
        overFlowPayment.setChargeUpDate(new Date());
        overFlowPayment.setOverFlowAmount(transLog.getTransAmount());
        String uid = getPayerUidByAccount(transLog.getPaymentAccount());
        overFlowPayment.setUid(uid);
        overFlowPayment.setDebitOrderNo(transLog.getDebitOrderNo());
        String repayUid = overFlowPaymentService.getUidByRemark(overFlowPayment);
        overFlowPayment.setRepayUid(repayUid);
        matchRepayOrder(transLog.getAbstr(), overFlowPayment);

        //当流水通过“批量挂账工单“挂账成功且还款渠道为线上渠道时，自动更新管制状态为“异常管制”
        String controlType = getFlowStatus(transLog.getChannel(), onlineChannels);
        if(StringUtils.isNotEmpty(controlType)) {
            overFlowPayment.setFlowStatus(controlType);
            overFlowPayment.setControlEffectDate(DateUtil.currentDateAddDay(DateUtil.getStartOfToday(), Constants.CONTROL_LONG_DATE));
        }
    }

    /**
     * 匹配还款订单
     * @param abstr 备注信息
     * @param overFlowPayment 挂账记录
     */
    /**
     * 匹配还款订单
     * @param abstr 备注信息
     * @param overFlowPayment 挂账记录
     * @return true:匹配成功，false:匹配失败
     */
    public boolean matchRepayOrder(String abstr, OverFlowPayment overFlowPayment) {
        // 手动挂帐，将摘要字段的订单号提取存入
        boolean flag = false;
        String repayOrderNo = overFlowPaymentService.getRepayOrderNo(abstr);
        if (StringUtils.isNotBlank(repayOrderNo)) {
            LoanInfoNewItemFeignV2 loanInfoNewItem = tnqBillClientProxy.findByBillNoAndType(repayOrderNo, RangeType.T);
            if (loanInfoNewItem != null) {
                overFlowPayment.setRepayOrderNo(repayOrderNo);
                flag = true;
                if (StringUtils.isNotBlank(loanInfoNewItem.getUid())) {
                    overFlowPayment.setRepayUid(loanInfoNewItem.getUid());
                }
            }
        }
        return flag;
    }

    /**
     * 根据订单号获取用户id
     * @param orderNo 订单号
     * @return uid
     */
    public String getUid(String orderNo) {
        if (StringUtils.isNotBlank(orderNo)) {
            LoanInfoNewItemFeignV2 byBillNoAndType = tnqBillClientProxy.findByBillNoAndType(orderNo, RangeType.T);
            if (byBillNoAndType != null) {
                return byBillNoAndType.getUid();
            }
        }
        return null;
    }


    /**
     * 线上渠道
     * @param channel
     * @return
     */
    private String getFlowStatus(String channel, List<String> onlineChannels) {
        if(onlineChannels.contains(channel)) {
            return Constants.CONTROL_TYPE_YCGZ;
        }
        return null;
    }

    /**
     * 获取线上的渠道
     * @return
     */
    public List<String> getOnlineRepayAccounts() {
        List<String> accounts = new ArrayList<>();
        JSONObject chargeConfigs = JSONObject.parseObject(configs.getChargeConfigsV2().toString());
        Map<String, Object> shuhe = chargeConfigs.getJSONObject(Constants.SHUHE_UPPER_CASE);
        for (Map.Entry<String, Object> entry : shuhe.entrySet()) {
            JSONObject obj = JSONObject.parseObject(JSON.toJSONString(entry.getValue()));
            String type = obj.getString(Constants.TYPE);
            if(!Constants.OFFLINE.equals(type)) {
                accounts.add(entry.getKey());
            }
        }
        return accounts;
    }

    public void updateChargeUpWorkOrder(String workOrderNo,String status,String remark) {
        ChargeUpWorkOrderExample workOrderExample = new ChargeUpWorkOrderExample();
        workOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        ChargeUpWorkOrder chargeUpWorkOrder = new ChargeUpWorkOrder();
        chargeUpWorkOrder.setStatus(status);
        chargeUpWorkOrder.setRejectReason(remark);
        chargeUpWorkOrderMapper.updateByExampleSelective(chargeUpWorkOrder, workOrderExample);
    }

    public List<String> doChargeUp(ChargeSubTypeEnum chargeSubTypeEnum) {
        BankTransFlowInfoExample infoExample = new BankTransFlowInfoExample();
        infoExample.createCriteria().andStatusEqualTo(BankFlowProcessStatusEnum.INIT.name());
        List<BankTransFlowInfo> transFlowInfos = bankTransFlowInfoMapper.selectByExample(infoExample);
        List<String> bankSerialList = transFlowInfos.stream().map(BankTransFlowInfo::getBankSerial)
                .filter(StringUtils::isNotBlank).collect(Collectors.toList());
        Set<String> uidSet = new HashSet<>();
        if (CollectionUtils.isNotEmpty(transFlowInfos)) {
            filterChargedUpBankTransFlow(infoExample, transFlowInfos, bankSerialList);
            Integer count = 0;
            if (CollectionUtils.isNotEmpty(transFlowInfos)) {
                List<OverFlowPayment> finalOverFlowList = new ArrayList<>();
                convertOverFlowPayment(infoExample, transFlowInfos, finalOverFlowList, uidSet);
                // 保存银行流水到挂帐流水
                count = saveBankTransFlowsToOverFlowPayment(finalOverFlowList, chargeSubTypeEnum);
            }
            log.info("本次自动挂账成功挂账了{}条!", count);
        }
        return new ArrayList<>(uidSet);
    }

    private void convertOverFlowPayment(BankTransFlowInfoExample infoExample, List<BankTransFlowInfo> transFlowInfos,
                                        List<OverFlowPayment> finalOverFlowList, Set<String> uidSet) {
        for (BankTransFlowInfo flowInfo : transFlowInfos) {
            String bankSerial = flowInfo.getBankSerial();
            String channel = flowInfo.getChannel();
            Date transDate;
            Integer transAmount;
            try {
                Checker.checkAndThrowException(StringUtils.isBlank(bankSerial), "银行流水为空！");
                transDate = DateUtil.convert2Date(flowInfo.getTransDate() + " " + flowInfo.getTransTime(), DateUtil.ALL);
                transAmount = new BigDecimal(flowInfo.getTransAmount()).multiply(new BigDecimal(100)).intValue();
            } catch (Exception e) {
                log.warn("在挂帐时发现一条异常的银行转账流水！bankSerial:{},transDate:{},transTime:{},transAmount:{}", bankSerial,
                        flowInfo.getTransDate(), flowInfo.getTransTime(), flowInfo.getTransAmount());
                infoExample.clear();
                infoExample.createCriteria().andIdEqualTo(flowInfo.getId()).andStatusEqualTo(BankFlowProcessStatusEnum.INIT.name());
                updateBankTransFlowInfoStatus(infoExample, BankFlowProcessStatusEnum.EXCEPTION);
                continue;
            }
            OverFlowPayment overFlowPayment = new OverFlowPayment();
            overFlowPayment.setBankSerial(bankSerial);
            overFlowPayment.setStatus(ChargeUpStatusEnum.CHARGING_UP.name());
            overFlowPayment.setChargeUpId(CHARGE_UP_ID);
            overFlowPayment.setTransAmount(transAmount);
            overFlowPayment.setTransDate(transDate);
            overFlowPayment.setAbstr(flowInfo.getRemark());
            overFlowPayment.setPaymentName(flowInfo.getPaymentName());
            overFlowPayment.setPaymentAccount(flowInfo.getPaymentAccount());
            overFlowPayment.setChannel(StringUtils.isBlank(channel) ? DEFAULT_CHANNEL : channel);
            overFlowPayment.setAccountBank(flowInfo.getBankName());
            overFlowPayment.setChargeUpDate(new Date());
            overFlowPayment.setOverFlowAmount(transAmount);
            String paymentAccount = flowInfo.getPaymentAccount();
            String uid = getPayerUidByAccount(paymentAccount);
            overFlowPayment.setUid(uid);
            String repayUid = overFlowPaymentService.getUidByRemark(overFlowPayment);
            overFlowPayment.setRepayUid(repayUid);
            finalOverFlowList.add(overFlowPayment);
            if (StringUtils.isNotBlank(uid)) {
                uidSet.add(uid);
            }
        }
    }

    public String getPayerUidByAccount(String paymentAccount) {
        if (StringUtils.isNotBlank(paymentAccount)) {
            try {
                //获取uid
                CardWrapper cardByCardNo = cardProxy.getCardByCardNo(paymentAccount, null, null);
                if (cardByCardNo != null && cardByCardNo.getCard() != null) {
                    return cardByCardNo.getCard().getUid();
                }
            } catch (Exception e) {
                log.info("根据账户号获取打款人用户信息异常:{}", paymentAccount);
            }
        }
        return null;
    }

    public void filterChargedUpBankTransFlow(BankTransFlowInfoExample infoExample, List<BankTransFlowInfo> transFlowInfos, List<String> bankSerialList) {
        List<OverFlowPayment> overFlowPaymentList = overFlowPaymentService.getOverFlowPayment(bankSerialList);
        if (CollectionUtils.isNotEmpty(overFlowPaymentList)) {
            List<String> existedList = overFlowPaymentList.stream().map(OverFlowPayment::getBankSerial).collect(Collectors.toList());
            infoExample.clear();
            infoExample.createCriteria().andBankSerialIn(existedList).andStatusEqualTo(BankFlowProcessStatusEnum.INIT.name());
            updateBankTransFlowInfoStatus(infoExample, BankFlowProcessStatusEnum.EXISTED);
            transFlowInfos.removeIf(t -> existedList.contains(t.getBankSerial()));
        }
    }

    public void updateBankTransFlowInfoStatus(BankTransFlowInfoExample infoExample,BankFlowProcessStatusEnum statusEnum) {
        BankTransFlowInfo updateFlowInfo = new BankTransFlowInfo();
        updateFlowInfo.setStatus(statusEnum.name());
        bankTransFlowInfoMapper.updateByExampleSelective(updateFlowInfo, infoExample);
    }

    /**
     * 批量保存挂帐流水
     * 返回成功的数量
     * @param finalOverFlowList
     * @param chargeSubTypeEnum
     * @return
     */
    public Integer saveBankTransFlowsToOverFlowPayment(List<OverFlowPayment> finalOverFlowList, ChargeSubTypeEnum chargeSubTypeEnum) {
        return finalOverFlowList.stream().mapToInt(overFlowPayment -> saveBankTransFlowToOverFlowPayment(overFlowPayment, chargeSubTypeEnum)).sum();
    }

    /**
     * 保存挂帐流水
     * @param overFlowPayment
     * @param chargeSubTypeEnum
     */
    public Integer saveBankTransFlowToOverFlowPayment(OverFlowPayment overFlowPayment, ChargeSubTypeEnum chargeSubTypeEnum) {
        try {
            overFlowPaymentService.saveBankTransFlowToOverFlowPayment(overFlowPayment, chargeSubTypeEnum);
        } catch (Exception e) {
            log.info("保存挂帐流水失败，overFlowPayment:{}", JSON.toJSONString(overFlowPayment), e);
            return 0;
        }
        log.info("保存挂帐流水成功，overFlowPayment:{}", JSON.toJSONString(overFlowPayment));
        return 1;
    }

    /**
     * 编辑信息
     * @param editChargeUpRecordReqBO 编辑信息请求体积
     */
    @Transactional(transactionManager = "transactionManager0")
    public void startEditChargeUpRecordInfo(EditChargeUpRecordReqBO editChargeUpRecordReqBO) {
        try {
            // 修改挂账操作日志的生成和插入
            EditChargeUpRecordBo editChargeUpRecordBo = overFlowPaymentService.setEditChargeUpRecordBo(editChargeUpRecordReqBO, editChargeUpRecordReqBO.getBankSerial());
            chargeUpUpdateLogService.insertChargeUpUpdateLog(editChargeUpRecordBo);
            // 需要移除该用户的原先初始换状态的修改记录。逻辑删除
            chargeUpUpdateLogService.removeInitStatusByBankSerialAndOperator(EditStatusEnum.INIT.name(), editChargeUpRecordBo.getBankSerial(), ParameterThreadLocal.getUid(), EditStatusEnum.DONE.name());
            // 修改
            editChargeUpRecordBo.setWhereUpdatedAt(editChargeUpRecordReqBO.getUpdatedAt());
            editChargeUpRecordBo.setWhereStatus(editChargeUpRecordReqBO.getStatus());
            overFlowPaymentService.editOverFlowPayment(editChargeUpRecordBo);
        } catch (Exception e) {
            log.error("【挂账记录修改】挂账记录修改接口调用异常，请求参数：{}", editChargeUpRecordReqBO, e);
            Checker.throwClientException(e.getMessage());
        }
    }
}
