package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.bo.AccountAdjustTransLogExtend;
import cn.caijiajia.accountingoperation.common.bo.AccountAdjustBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLogExample;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustTransLogMapper;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * date 2019/7/12
 * time 下午5:36
 *
 * @author lilongsheng
 */
@Repository
@Slf4j
public class AccountAdjustTransLogRepository {
    @Autowired
    private AccountAdjustTransLogMapper accountAdjustTransLogMapper;

    public List<AccountAdjustTransLog> queryTransLogRecoredByWorkOrderNo(String workOrderNo) {
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<AccountAdjustTransLog> accountAdjustTransLogs = accountAdjustTransLogMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(accountAdjustTransLogs)) {
            return null;
        }
        return accountAdjustTransLogs;
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(String workOrderNo, WorkOrderLockEnum workOrderLockEnum) {
        updateRecord(workOrderNo, workOrderLockEnum, null);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(String workOrderNo, WorkOrderLockEnum workOrderLockEnum, String orderNo) {
        updateRecord(workOrderNo, null, workOrderLockEnum, orderNo);
    }

    /**
     * 更新明细表状态
     * @param workOrderNo
     * @param oldStatsus
     * @param workOrderLockEnum
     * @param orderNo
     */
    @Transactional(transactionManager = "transactionManager0")
    public void updateRecord(String workOrderNo, WorkOrderLockEnum oldStatsus, WorkOrderLockEnum workOrderLockEnum, String orderNo) {
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        AccountAdjustTransLogExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(workOrderNo);
        if(Objects.nonNull(oldStatsus)){
            criteria.andStatusEqualTo(oldStatsus.getBizName());
        }
        if(StringUtils.isNotBlank(orderNo)){
            criteria.andStageOrderNoEqualTo(orderNo);
        }
        AccountAdjustTransLog record = new AccountAdjustTransLog();
        if (!Objects.isNull(workOrderLockEnum)) {
            record.setStatus(workOrderLockEnum.name());
        }
        accountAdjustTransLogMapper.updateByExampleSelective(record, example);
    }

    public void insertBatch(List<AccountAdjustBo.AccountAdjustTransLogInfo> accountAdjustTransLogInfos) {
        List<AccountAdjustTransLog> list = accountAdjustTransLogInfos.stream().map(transLog->{
            AccountAdjustTransLog accountAdjustTransLog = JSON.parseObject(JSON.toJSONString(transLog), AccountAdjustTransLog.class);
            accountAdjustTransLog.setStatus(transLog.getWorkOrderLockEnum().getBizName());
            return accountAdjustTransLog;
        }).collect(Collectors.toList());
        batchInsert(list);
    }

    public void batchInsert(List<AccountAdjustTransLog> accountAdjustTransLogInfos) {
        accountAdjustTransLogMapper.batchInsert(accountAdjustTransLogInfos);

    }

    public List<AccountAdjustTransLog> queryRecordByStagePlanNos(List<String> stagePlanNos) {
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andStagePlanNoIn(stagePlanNos);
        return accountAdjustTransLogMapper.selectByExample(example);
    }

    public int sumTodayAdjustDown(String uid,List<String> orderNos){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andUidEqualTo(uid).andStatusEqualTo(WorkOrderLockEnum.SUCCESS.name())
            .andStageOrderNoIn(orderNos)
            .andCreatedAtBetween(DateUtil.getStartOfToday(), DateUtil.getEndOfToday());
        List<AccountAdjustTransLog> tAccountAdjustWorkOrders = accountAdjustTransLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(tAccountAdjustWorkOrders)){
            return 0;
        }
        return tAccountAdjustWorkOrders.stream().mapToInt(it->{
            return amount(it.getFee(),it.getFeeDirection()) +
                amount(it.getWarrantyFee(),it.getWarrantyFeeDirection()) +
                amount(it.getLateFee(),it.getLateFeeDirection()) +
                amount(it.getInterest(),it.getInterestDirection()) +
                it.getEarlySettle();
        }).sum();
    }

    private int amount(int amt,String direction){
        return direction.equals(AccountAdjustOrderDirectionEnum.DOWN.name()) ? amt : 0;
    }

    public List<AccountAdjustTransLog> selectInfoList(String workOrderNo, WorkOrderLockEnum workOrderLockEnum){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusEqualTo(workOrderLockEnum.getBizName());
         return accountAdjustTransLogMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 自动调增场景拼接调账transLog
     * @param accountAdjustTransLogs
     * @param loanCoreOrderInfos
     * @param autoWorkOrderNo
     * @return
     */
    public List<AccountAdjustTransLog> buildAccountAdjustTransLog(
            List<AccountAdjustTransLog> accountAdjustTransLogs,
            LoanInfoNewItemFeignV2 loanCoreOrderInfos,
            String autoWorkOrderNo){
        List<AccountAdjustTransLog> accountAdjustTransLogInfos = new ArrayList<>();
        String up = AccountAdjustOrderDirectionEnum.UP.name();

        List<LoanTermNewItemFeignV2> termList = loanCoreOrderInfos.getTermList();
        // 分期-成分
        Map<String, List<LoanBnpNewItemFeignV2>> planNoBnpCollect = termList.stream().collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermId, LoanTermNewItemFeignV2::getBnpList));
        // 分期-分期对象信息
        Map<String, LoanTermNewItemFeignV2> loanTermNewItemFeignCollect = termList.stream().collect(Collectors.toMap(LoanTermNewItemFeignV2::getTermId, Function.identity()));
        accountAdjustTransLogs.forEach(transLog->{
            String stagePlanNo = transLog.getStagePlanNo();
            List<LoanBnpNewItemFeignV2> loanBnpNewItemFeigns = planNoBnpCollect.get(stagePlanNo);
            // 获取调增前的分期成分
            Map<BnpTypeEnum, Integer> loanBnpMap  =new HashMap<>();
            // 每个分期已调账的成分金额
            Map<BnpTypeEnum, Integer> loanBnpAdjustMap  =new HashMap<>();
            for (LoanBnpNewItemFeignV2 itemFeign: loanBnpNewItemFeigns) {
                BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(itemFeign.getBnpType());
                loanBnpMap.put(bnpTypeEnum, IntegerUtil.nullToZeroInt(itemFeign.getUnpaidAmt()));
                loanBnpAdjustMap.put(bnpTypeEnum, IntegerUtil.nullToZeroInt(itemFeign.getAdjAmt()));
            }

            AccountAdjustTransLog accountAdjustTransLog = new AccountAdjustTransLog();
            accountAdjustTransLog.setWorkOrderNo(autoWorkOrderNo);
            accountAdjustTransLog.setUid(loanCoreOrderInfos.getUid());
            accountAdjustTransLog.setStageOrderNo(loanCoreOrderInfos.getBillNo());
            accountAdjustTransLog.setStagePlanNo(stagePlanNo);
            accountAdjustTransLog.setFeeDirection(up);
            accountAdjustTransLog.setInterestDirection(up);
            accountAdjustTransLog.setLateFeeDirection(up);
            accountAdjustTransLog.setPrincipalDirection(up);
            accountAdjustTransLog.setWarrantyFeeDirection(up);
            accountAdjustTransLog.setAmcFeeDirection(up);
            accountAdjustTransLog.setStatus(WorkOrderLockEnum.DOING.getBizName());
            //调整金额
            accountAdjustTransLog.setPrincipal(0);
            accountAdjustTransLog.setFee(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.FEE));
            accountAdjustTransLog.setWarrantyFee(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.WARRANTY_FEE));
            accountAdjustTransLog.setAmcFee(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.AMC_FEE));
            accountAdjustTransLog.setLateFee(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.LATE_FEE));
            accountAdjustTransLog.setInterest(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.INTEREST));
            accountAdjustTransLog.setEarlySettle(getAdjustAmount(loanBnpAdjustMap, transLog, ComponentsEnum.EARLY_SETTLE_FEE));
            //调整前金额
            accountAdjustTransLog.setRawPrincipal(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.PRINCIPAL)));
            accountAdjustTransLog.setRawFee(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.INTEREST)));
            accountAdjustTransLog.setRawLateFee(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.LATE_FEE)));
            accountAdjustTransLog.setRawInterest(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.PENALTY)));
            accountAdjustTransLog.setRawWarrantyFee(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.GUARANTEE_FEE)));
            accountAdjustTransLog.setRawAmcFee(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.AMC_FEE)));
            accountAdjustTransLog.setRawEarlySettle(IntegerUtil.nullToZeroInt(loanBnpMap.get(BnpTypeEnum.ADV_SETTLE_FEE)));
            //已调减金额
            accountAdjustTransLog.setDownFee(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.INTEREST)));
            accountAdjustTransLog.setDownLateFee(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.LATE_FEE)));
            accountAdjustTransLog.setDownInterest(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.PENALTY)));
            accountAdjustTransLog.setDownWarrantyFee(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.GUARANTEE_FEE)));
            accountAdjustTransLog.setDownAmcFee(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.AMC_FEE)));
            accountAdjustTransLog.setDownEarlySettle(IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(BnpTypeEnum.ADV_SETTLE_FEE)));
            LoanTermNewItemFeignV2 loanTermNewItemFeignV2 = loanTermNewItemFeignCollect.get(stagePlanNo);
            // 分期逾期天数
            Integer overdueDays = DateUtil.differenceDay(loanTermNewItemFeignV2.getPmtDueDate().getTime());
            accountAdjustTransLog.setStageOverdueDays(overdueDays);
            AccountAdjustTransLogExtend planExtend = JSONObject.parseObject(transLog.getExtend(), AccountAdjustTransLogExtend.class);
            // 扩展字段赋值
            List<LoanSubBnpNewItemFeign>  subBnpNewItemFeigns = loanTermNewItemFeignV2.getSubBnpList();
            if (CollectionUtils.isNotEmpty(subBnpNewItemFeigns) && accountAdjustTransLog.getWarrantyFee() > 0) {
                // 重算子保费明细
                getSubWarrantyFeeAdjustDetail(accountAdjustTransLog.getWarrantyFee(), planExtend, DirectionEnum.UP.name(), subBnpNewItemFeigns);
            }
            accountAdjustTransLog.setExtend(JSONObject.toJSONString(planExtend));
            accountAdjustTransLogInfos.add(accountAdjustTransLog);
        });

        return accountAdjustTransLogInfos;
    }

    public void getSubWarrantyFeeAdjustDetail(int adjustWarrantyAmt, AccountAdjustTransLogExtend planExtend, String warrantyFeeDirection, List<LoanSubBnpNewItemFeign> bnpNewItemFeigns) {
        if (DirectionEnum.DOWN.name().equals(warrantyFeeDirection)) {
            getDownSubWarrantyFee(adjustWarrantyAmt, planExtend, bnpNewItemFeigns);
        } else if (DirectionEnum.UP.name().equals(warrantyFeeDirection)) {
            getUpSubWarrantyFee(adjustWarrantyAmt, planExtend, bnpNewItemFeigns);
        }
    }

    /**
     * 获取双保费调整金额
     * 调减-先从保2开始
     * @param adjustWarrantyFee
     * @param extend
     * @param subComponents
     */
    public void getDownSubWarrantyFee(int adjustWarrantyFee, AccountAdjustTransLogExtend extend, List<LoanSubBnpNewItemFeign> subComponents) {
        Map<String, LoanSubBnpNewItemFeign> subMap = subComponents.stream().collect(Collectors.toMap(LoanSubBnpNewItemFeign::getBnpType,Function.identity()));
        int guarFeeOut = getSubComponentsLeftAmount(subMap, SubBnpTypeEnum.GUARANTEE_FEE_OUT.getBnpType());
        if(adjustWarrantyFee <= guarFeeOut) {
            extend.setWarrantyFeeOut(adjustWarrantyFee);
        } else if(adjustWarrantyFee > guarFeeOut) {
            extend.setWarrantyFeeOut(guarFeeOut);
            extend.setWarrantyFeeIn(adjustWarrantyFee - guarFeeOut);
        }
    }

    private int getSubComponentsLeftAmount(Map<String, LoanSubBnpNewItemFeign> subMap, String component) {
        if(Objects.isNull(subMap.get(component))) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(subMap.get(component).getUnpaidAmt());
    }

    /**
     * 获取双保费调整金额
     * 调增-先从保1开始
     * @param adjustWarrantyFee
     * @param extend
     * @param subComponents
     */
    public void getUpSubWarrantyFee(int adjustWarrantyFee, AccountAdjustTransLogExtend extend, List<LoanSubBnpNewItemFeign> subComponents) {
        Map<String, LoanSubBnpNewItemFeign> subMap = subComponents.stream().collect(Collectors.toMap(LoanSubBnpNewItemFeign::getBnpType,Function.identity()));
        int guarFeeIn = getSubComponentsAdjustAmount(subMap, SubBnpTypeEnum.GUARANTEE_FEE_IN.getBnpType());
        if(adjustWarrantyFee <= guarFeeIn) {
            extend.setWarrantyFeeIn(adjustWarrantyFee);
        } else if(adjustWarrantyFee > guarFeeIn) {
            extend.setWarrantyFeeIn(guarFeeIn);
            extend.setWarrantyFeeOut(adjustWarrantyFee - guarFeeIn);
        }
    }

    private int getSubComponentsAdjustAmount(Map<String, LoanSubBnpNewItemFeign> subMap, String component) {
        if(Objects.isNull(subMap.get(component))) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(subMap.get(component).getAdjAmt());
    }


    /**
     * 计算本次应调增金额
     * 调增金额 = min(本次需恢复金额，还款计划当期已调减金额)
     * 防止自动调增前，业务已手动调增过数据，造成重复调增
     *
     * @param accountAdjustTransLog
     * @param componentsEnum
     * @return
     */
    public Integer getAdjustAmount(Map<BnpTypeEnum, Integer> loanBnpAdjustMap, AccountAdjustTransLog accountAdjustTransLog, ComponentsEnum componentsEnum) {
        int adjustAmount = 0;
        switch (componentsEnum) {
            case FEE:
                // 手续费变化量(利息)
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getFee());
                break;
            case WARRANTY_FEE:
                // 担保费变化量
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getWarrantyFee());
                break;
            case AMC_FEE:
                // 资产咨询管理费变化量
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getAmcFee());
                break;
            case EARLY_SETTLE_FEE:
                // 提前结清手续费变化量
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getEarlySettle());
                break;
            case LATE_FEE:
                // 滞纳金变化量（违约金）
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getLateFee());
                break;
            case INTEREST:
                // 罚息变化量
                adjustAmount = IntegerUtil.nullToZeroInt(accountAdjustTransLog.getInterest());
                break;
            default:
                break;
        }
        BnpTypeEnum bnpTypeEnum = TnqBillClientProxy.COMPONENT_BNP_MAP.get(componentsEnum);
        // 对于成分以调减金额
        int adjDown = IntegerUtil.nullToZeroInt(loanBnpAdjustMap.get(bnpTypeEnum));
        return Math.min(adjDown, adjustAmount);
    }

    /**
     * 更新 account_adjust_trans_log 表状态
     */
    public void updateAccountAdjustTransLogStatus(String workOrderNo, WorkOrderLockEnum workOrderLockEnum){
        if(StringUtils.isBlank(workOrderNo)){
            return;
        }
        AccountAdjustTransLog record = new AccountAdjustTransLog();
        record.setStatus(workOrderLockEnum.name());

        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);

        int flag = accountAdjustTransLogMapper.updateByExampleSelective(record, example);
        log.info("更新 account_adjust_trans_log 表状态 = {}" , flag);
    }

    /**
     * 更新 account_adjust_trans_log 表状态
     */
    public void updatAdjustTransLogStatusByPlan(String workOrderNo, List<String> planNos,
                                                WorkOrderLockEnum whereWorkOrderLockEnum,
                                                WorkOrderLockEnum updateWorkOrderLockEnum){
        AccountAdjustTransLog record = new AccountAdjustTransLog();
        record.setStatus(updateWorkOrderLockEnum.name());

        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo)
        .andStagePlanNoIn(planNos)
        .andStatusEqualTo(whereWorkOrderLockEnum.getBizName());

        int flag = accountAdjustTransLogMapper.updateByExampleSelective(record, example);
        log.info("更新 account_adjust_trans_log 表状态 = {}" , flag);
    }

    /**
     * 查询工单调账明细
     * @param workOrderNo
     * @param statusList
     * @return
     */
    public List<AccountAdjustTransLog> queryAccountAdjustTransLog(List<String> workOrderNo, List<String> statusList){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        AccountAdjustTransLogExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoIn(workOrderNo);
        if(CollectionUtils.isNotEmpty(statusList)){
            criteria.andStatusIn(statusList);
        }
        return accountAdjustTransLogMapper.selectByExampleWithBLOBs(example);
    }


    public int selectAccountAdjustTransLogByStatus(String orderNo, String status){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        AccountAdjustTransLogExample.Criteria criteria = example.createCriteria();
        criteria.andStageOrderNoEqualTo(orderNo);
        criteria.andStatusEqualTo(status);
        return accountAdjustTransLogMapper.countByExample(example);
    }

    /**
     * 查询工单调账明细
     * @return
     */
    public List<AccountAdjustTransLog> getAccountAdjustTransLog(List<String> orderNos){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        AccountAdjustTransLogExample.Criteria criteria = example.createCriteria();
        criteria.andStageOrderNoIn(orderNos);
        return accountAdjustTransLogMapper.selectByExample(example);
    }

    /**
     * 查询工单调账明细
     * @return
     */
    public List<AccountAdjustTransLog> getAccountAdjustTransLog(List<String> orderNos, List<String> statusList,
                                                                Date start, Date end){
        AccountAdjustTransLogExample example = new AccountAdjustTransLogExample();
        AccountAdjustTransLogExample.Criteria criteria = example.createCriteria();
        criteria.andStageOrderNoIn(orderNos);
        criteria.andCreatedAtBetween(start, end);
        if(CollectionUtils.isNotEmpty(statusList)){
            criteria.andStatusIn(statusList);
        }
        return accountAdjustTransLogMapper.selectByExample(example);
    }

}
