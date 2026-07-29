package cn.caijiajia.accountingoperation.repository.negotiateRepayRepository;

import cn.caijiajia.accountingoperation.bo.NegotiateRepayInfoBo;
import cn.caijiajia.accountingoperation.common.constants.NegotiateFlowStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderLockEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.AccountAdjustTransLog;
import cn.caijiajia.accountingoperation.domain.AccountAdjustWorkOrder;
import cn.caijiajia.accountingoperation.domain.AccountNegotiateFlow;
import cn.caijiajia.accountingoperation.domain.AccountNegotiateFlowExample;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustTransLogMapper;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.AccountNegotiateFlowMapper;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustTransLogRepository;
import cn.caijiajia.accountingoperation.service.accountadjust.AccountAdjustWorkOrderRepository;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/24 14:56
 */
@Service
@Slf4j
public class NegotiateRepayRepository {
    @Resource
    private AccountNegotiateFlowMapper negotiateFlowMapper;

    @Autowired
    private AccountAdjustWorkOrderMapper tAccountAdjustWorkOrderMapper;

    @Autowired
    private AccountAdjustTransLogMapper accountAdjustTransLogMapper;

    @Autowired
    private AccountAdjustWorkOrderRepository accountAdjustWorkOrderRepository;

    @Autowired
    private AccountAdjustTransLogRepository accountAdjustTransLogRepository;

    /**
     * 插入协商还款申请记录
     * @param negotiateRepayInfoBo
     * @param statusEnum
     */
    public void insertRecord(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateFlowStatusEnum statusEnum) {
        AccountNegotiateFlow record = buildRecord(negotiateRepayInfoBo, statusEnum);
        negotiateFlowMapper.insertSelective(record);
    }


    public AccountNegotiateFlow queryByBizSerial(String bizSerial) {
        AccountNegotiateFlowExample example = new AccountNegotiateFlowExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<AccountNegotiateFlow> accountNegotiateFlows = negotiateFlowMapper.selectByExampleWithBLOBs(example);
        return Collections.isEmpty(accountNegotiateFlows) ? null : accountNegotiateFlows.get(0);

    }

    public void updateStatusByBizSerial(String bizSerial, NegotiateFlowStatusEnum statusEnumOriginal, NegotiateFlowStatusEnum statusEnum, String msg) {
        AccountNegotiateFlow record = AccountNegotiateFlow.builder()
                .message(msg)
                .build();
        if (statusEnum != null)
            record.setStatus(statusEnum.getBizName());
        AccountNegotiateFlowExample example = new AccountNegotiateFlowExample();
        AccountNegotiateFlowExample.Criteria criteria = example.createCriteria();
        criteria.andBizSerialEqualTo(bizSerial);
        if (statusEnumOriginal != null) {
            criteria.andStatusEqualTo(statusEnumOriginal.getBizName());
        }
        negotiateFlowMapper.updateByExampleSelective(record, example);

    }

    public void updateByBizSerial(String bizSerial, AccountNegotiateFlow record) {
        AccountNegotiateFlowExample example = new AccountNegotiateFlowExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        negotiateFlowMapper.updateByExampleSelective(record, example);
    }
    public List<AccountNegotiateFlow> queryByStatus(NegotiateFlowStatusEnum statusEnum, Integer limit, Long startId) {
        AccountNegotiateFlowExample example = new AccountNegotiateFlowExample();
        example.createCriteria().andStatusEqualTo(statusEnum.getBizName())
                        .andIdGreaterThan(startId);
        example.setOrderByClause("id");
        PageHelper.startPage(1, limit, false);
        return negotiateFlowMapper.selectByExampleWithBLOBs(example);
    }

    @Transactional(transactionManager = "transactionManager0")
    public void insertNegotiateAdjustWorkOrderInfo(AccountAdjustWorkOrder workOrder, List<AccountAdjustTransLog> accountAdjustTransLogInfos, String bizSerial) {
        tAccountAdjustWorkOrderMapper.insertSelective(workOrder);
        accountAdjustTransLogMapper.batchInsert(accountAdjustTransLogInfos);
        AccountNegotiateFlow record = AccountNegotiateFlow.builder().adjustWorkOrderNo(workOrder.getWorkOrderNo()).build();
        updateByBizSerial(bizSerial, record);
    }

    /**
     * 更新协商还款申请记录和调账记录状态
     * @param bizSerial
     * @param adjustWorkOrderNo
     * @param needAdjust
     */
    @Transactional(transactionManager = "transactionManager0")
    public void updateNegotiateConfirmResult(String bizSerial, String adjustWorkOrderNo, boolean needAdjust) {
        if (needAdjust) {
            accountAdjustWorkOrderRepository.updatetAccountAdjustWorkOrderStatus(adjustWorkOrderNo, WorkOrderStatusEnum.FINISHED);
            accountAdjustTransLogRepository.updateAccountAdjustTransLogStatus(adjustWorkOrderNo, WorkOrderLockEnum.SUCCESS);
        }
        updateStatusByBizSerial(bizSerial,null, NegotiateFlowStatusEnum.SUCCESS, NegotiateFlowStatusEnum.SUCCESS.getName());

    }

    public AccountNegotiateFlow buildRecord(NegotiateRepayInfoBo negotiateRepayInfoBo, NegotiateFlowStatusEnum statusEnum) {
        AccountNegotiateFlow record = new AccountNegotiateFlow();
        if (Objects.nonNull(negotiateRepayInfoBo.getUid()))
            record.setUid(negotiateRepayInfoBo.getUid());
        if (Objects.nonNull(negotiateRepayInfoBo.getBizSerial()))
            record.setBizSerial(negotiateRepayInfoBo.getBizSerial());
        if (Objects.nonNull(negotiateRepayInfoBo.getOrderNo()))
            record.setBillNo(negotiateRepayInfoBo.getOrderNo());
        if (Objects.nonNull(negotiateRepayInfoBo.getNegotiateAmount()))
            record.setNegotiateAmount(negotiateRepayInfoBo.getNegotiateAmount());
        if (Objects.nonNull(negotiateRepayInfoBo.getNegotiateStage()))
            record.setNegotiateStage(negotiateRepayInfoBo.getNegotiateStage());
        if (Objects.nonNull(negotiateRepayInfoBo.getFirstRepaymentDate()))
            record.setFirstRepaymentDate(negotiateRepayInfoBo.getFirstRepaymentDate());
        if (Objects.nonNull(negotiateRepayInfoBo.getAdjustType()))
            record.setAdjustType(negotiateRepayInfoBo.getAdjustType());
        if (Objects.nonNull(negotiateRepayInfoBo.getLeftAmount()))
            record.setLeftAmount(negotiateRepayInfoBo.getLeftAmount());
        if (Objects.nonNull(negotiateRepayInfoBo.getNegotiateStagePlan())){
            record.setNegotiatePlanInfo(JSON.toJSONString(negotiateRepayInfoBo.getNegotiateStagePlan()));
        }
        if (Objects.nonNull(negotiateRepayInfoBo.getHandleId()))
            record.setHandleId(negotiateRepayInfoBo.getHandleId());
        if (Objects.nonNull(negotiateRepayInfoBo.getInternalHandleId()))
           record.setInternalHandleId(negotiateRepayInfoBo.getInternalHandleId());
        if (Objects.nonNull(statusEnum))
            record.setStatus(statusEnum.getBizName());
        return record;
    }
}
