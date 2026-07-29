package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.AccountAdjustTypeEnum;
import cn.caijiajia.accountingoperation.common.constants.NegotiateFlowStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.adjust.AdjustSourceEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustWorkOrderMapper;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * date 2019/6/10
 * time 下午1:35
 *
 * @author lilongsheng
 */
@Repository
@Slf4j
public class AccountAdjustWorkOrderRepository {

    @Autowired
    private AccountAdjustWorkOrderMapper tAccountAdjustWorkOrderMapper;

    private static final String reason = "约定期内未还款自动调增";


    @Transactional(transactionManager = "transactionManager0")
    public void insertRecord(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        AccountAdjustWorkOrder record = buildRecord(accountAdjustWorkOrderInfo);
        tAccountAdjustWorkOrderMapper.insertSelective(record);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        AccountAdjustWorkOrderExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(accountAdjustWorkOrderInfo.getWorkOrderNo());

        AccountAdjustWorkOrder record = buildRecord(accountAdjustWorkOrderInfo);
        tAccountAdjustWorkOrderMapper.updateByExampleSelective(record, example);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecordWithWorkerOrderNo(String workOrderNo, AccountAdjustWorkOrder record) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        AccountAdjustWorkOrderExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(workOrderNo);
        tAccountAdjustWorkOrderMapper.updateByExampleSelective(record, example);
    }

    public static AccountAdjustWorkOrder buildRecord(AccountAdjustBo.AccountAdjustWorkOrderInfo accountAdjustWorkOrderInfo) {
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();

        if (!Objects.isNull(accountAdjustWorkOrderInfo.getFee())) {
            record.setFee(accountAdjustWorkOrderInfo.getFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getLateFee())) {
            record.setLateFee(accountAdjustWorkOrderInfo.getLateFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getInterest())) {
            record.setInterest(accountAdjustWorkOrderInfo.getInterest());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getWarrantyFee())) {
            record.setWarrantyFee(accountAdjustWorkOrderInfo.getWarrantyFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getAmcFee())) {
            record.setAmcFee(accountAdjustWorkOrderInfo.getAmcFee());
        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getPrincipal())) {
            record.setPrincipal(accountAdjustWorkOrderInfo.getPrincipal());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawFee())) {
            record.setRawFee(accountAdjustWorkOrderInfo.getRawFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawLateFee())) {
            record.setRawLateFee(accountAdjustWorkOrderInfo.getRawLateFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawInterest())) {
            record.setRawInterest(accountAdjustWorkOrderInfo.getRawInterest());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawWarrantyFee())) {
            record.setRawWarrantyFee(accountAdjustWorkOrderInfo.getRawWarrantyFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawAmcFee())) {
            record.setRawAmcFee(accountAdjustWorkOrderInfo.getRawAmcFee());

        }
        if (!Objects.isNull(accountAdjustWorkOrderInfo.getRawPrincipal())) {
            record.setRawPrincipal(accountAdjustWorkOrderInfo.getRawPrincipal());

        }
        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getAuditor())) {
            record.setAuditor(accountAdjustWorkOrderInfo.getAuditor());

        }

        if (!Objects.isNull(accountAdjustWorkOrderInfo.getAuditorDate())) {
            record.setAuditorDate(accountAdjustWorkOrderInfo.getAuditorDate());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name())) {
            record.setStatus(accountAdjustWorkOrderInfo.getWorkOrderStatusEnum().name());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getRejectReason())) {
            record.setRejectReason(accountAdjustWorkOrderInfo.getRejectReason());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getWorkOrderNo())) {
            record.setWorkOrderNo(accountAdjustWorkOrderInfo.getWorkOrderNo());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getStagePlanNo())) {
            record.setStagePlanNo(accountAdjustWorkOrderInfo.getStagePlanNo());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getStageOrderNo())) {
            record.setOrderNo(accountAdjustWorkOrderInfo.getStageOrderNo());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getReason())) {
            record.setReason(accountAdjustWorkOrderInfo.getReason());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getOrderReason())) {
            record.setOrderReason(accountAdjustWorkOrderInfo.getOrderReason());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getOperator())) {
            record.setOperator(accountAdjustWorkOrderInfo.getOperator());

        }

        if (!Objects.isNull(accountAdjustWorkOrderInfo.getOperatorDate())) {
            record.setOperatorDate(accountAdjustWorkOrderInfo.getOperatorDate());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getTaskNo())) {
            record.setTaskNo(accountAdjustWorkOrderInfo.getTaskNo());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getExtend())) {
            record.setExtend(accountAdjustWorkOrderInfo.getExtend());

        }

        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getMessage())) {
            record.setMessage(accountAdjustWorkOrderInfo.getMessage());
        }
        if (accountAdjustWorkOrderInfo.getEarlySettle() != null) {
            record.setEarlySettle(accountAdjustWorkOrderInfo.getEarlySettle());
        }
        if (accountAdjustWorkOrderInfo.getRawEarlySettle() != null) {
            record.setRawEarlySettle(accountAdjustWorkOrderInfo.getRawEarlySettle());
        }
        if (StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getAdjustDirection())) {
            record.setAdjustDirection(accountAdjustWorkOrderInfo.getAdjustDirection());
        }

        if(null != accountAdjustWorkOrderInfo.getOverdueDays()){
            record.setOverdueDays(accountAdjustWorkOrderInfo.getOverdueDays());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getAdjustDimension())){
            record.setAdjustDimension(accountAdjustWorkOrderInfo.getAdjustDimension());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getAdjustSource())){
            record.setAdjustSource(accountAdjustWorkOrderInfo.getAdjustSource());
        }
        if(null != accountAdjustWorkOrderInfo.getExpireDayAutoAdjust()){
            record.setExpireDayAutoAdjust(accountAdjustWorkOrderInfo.getExpireDayAutoAdjust());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getSystemSource())){
            record.setSystemSource(accountAdjustWorkOrderInfo.getSystemSource());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getUid())){
            record.setUid(accountAdjustWorkOrderInfo.getUid());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getBizSerial())){
            record.setBizSerial(accountAdjustWorkOrderInfo.getBizSerial());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getRealOperator())){
            record.setRealOperator(accountAdjustWorkOrderInfo.getRealOperator());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getBusiType())){
            record.setBusiType(accountAdjustWorkOrderInfo.getBusiType());
        }
        if(StringUtils.isNotBlank(accountAdjustWorkOrderInfo.getBusiExtend())){
            record.setBusiExtend(accountAdjustWorkOrderInfo.getBusiExtend());
        }
        return record;
    }

    public AccountAdjustWorkOrder queryWorkOrderRecoredByTaskNo(String taskNo) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andTaskNoEqualTo(taskNo);
        List<AccountAdjustWorkOrder> accountAdjustWorkOrders = tAccountAdjustWorkOrderMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(accountAdjustWorkOrders)) {
            return null;
        }
        return accountAdjustWorkOrders.get(0);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(String workOrderNo, String auditor, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum, String message) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();
        record.setAuditor(auditor);
        record.setAuditorDate(new Date());
        record.setRejectReason(rejectReason);
        record.setStatus(workOrderStatusEnum.getBizName());
        record.setMessage(message);
        tAccountAdjustWorkOrderMapper.updateByExampleSelective(record, example);
    }

    public AccountAdjustWorkOrder queryWorkOrderRecoredByWorkOrderNo(String workOrderNo) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<AccountAdjustWorkOrder> accountAdjustWorkOrders = tAccountAdjustWorkOrderMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(accountAdjustWorkOrders)) {
            return null;
        }
        return accountAdjustWorkOrders.get(0);
    }

    public List<AccountAdjustWorkOrder> queryWorkOrderRecordByOrderNoAndStatus(List<String> orderNos, List<String> statusEnums) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andOrderNoIn(orderNos).andStatusIn(statusEnums);
        List<AccountAdjustWorkOrder> tAccountAdjustWorkOrders = tAccountAdjustWorkOrderMapper.selectByExample(example);
        return tAccountAdjustWorkOrders;
    }

    public List<AccountAdjustWorkOrder> queryWorkOrderRecordByOrderNoAndStatus(String orderNo, List<String> statusEnums, Date start, Date end) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andOrderNoEqualTo(orderNo).andStatusIn(statusEnums).andCreatedAtBetween(start, end);
        List<AccountAdjustWorkOrder> tAccountAdjustWorkOrders = tAccountAdjustWorkOrderMapper.selectByExample(example);
        return tAccountAdjustWorkOrders;
    }


    /**
     * 查询工单信息
     * @param workOrderNo
     * @param accountAdjustTypeEnum
     */
    public AccountAdjustWorkOrder queryWorkInfo(String workOrderNo, AccountAdjustTypeEnum accountAdjustTypeEnum){
        AccountAdjustWorkOrderExample workExample = new AccountAdjustWorkOrderExample();
        workExample.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo)
                .andAdjustDirectionEqualTo(accountAdjustTypeEnum.name());
        List<AccountAdjustWorkOrder> accountAdjustWorkOrders = tAccountAdjustWorkOrderMapper.selectByExample(workExample);
        if (CollectionUtils.isEmpty(accountAdjustWorkOrders)) {
            log.info("workOrderNo = {}, 源工单不存在", workOrderNo);
            throw new CjjClientException(9999, "源工单不存");
        }
        return accountAdjustWorkOrders.get(0);
    }


    /**
     * 保存到调账工单表
     * @param workOrder
     * @param componentsEnumIntegerMap
     * @return
     */
    public AccountAdjustWorkOrder saveAccountAdjustWorkOrder(AccountAdjustWorkOrder workOrder,
                                                             Map<ComponentsEnum, Integer> componentsEnumIntegerMap,
                                                             Map<BnpTypeEnum, Integer> componentsUnpaidAmt,
                                                             int maxOverDueDays,
                                                             List<AccountAdjustTransLog> accountAdjustTransLogs,
                                                             String workOrderNo) {

        // 利息
        int feeDown = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.INTEREST)).orElse(0);
        // 罚息
        int interestDown = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.PENALTY)).orElse(0);
        // 滞纳金
        int lateFeeDown = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.LATE_FEE)).orElse(0);
        // 提前结清手续费
        int earlySettleDown = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.ADV_SETTLE_FEE)).orElse(0);
        // 担保费
        int warrantyFeeDown = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.GUARANTEE_FEE)).orElse(0);
        // 本金
        int principal = Optional.ofNullable(componentsUnpaidAmt.get(BnpTypeEnum.PRINCIPAL)).orElse(0);

        AccountAdjustWorkOrder accountAdjustWorkOrder = new AccountAdjustWorkOrder();
        accountAdjustWorkOrder.setWorkOrderNo(workOrderNo);
        accountAdjustWorkOrder.setTaskNo(UUID.randomUUID().toString());
        accountAdjustWorkOrder.setReason(reason);
        // 客户维度调账，订单号可能有多个，这里不设值
        accountAdjustWorkOrder.setOrderNo(StringUtils.isBlank(workOrder.getSystemSource()) ?
                accountAdjustTransLogs.get(0).getStageOrderNo() : "");
        accountAdjustWorkOrder.setOrderReason(reason);
        accountAdjustWorkOrder.setOperator("system");
        accountAdjustWorkOrder.setOperatorDate(new Date());
        accountAdjustWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        accountAdjustWorkOrder.setFee(componentsEnumIntegerMap.get(ComponentsEnum.FEE));
        accountAdjustWorkOrder.setInterest(componentsEnumIntegerMap.get(ComponentsEnum.INTEREST));
        accountAdjustWorkOrder.setLateFee(componentsEnumIntegerMap.get(ComponentsEnum.LATE_FEE));
        accountAdjustWorkOrder.setWarrantyFee(componentsEnumIntegerMap.get(ComponentsEnum.WARRANTY_FEE));
        accountAdjustWorkOrder.setRawFee(feeDown);
        accountAdjustWorkOrder.setRawInterest(interestDown);
        accountAdjustWorkOrder.setRawLateFee(lateFeeDown);
        accountAdjustWorkOrder.setRawWarrantyFee(warrantyFeeDown);
        accountAdjustWorkOrder.setRawPrincipal(principal);
        accountAdjustWorkOrder.setAdjustDirection(AccountAdjustOrderDirectionEnum.UP.name());
        accountAdjustWorkOrder.setRawEarlySettle(earlySettleDown);
        accountAdjustWorkOrder.setEarlySettle(componentsEnumIntegerMap.get(ComponentsEnum.EARLY_SETTLE_FEE));
        accountAdjustWorkOrder.setAdjustDimension(workOrder.getAdjustDimension());
        accountAdjustWorkOrder.setAdjustSource(AdjustSourceEnum.AUTO_UP.getValue());
        accountAdjustWorkOrder.setOverdueDays(maxOverDueDays);
        accountAdjustWorkOrder.setUid(accountAdjustTransLogs.get(0).getUid());
        tAccountAdjustWorkOrderMapper.insertSelective(accountAdjustWorkOrder);
        log.info("account_adjust_work_order新增记录成功, 自动调增工单号 = {}", workOrderNo);
        return accountAdjustWorkOrder;
    }

    public AccountAdjustWorkOrder buildAccountAdjustWorkOrder(List<AccountAdjustTransLog> adjustTransLogInfoList,
                                            AccountAdjustWorkOrder oldAdjustWorkOrder,
                                            String autoWorkOrderNo,
                                            int maxOverDueDays){
        //本次调增成分：利息, 罚息, 滞纳金, 提前结清手续费,担保费
        int fee=0, interest=0, lateFee = 0, earlySettle = 0, warrantyFee = 0, amcFee = 0;
        // 调增前成分：
        int rawFee = 0, rawInterest=0, rawLateFee = 0, rawEarlySettle = 0, rawWarrantyFee = 0, rawAmcFee = 0, rawPrincipal = 0;
        for (AccountAdjustTransLog accountAdjustTransLogInfo: adjustTransLogInfoList) {
            fee += accountAdjustTransLogInfo.getFee();
            interest += accountAdjustTransLogInfo.getInterest();
            lateFee += accountAdjustTransLogInfo.getLateFee();
            earlySettle += accountAdjustTransLogInfo.getEarlySettle();
            warrantyFee += accountAdjustTransLogInfo.getWarrantyFee();
            amcFee += AmountUtil.null2Zero(accountAdjustTransLogInfo.getAmcFee());

            rawFee += accountAdjustTransLogInfo.getRawFee();
            rawInterest += accountAdjustTransLogInfo.getRawInterest();
            rawLateFee += accountAdjustTransLogInfo.getRawLateFee();
            rawEarlySettle += accountAdjustTransLogInfo.getRawEarlySettle();
            rawWarrantyFee += accountAdjustTransLogInfo.getRawWarrantyFee();
            rawAmcFee += AmountUtil.null2Zero(accountAdjustTransLogInfo.getRawAmcFee());
            rawPrincipal += accountAdjustTransLogInfo.getRawPrincipal();
        }

        AccountAdjustWorkOrder accountAdjustWorkOrder = new AccountAdjustWorkOrder();
        accountAdjustWorkOrder.setWorkOrderNo(autoWorkOrderNo);
        accountAdjustWorkOrder.setTaskNo(UUID.randomUUID().toString());
        accountAdjustWorkOrder.setReason(reason);
        // 客户维度调账，订单号可能有多个，这里不设值
        accountAdjustWorkOrder.setOrderNo(StringUtils.isBlank(oldAdjustWorkOrder.getSystemSource()) ?
                adjustTransLogInfoList.get(0).getStageOrderNo() : "");
        accountAdjustWorkOrder.setOrderReason(reason);
        accountAdjustWorkOrder.setOperator("system");
        accountAdjustWorkOrder.setOperatorDate(new Date());
        accountAdjustWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        accountAdjustWorkOrder.setFee(fee);
        accountAdjustWorkOrder.setInterest(interest);
        accountAdjustWorkOrder.setLateFee(lateFee);
        accountAdjustWorkOrder.setEarlySettle(earlySettle);
        accountAdjustWorkOrder.setWarrantyFee(warrantyFee);
        accountAdjustWorkOrder.setAmcFee(amcFee);

        accountAdjustWorkOrder.setRawFee(rawFee);
        accountAdjustWorkOrder.setRawInterest(rawInterest);
        accountAdjustWorkOrder.setRawLateFee(rawLateFee);
        accountAdjustWorkOrder.setRawEarlySettle(rawEarlySettle);
        accountAdjustWorkOrder.setRawWarrantyFee(rawWarrantyFee);
        accountAdjustWorkOrder.setRawAmcFee(rawAmcFee);
        accountAdjustWorkOrder.setRawPrincipal(rawPrincipal);
        accountAdjustWorkOrder.setAdjustDirection(AccountAdjustOrderDirectionEnum.UP.name());

        accountAdjustWorkOrder.setAdjustDimension(oldAdjustWorkOrder.getAdjustDimension());
        accountAdjustWorkOrder.setAdjustSource(AdjustSourceEnum.AUTO_UP.getValue());
        accountAdjustWorkOrder.setOverdueDays(maxOverDueDays);
        accountAdjustWorkOrder.setUid(adjustTransLogInfoList.get(0).getUid());
        return accountAdjustWorkOrder;
    }

    public void insertSelective(AccountAdjustWorkOrder accountAdjustWorkOrder){
        tAccountAdjustWorkOrderMapper.insertSelective(accountAdjustWorkOrder);
    }


    /**
     * 更新account_adjust_work_order表状态
     * @param workOrderNo
     */
    public void updatetAccountAdjustWorkOrderStatus(String workOrderNo, WorkOrderStatusEnum autoAdjustStatusEnum){
        if(StringUtils.isBlank(workOrderNo)){
            return;
        }
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();
        record.setStatus(autoAdjustStatusEnum.name());
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        int flag = tAccountAdjustWorkOrderMapper.updateByExampleSelective(record, example);
        log.info("更新account_adjust_work_order表状态  flag = {}", flag);
    }

    /**
     * 获取工单信息
     */
    public List<AccountAdjustWorkOrder> queryAccountAdjustWorkOrder(List<String> workOrderNoList, List<String> statusList){
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        AccountAdjustWorkOrderExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoIn(workOrderNoList);
        if(CollectionUtils.isNotEmpty(statusList)){
            criteria.andStatusIn(statusList);
        }
        return tAccountAdjustWorkOrderMapper.selectByExample(example);
    }

    /**
     * 根据条件获取工单信息
     * @param example
     * @return
     */
    public List<AccountAdjustWorkOrder> queryAccountAdjustWorkOrder(AccountAdjustWorkOrderExample example){
        return tAccountAdjustWorkOrderMapper.selectByExample(example);
    }

    /**
     * 更新工单状态
     *
     * @param workOrderNo
     * @param oldStatus
     * @param updateWorkOrderStatusEnum
     */
    @Transactional(transactionManager = "transactionManager0")
    public void updateAdjustStatus(String workOrderNo, String oldStatus,WorkOrderStatusEnum updateWorkOrderStatusEnum,
                                   String errorMsg) {
        AccountAdjustWorkOrder record = new AccountAdjustWorkOrder();
//        record.setWorkOrderNo(workOrderNo);
        record.setStatus(updateWorkOrderStatusEnum.getBizName());
        record.setMessage(StringUtils.left(errorMsg, 100));

        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusEqualTo(oldStatus);
        int flag = tAccountAdjustWorkOrderMapper.updateByExampleSelective(record, example);
        log.info("更新工单状态 = {}", flag);
    }

    public List<AccountAdjustWorkOrder> queryByStatus(WorkOrderStatusEnum statusEnum, Integer limit, Integer startId) {
        AccountAdjustWorkOrderExample example = new AccountAdjustWorkOrderExample();
        example.createCriteria().andStatusEqualTo(statusEnum.name())
                .andIdGreaterThan(startId).andBusiTypeIsNotNull();
        example.setOrderByClause("id");
        PageHelper.startPage(1, limit, false);
        return tAccountAdjustWorkOrderMapper.selectByExampleWithBLOBs(example);
    }

}
