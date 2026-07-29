package cn.caijiajia.accountingoperation.service.recreate;

import cn.caijiajia.accountingoperation.bo.recreate.RecreateOrderSnapshotExtBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadBo;
import cn.caijiajia.accountingoperation.bo.recreate.RecreateUploadOrderBo;
import cn.caijiajia.accountingoperation.common.constants.RecreateOrderSnapshotStatus;
import cn.caijiajia.accountingoperation.common.constants.RecreateOrderStatus;
import cn.caijiajia.accountingoperation.common.constants.RecreateRecordStatus;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadItemResp;
import cn.caijiajia.accountingoperation.constant.PipelineTaskEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.*;
import cn.caijiajia.accountingoperation.service.recreate.pipeline.DockingResetStatusProcess;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */
@Service
public class RecreateMapperProxy {
    @Autowired
    private RecreateOrderMapper orderMapper;
    @Autowired
    private RecreateUploadRecordMapper recordMapper;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RecreateTicketMapper ticketMapper;
    @Autowired
    private RecreateOrderSnapshotMapper snapshotMapper;
    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;
    @Autowired
    private DockingResetStatusProcess dockingResetStatusProcess;
    @Autowired
    private RecreateOrderPlanSnapshotMapper planSnapshotMapper;

    @Autowired
    private RecreateCommonService recreateCommonService;

    @Autowired
    private RecreateOrderSnapshotRepository recreateOrderSnapshotRepository;

    @Autowired
    private LendEngineFunctionFeignClient lendEngineFunctionFeignClient;

    public RecreateTicket getByWorkOrderNo(String auditNo) {
        RecreateTicketExample example = new RecreateTicketExample();
        example.createCriteria().andAuditNoEqualTo(auditNo);
        List<RecreateTicket> refunds = ticketMapper.selectByExample(example);
        return CollectionUtils.isEmpty(refunds) ? null : refunds.get(0);
    }


    public RecreateOrder findRecreateOrder(String dockingOrder, String dockingBank, String dockingAsset) {
        RecreateOrderExample example = new RecreateOrderExample();
        example.createCriteria().andDockingOrderNoEqualTo(dockingOrder)
                .andDockingBankEqualTo(dockingBank)
                .andDockingAssetIdEqualTo(dockingAsset);
        List<RecreateOrder> recreateOrders = orderMapper.selectByExample(example);
        return CollectionUtils.isEmpty(recreateOrders) ? null : recreateOrders.get(0);
    }

    public void saveRecord(RecreateUploadBo uploadBo) {
        RecreateUploadRecord record = modelMapper.map(uploadBo, RecreateUploadRecord.class);
        record.setMessage(uploadBo.getErrorMsg());
        record.setStatus(RecreateRecordStatus.SUCCESS.name());
        if (StringUtils.isNotBlank(record.getMessage())) {
            record.setStatus(RecreateRecordStatus.ERROR.name());
        }
        record.setExtData(JSON.toJSONString(uploadBo.getUploadOrderBo()));
        recordMapper.insertSelective(record);
    }

    public List<RecreateUploadRecord> queryRecordsByStatus(String batchNo, String status) {
        RecreateUploadRecordExample example = new RecreateUploadRecordExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andStatusEqualTo(status);
        return recordMapper.selectByExampleWithBLOBs(example);
    }

    public List<RecreateUploadRecord> queryRecords(String batchNo) {
        RecreateUploadRecordExample example = new RecreateUploadRecordExample();
        example.createCriteria().andBatchNoEqualTo(batchNo);
        return recordMapper.selectByExampleWithBLOBs(example);
    }

    public RecreateUploadAndSaveFileResp queryUploadResult(String batchNo) {
        List<RecreateUploadRecord> records = queryRecords(batchNo);
        RecreateUploadAndSaveFileResp resp = new RecreateUploadAndSaveFileResp();
        resp.setBatchNo(batchNo);
        if (CollectionUtils.isNotEmpty(records)) {
            records.forEach(it -> {
                RecreateUploadItemResp itemResp = modelMapper.map(it, RecreateUploadItemResp.class);
                RecreateUploadOrderBo orderBo = JSON.parseObject(it.getExtData(), RecreateUploadOrderBo.class);
                if (orderBo != null) {
                    modelMapper.map(orderBo, itemResp);
                }
                if (it.getStatus().equalsIgnoreCase(RecreateRecordStatus.SUCCESS.name())) {
                    resp.addSuccess(itemResp);
                } else {
                    resp.addFail(itemResp);
                }
            });
        }
        return resp;
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public RecreateTicket saveTicket(List<RecreateUploadRecord> records, RecreateSubmitReq submitReq) {
        RecreateTicket ticket = saveTicket(submitReq);
        for (RecreateUploadRecord record : records) {
            RecreateUploadOrderBo orderBo = JSON.parseObject(record.getExtData(), RecreateUploadOrderBo.class);
            insertOrderUpdate(record);
            saveOrderSnapshot(record, ticket, orderBo);
        }
        return findByRecreateNo(ticket.getRecreateNo());
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void savePlanSnapshot(RecreateOrderSnapshot snapshot,
                                 List<BankStagePlanBo> stagePlanBos) {
        stagePlanBos.forEach(planBo -> {
            RecreateOrderPlanSnapshot planSnapshot = new RecreateOrderPlanSnapshot();
            planSnapshot.setOrderSnapshotPlanNo(UUID.randomUUID().toString());
            planSnapshot.setOrderSnapshotNo(snapshot.getOrderSnapshotNo());
            planSnapshot.setDockingOrderNo(snapshot.getDockingOrderNo());
            planSnapshot.setDockingPrinciple(planBo.getPrincipal());
            planSnapshot.setDockingInterest(planBo.getInterest());
            planSnapshot.setDockingStage(planBo.getStageNo());
            planSnapshot.setDockingTotal(planBo.getTotalAmount());
            planSnapshot.setDockingRepayDate(planBo.getRepayDate());
            planSnapshotMapper.insertSelective(planSnapshot);
        });
        recreateOrderSnapshotRepository.updateRecreateOrderSnapshotById(buildRecreateOrderSnapshot(snapshot.getId(), null, snapshot.getExtData()));

    }

    public void saveSnapshotStatus(RecreateOrderSnapshot snapshot,
                                   RecreateOrderSnapshotStatus status) {
        RecreateOrderSnapshot record = new RecreateOrderSnapshot();
        record.setId(snapshot.getId());
        record.setStatus(status.name());
        snapshotMapper.updateByPrimaryKeySelective(record);
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public boolean checkTicketFinish(RecreateTicket recreateTicket) {
        List<RecreateOrderSnapshot> recreateOrderSnapshot = getRecreateOrderSnapshot(recreateTicket.getRecreateNo());
        boolean allMatch = recreateOrderSnapshot.stream().allMatch(it -> RecreateOrderSnapshotStatus.SUCCESS.name().equals(it.getStatus()));
        if (allMatch) {
            RecreateTicket record = new RecreateTicket();
            record.setId(recreateTicket.getId());
            record.setStatus(WorkOrderStatusEnum.FINISHED.name());
            ticketMapper.updateByPrimaryKeySelective(record);

            recreateOrderSnapshot.forEach(it->{
                updateRecreateOrder(it,RecreateOrderStatus.SUCCESS);
            });
            return true;
        }
        return false;
    }

    public RecreateTicket findByRecreateNo(String recreateNo) {
        RecreateTicketExample example = new RecreateTicketExample();
        example.createCriteria().andRecreateNoEqualTo(recreateNo);
        List<RecreateTicket> recreateTickets = ticketMapper.selectByExample(example);
        return CollectionUtils.isNotEmpty(recreateTickets) ? recreateTickets.get(0) : null;
    }

    public void updateAudit(RecreateTicket ticket, String auditNo) {
        RecreateTicket record = new RecreateTicket();
        record.setId(ticket.getId());
        record.setAuditNo(auditNo);
        int rows = ticketMapper.updateByPrimaryKeySelective(record);
        Checker.checkArgument(rows > 0, "订单工单失败");
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void updateFailRecord(RecreateTicket ticket, String operator, String rejectReason, WorkOrderStatusEnum workOrderStatusEnum) {
        handleAudit(ticket, operator, rejectReason, workOrderStatusEnum);
        List<RecreateOrderSnapshot> snapshots = getRecreateOrderSnapshot(ticket.getRecreateNo());
        for (RecreateOrderSnapshot snapshot : snapshots) {
            updateRecreateOrder(snapshot,RecreateOrderStatus.FAILURE);
        }
    }

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void updateApproveRecord(RecreateTicket ticket, String operator, String reason, WorkOrderStatusEnum workOrderStatusEnum) {
        handleAudit(ticket, operator, reason, workOrderStatusEnum);
        List<RecreateOrderSnapshot> recreateOrderSnapshot = getRecreateOrderSnapshot(ticket.getRecreateNo());
        recreateOrderSnapshot.forEach(it -> {
            pipelineTaskFactory.newPipelineTask(it.getOrderSnapshotNo(),
                    PipelineTaskEnum.RECREATE_WORK_ORDER.toString(), dockingResetStatusProcess, it.getOrderSnapshotNo());
        });
    }

    private void handleAudit(RecreateTicket ticket, String operator, String reason, WorkOrderStatusEnum workOrderStatusEnum) {
        RecreateTicket record = new RecreateTicket();
        record.setId(ticket.getId());
        record.setStatus(workOrderStatusEnum.name());
        record.setAuditBy(operator);
        record.setAuditComment(reason);
        record.setAuditTime(new Date());
        int rows = ticketMapper.updateByPrimaryKeySelective(record);
        Checker.checkArgument(rows > 0, "订单工单失败");
    }

    public void updateRecreateOrder(RecreateOrderSnapshot snapshot,RecreateOrderStatus status) {
        RecreateOrder record = new RecreateOrder();
        record.setStatus(status.name());

        RecreateOrderExample example = new RecreateOrderExample();
        example.createCriteria().andStatusEqualTo(RecreateOrderStatus.PROCESSING.name())
                .andDockingOrderNoEqualTo(snapshot.getDockingOrderNo())
                .andDockingBankEqualTo(snapshot.getDockingBank())
                .andDockingAssetIdEqualTo(snapshot.getDockingAssetId());
        int rows = orderMapper.updateByExampleSelective(record, example);
        Checker.checkArgument(rows > 0, "回滚订单状态失败");

    }

    public List<RecreateOrderSnapshot> getRecreateOrderSnapshot(String recreateNo) {
        RecreateOrderSnapshotExample snapshotExample = new RecreateOrderSnapshotExample();
        snapshotExample.createCriteria().andRecreateNoEqualTo(recreateNo);
        return snapshotMapper.selectByExample(snapshotExample);
    }

    public RecreateOrderSnapshot findBySnapshotNo(String snapshotNo) {
        RecreateOrderSnapshotExample snapshotExample = new RecreateOrderSnapshotExample();
        snapshotExample.createCriteria().andOrderSnapshotNoEqualTo(snapshotNo);
        List<RecreateOrderSnapshot> snapshots = snapshotMapper.selectByExample(snapshotExample);
        return CollectionUtils.isNotEmpty(snapshots) ? snapshots.get(0) : null;
    }

    private RecreateTicket saveTicket(RecreateSubmitReq submitReq) {
        RecreateTicket ticket = new RecreateTicket();
        ticket.setAssetId(submitReq.getAssetId());
        ticket.setRecreateNo(UUID.randomUUID().toString());
        ticket.setStatus(WorkOrderStatusEnum.PENDING.name());
        ticket.setSubmitBy(submitReq.getSubmitBy());
        ticket.setSubmitComment(submitReq.getSubmitComment());
        ticket.setSubmitTime(new Date());
        ticketMapper.insertSelective(ticket);
        return ticket;
    }

    private void saveOrderSnapshot(RecreateUploadRecord record, RecreateTicket ticket, RecreateUploadOrderBo orderBo) {
        RecreateOrderSnapshot snapshot = modelMapper.map(record, RecreateOrderSnapshot.class);
        //有字段重新设置
        snapshot.setRecreateNo(ticket.getRecreateNo());
        snapshot.setOrderSnapshotNo(UUID.randomUUID().toString());
        snapshot.setLoanOrderNo(record.getDockingOrderNo());
        snapshot.setLendStatus(orderBo.getLendStatus());
        snapshot.setStatus(RecreateOrderSnapshotStatus.PROCESSING.name());
        modelMapper.map(orderBo, snapshot);
        snapshot.setExtData(JSONObject.toJSONString(buildRecreateOrderSnapshotExtBo(orderBo, snapshot.getExtData())));

        //获取新的订单号
        String orderNo = lendEngineFunctionFeignClient.generateOrderNo(snapshot.getBusinessType());
        Checker.checkArgument(StringUtils.isNotBlank(orderNo),"生成订单号失败："+snapshot.getUid()+"，"+snapshot.getBusinessType());
        snapshot.setLoanNewOrderNo(orderNo);

        snapshotMapper.insertSelective(snapshot);

    }

    private RecreateOrderSnapshotExtBo buildRecreateOrderSnapshotExtBo(RecreateUploadOrderBo orderBo, String extData){
        RecreateOrderSnapshotExtBo snapshotExtBo = recreateCommonService.getRecreateOrderSnapshotExtBo(extData);
        snapshotExtBo.setLoanOrderCreatedAt(orderBo.getLoanOrderCreatedAt());
        snapshotExtBo.setProduct(orderBo.getProduct());
        snapshotExtBo.setChannel(orderBo.getChannel());
        snapshotExtBo.setCoupon(orderBo.getCoupon());
        return snapshotExtBo;
    }

    private void insertOrderUpdate(RecreateUploadRecord record) {
        RecreateOrder recreateOrder = findRecreateOrder(record.getDockingOrderNo(), record.getDockingBank(), record.getDockingAssetId());
        if (recreateOrder == null) {
            recreateOrder = new RecreateOrder();
            recreateOrder.setDockingOrderNo(record.getDockingOrderNo());
            recreateOrder.setDockingBank(record.getDockingBank());
            recreateOrder.setDockingAssetId(record.getDockingAssetId());
            recreateOrder.setStatus(RecreateOrderStatus.PROCESSING.name());
            orderMapper.insertSelective(recreateOrder);
            return;
        } else {
            RecreateOrderExample example = new RecreateOrderExample();
            example.createCriteria().andIdEqualTo(recreateOrder.getId())
                    .andStatusEqualTo(RecreateOrderStatus.FAILURE.name());
            RecreateOrder updateRecord = new RecreateOrder();
            updateRecord.setStatus(RecreateOrderStatus.PROCESSING.name());
            int rows = orderMapper.updateByExampleSelective(updateRecord, example);
            Checker.checkArgument(rows > 0, "订单已被处理或处理中");
        }
    }

    private RecreateOrderSnapshot buildRecreateOrderSnapshot(Long id, String loanNewOrderNo, String extData){
        RecreateOrderSnapshot orderSnapshot = new RecreateOrderSnapshot();
        orderSnapshot.setId(id);
        if(StringUtils.isNotBlank(loanNewOrderNo)){
            orderSnapshot.setLoanNewOrderNo(loanNewOrderNo);
        }
        if(StringUtils.isNotBlank(extData)){
            orderSnapshot.setExtData(extData);
        }
        return orderSnapshot;
    }



    /**
     * 查询指定状态的订单快照
     * @param recreateOrderSnapshotStatuses 状态
     * @param updateAt   更新时间
     * @return 订单快照
     */
    public List<RecreateOrderSnapshot> queryReOrderByStatusAndUpdateAt(List<RecreateOrderSnapshotStatus> recreateOrderSnapshotStatuses, Date updateAt) {
        RecreateOrderSnapshotExample snapshotExample = new RecreateOrderSnapshotExample();
        snapshotExample.createCriteria().andStatusIn(recreateOrderSnapshotStatuses.stream().map(Enum::name).collect(Collectors.toList()))
                .andUpdatedAtGreaterThan(updateAt);
        return snapshotMapper.selectByExample(snapshotExample);
    }
}
