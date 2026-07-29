package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.OfflineRepayWorkOrderExtendBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayWorkOrderBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.OfflineRepayWorkOrderReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayWorkOrderMapper;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.accountingoperation.util.DateTransUtil;
import cn.caijiajia.repayengine.common.req.RepayReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Date:2019/1/9
 * Time:上午9:33
 *
 * @author:lilongsheng
 */
@Service
@Slf4j
public class OfflineRepayWorkOrderService {
    @Autowired
    private Configs configs;
    @Autowired
    private OfflineRepayWorkOrderMapper offlineRepayWorkOrderMapper;

    public List<OfflineRepayWorkOrderWithBLOBs> getOfflineRepayWorkOrderWithBLOBsList(OfflineRepayWorkOrderReq req) {

        return offlineRepayWorkOrderMapper.selectWorkOrder(req);
    }

    public List<OfflineRepayWorkOrderWithBLOBs> getOfflineRepayWorkOrderWithBLOBsByWorkOrderNo(String workOrderNo) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        workOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        return offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(workOrderExample);
    }

    public Boolean determineWorkOrderExisted(String workOrderNo) {
        final OfflineRepayWorkOrderExample offlineRepayWorkOrderExample = new OfflineRepayWorkOrderExample();
        offlineRepayWorkOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrder = offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(offlineRepayWorkOrderExample);
        return CollectionUtils.isNotEmpty(offlineRepayWorkOrder);
    }

    public void udpateByWorkOrderNo(String workOrderNo, OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        final OfflineRepayWorkOrderExample offlineRepayWorkOrderExample = new OfflineRepayWorkOrderExample();
        offlineRepayWorkOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        offlineRepayWorkOrderMapper.updateByExampleSelective(offlineRepayWorkOrderWithBLOBs, offlineRepayWorkOrderExample);
    }

    public void insertSelective(OfflineRepayWorkOrderWithBLOBs offlineRepayWorkOrderWithBLOBs) {
        offlineRepayWorkOrderMapper.insertSelective(offlineRepayWorkOrderWithBLOBs);
    }

    public OfflineRepayWorkOrderWithBLOBs selectByWorkOrderNo(String workOrderNo) {
        return offlineRepayWorkOrderMapper.selectByWorkOrderNo(workOrderNo);
    }

    public OfflineRepayWorkOrderWithBLOBs selectWithBLOBsByWorkOrderNo(String workOrderNo) {
        return offlineRepayWorkOrderMapper.selectByWorkOrderNo(workOrderNo);
    }

    public OfflineRepayWorkOrder selectByTaskNo(String taskNo) {
        return offlineRepayWorkOrderMapper.selectByTaskNo(taskNo);
    }

    public void updateWorkOrderByWorkOrderNo(OfflineRepayWorkOrderBo offlineRepayWorkOrderBo) {
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(offlineRepayWorkOrderBo.getWorkOrderNo());

        final OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        setUpdateRecord(updateRecord, offlineRepayWorkOrderBo);
        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    private void setUpdateRecord(OfflineRepayWorkOrderWithBLOBs updateRecord, OfflineRepayWorkOrderBo offlineRepayWorkOrderBo) {
        if (StringUtils.isNotEmpty(offlineRepayWorkOrderBo.getAuditor())) {
            updateRecord.setAuditor(offlineRepayWorkOrderBo.getAuditor());
        }
        if (StringUtils.isNotEmpty(offlineRepayWorkOrderBo.getRejectReason())) {
            updateRecord.setRejectReason(offlineRepayWorkOrderBo.getRejectReason());
        }
        if (!Objects.isNull(offlineRepayWorkOrderBo.getStatus())) {
            updateRecord.setStatus(offlineRepayWorkOrderBo.getStatus().name());
        }

        if (offlineRepayWorkOrderBo.getAuditDate() != null) {
            updateRecord.setAuditDate(offlineRepayWorkOrderBo.getAuditDate());
        }
    }

    public void updateStatusByWorkOrderNo(String workOrderNo, WorkOrderStatusEnum orderStatus) {
        OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setStatus(orderStatus.name());
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo);

        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    public void updateStatusAndBalanceDateByWorkOrderNo(String workOrderNo, WorkOrderStatusEnum orderStatus) {
        OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setBalanceDate(new Date());
        updateRecord.setStatus(orderStatus.toString());

        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo);

        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    public OfflineRepayWorkOrderWithBLOBs queryRecord(String workOrderNo, String status) {
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        OfflineRepayWorkOrderExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(workOrderNo);
        if (StringUtils.isNotBlank(status)) {
            criteria.andStatusEqualTo(status);
        }

        List<OfflineRepayWorkOrderWithBLOBs> offlineRepayWorkOrderWithBLOBs = offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(offlineRepayWorkOrderWithBLOBs)) {
            return offlineRepayWorkOrderWithBLOBs.get(0);
        }
        return null;
    }

    public int updateStatus(String workOrderNo, Set<String> sourceStatus1, String targetStatus) {
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusIn(new ArrayList<>(sourceStatus1));
        final OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setStatus(targetStatus);
        updateRecord.setRejectReason("过期工单关闭");
        return offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    public void updateTaskNoByWorkOrderNo(String taskNo, WorkOrderStatusEnum workOrderStatusEnum, String workOrderNo) {
        final OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        final OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setTaskNo(taskNo);
        updateRecord.setStatus(workOrderStatusEnum.name());
        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, example);
    }

    public List<OfflineRepayWorkOrderWithBLOBs> getOfflineRepayWorkOrderWithBLOBsByTaskNo(String taskNo) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        workOrderExample.createCriteria().andTaskNoEqualTo(taskNo);
        return offlineRepayWorkOrderMapper.selectByExampleWithBLOBs(workOrderExample);
    }

    public void updateAuditorByWorkOrderNo(String workOrderNo, String name) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        workOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        final OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setAuditor(name);
        updateRecord.setAuditDate(new Date());
        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, workOrderExample);
    }

    public void updateWorkOrderNo(String workOrderNo, String name) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        workOrderExample.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        final OfflineRepayWorkOrderWithBLOBs updateRecord = new OfflineRepayWorkOrderWithBLOBs();
        updateRecord.setAuditor(name);
        updateRecord.setAuditDate(new Date());
        updateRecord.setWorkOrderNo(workOrderNo);
        offlineRepayWorkOrderMapper.updateByExampleSelective(updateRecord, workOrderExample);
    }

    /**
     * submitTradeNo不为空表明是调用了TradeOrder的新逻辑.
     */
    public boolean isCallREWorkOrder(OfflineRepayWorkOrderWithBLOBs workOrder){
        OfflineRepayWorkOrderExtendBo extendBo = JSON.parseObject(workOrder.getExtend(), OfflineRepayWorkOrderExtendBo.class);
        return extendBo != null && StringUtils.isNotBlank(extendBo.getSubmitTradeNo());
    }

    //是否是走re并且提前结清
    public boolean isCallReAndEarlyRepay(OfflineRepayWorkOrderWithBLOBs workOrder) {
        OfflineRepayWorkOrderExtendBo extendBo = JSON.parseObject(workOrder.getExtend(), OfflineRepayWorkOrderExtendBo.class);
        log.info("线下还款工单扩展字段的内容：{},工单号：{}", workOrder.getExtend(), workOrder.getWorkOrderNo());
        if (extendBo != null && StringUtils.isNotBlank(extendBo.getSubmitTradeNo()) && extendBo.getIsEarlyRepay() == Boolean.TRUE) {
            return true;
        }
        return false;
    }

    public List<OfflineRepayWorkOrder> selectWorkOrderByDateTime(LocalDateTime beginTime, LocalDateTime endTime, String[] workOrderStatus) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        OfflineRepayWorkOrderExample.Criteria criteria = workOrderExample.createCriteria();
        if (workOrderStatus == null || workOrderStatus.length == 0) {
            criteria.andStatusIn(Arrays.asList(WorkOrderStatusEnum.FINISHED.name(), WorkOrderStatusEnum.EXCEPTION.name()));
        } else {
            criteria.andStatusIn(Arrays.asList(workOrderStatus));
        }
        criteria.andUpdatedAtBetween(DateTransUtil.localDateTimeToDate(beginTime), DateTransUtil.localDateTimeToDate(endTime));
        return offlineRepayWorkOrderMapper.selectByExample(workOrderExample);
    }

    public void updateExtend(String workOrderNo,String extend) {
        OfflineRepayWorkOrderWithBLOBs dbWorkOrder = offlineRepayWorkOrderMapper.selectByWorkOrderNo(workOrderNo);
        dbWorkOrder.setExtend(extend);
        offlineRepayWorkOrderMapper.updateByPrimaryKeyWithBLOBs(dbWorkOrder);
    }

    public List<OfflineRepayWorkOrder> selectWorkOrderByCustomer(String customer, List<String> workOrderStatus) {
        final OfflineRepayWorkOrderExample workOrderExample = new OfflineRepayWorkOrderExample();
        OfflineRepayWorkOrderExample.Criteria criteria = workOrderExample.createCriteria();
        criteria.andStatusIn(workOrderStatus);
        criteria.andCustomerNoEqualTo(customer);
        return offlineRepayWorkOrderMapper.selectByExample(workOrderExample);
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void updateTransferInformation(Integer id, String transferInformation){
        OfflineRepayWorkOrderWithBLOBs dbWorkOrder = new OfflineRepayWorkOrderWithBLOBs();
        dbWorkOrder.setId(id);
        dbWorkOrder.setTransferInformation(transferInformation);
        int flag = offlineRepayWorkOrderMapper.updateByPrimaryKeySelective(dbWorkOrder);
        Checker.checkAndThrowException(flag != 1, "更新工单transferInformation失败");
    }

    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void updateExtendById(Integer id, String extend){
        OfflineRepayWorkOrderWithBLOBs record = new OfflineRepayWorkOrderWithBLOBs();
        record.setId(id);
        record.setExtend(extend);
        int flag = offlineRepayWorkOrderMapper.updateByPrimaryKeySelective(record);
        Checker.checkAndThrowException(flag != 1, "更新工单extend失败");
    }

    public void updateStatus(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum){
        OfflineRepayWorkOrderWithBLOBs record = new OfflineRepayWorkOrderWithBLOBs();
        record.setStatus(workOrderStatusEnum.name());

        OfflineRepayWorkOrderExample example = new OfflineRepayWorkOrderExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        offlineRepayWorkOrderMapper.updateByExampleSelective(record, example);
    }

}
