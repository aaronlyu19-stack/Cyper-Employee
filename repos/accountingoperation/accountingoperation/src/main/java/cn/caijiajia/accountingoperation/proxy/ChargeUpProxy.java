package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.common.bo.ChargeOffDetailBo;
import cn.caijiajia.accountingoperation.common.bo.ChargeOffTransLogBo;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpWorkerOrderBo;
import cn.caijiajia.accountingoperation.common.bo.OverFlowPaymentBo;
import cn.caijiajia.accountingoperation.common.constants.ChargeUpUpdateStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.bo.EditChargeUpRecordReqBO;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.domain.ChargeUpInfoUpdatePending;
import cn.caijiajia.accountingoperation.domain.ChargeUpInfoUpdateWorkOrder;
import cn.caijiajia.accountingoperation.domain.OfflineRepayPlanDeductStatus;
import cn.caijiajia.accountingoperation.repository.ChargeUpInfoUpdatePendingRepo;
import cn.caijiajia.accountingoperation.repository.ChargeUpdateRepo;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffDetailService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeOffTransLogService;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpUpdateLogService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Date 2019/2/21
 * @Time 下午6:52
 * @Author LiLongsheng
 */
@Slf4j
@Repository
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class ChargeUpProxy {

    @Autowired
    private OverFlowPaymentService overFlowPaymentService;

    @Autowired
    private ChargeOffTransLogService chargeOffTransLogService;

    @Autowired
    private ChargeUpUpdateLogService chargeUpUpdateLogService;

    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;

    @Autowired
    private ChargeOffDetailService chargeOffDetailService;

    @Autowired
    private ChargeUpdateRepo chargeUpdateRepo;

    @Autowired
    private ChargeUpInfoUpdatePendingRepo chargeUpInfoUpdatePendingRepo;

    public void lockEditingStatus(String bankSerial) {
        overFlowPaymentService.lockEditingStatus(bankSerial);
        chargeUpUpdateLogService.savePreEdit(bankSerial);
    }

    public List<OfflineRepayPlanDeductStatus> selectPlanDeductRecords(String workOrderNo, String workOrderStatus) {
        return offlineRepayPlanDeductStatusService.selectRecordWith(workOrderNo, workOrderStatus);
    }

    public void updateChargeOff(List<OverFlowPaymentBo> overFlowPaymentBos, List<ChargeOffDetailBo> chargeOffDetailBos,
                                List<ChargeOffTransLogBo> chargeOffTransLogBos, List<String> allBankSerials, ChargeSubTypeEnum chargeSubTypeEnum) {
        overFlowPaymentBos.forEach(v -> overFlowPaymentService.updateRecord(v, chargeSubTypeEnum));
        chargeOffDetailBos.forEach(v -> chargeOffDetailService.insertRecord(v));
        chargeOffTransLogBos.forEach(v -> chargeOffTransLogService.insertRecord(v));
        if (CollectionUtils.isNotEmpty(allBankSerials)) {
            allBankSerials.forEach(v-> overFlowPaymentService.updateStatus(v, ChargeUpStatusEnum.CHARGE_UP_DOING.name(), ChargeUpStatusEnum.CHARGING_UP.name()));
        }
    }

    public void fixRecord(List<ChargeOffDetailBo> chargeOffDetailBos, List<OverFlowPaymentBo> overFlowPaymentBos,
                          List<ChargeOffTransLogBo> chargeOffTransLogBos, ChargeSubTypeEnum chargeSubTypeEnum) {
        List<String> workNos = chargeOffDetailBos.stream().map(ChargeOffDetailBo::getWorkNo).collect(Collectors.toList());
        chargeOffDetailService.deleteWithWorkNo(workNos);
        chargeOffTransLogService.deleteWithWorkNo(workNos);

        overFlowPaymentBos.forEach(v -> overFlowPaymentService.updateRecord(v, chargeSubTypeEnum));
        chargeOffDetailBos.forEach(v -> chargeOffDetailService.insertRecord(v));
        chargeOffTransLogBos.forEach(v -> chargeOffTransLogService.insertRecord(v));

    }

    /**【
     * 保存工单
     * @param editChargeUpRecordBo editChargeUpRecordBo
     * @param editChargeUpRecordReqBO editChargeUpRecordReq
     */
    public void saveWorkOrder(EditChargeUpWorkerOrderBo editChargeUpRecordBo, EditChargeUpRecordReqBO editChargeUpRecordReqBO) {
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = getChargeUpInfoUpdateWorkOrder(editChargeUpRecordBo);
        ChargeUpInfoUpdatePending chargeUpInfoUpdatePending = getChargeUpInfoUpdatePending(editChargeUpRecordBo, editChargeUpRecordReqBO);
        chargeUpdateRepo.save(chargeUpInfoUpdateWorkOrder);
        chargeUpInfoUpdatePendingRepo.save(chargeUpInfoUpdatePending);
    }

    private ChargeUpInfoUpdatePending getChargeUpInfoUpdatePending(EditChargeUpWorkerOrderBo editChargeUpRecordBo, EditChargeUpRecordReqBO editChargeUpRecordReqBO) {
        ChargeUpInfoUpdatePending chargeUpInfoUpdatePending = new ChargeUpInfoUpdatePending();
        chargeUpInfoUpdatePending.setBankSerial(editChargeUpRecordBo.getBankSerial());
        chargeUpInfoUpdatePending.setTransAmount(editChargeUpRecordBo.getTransAmount());
        chargeUpInfoUpdatePending.setAbstr(editChargeUpRecordBo.getAbstr());
        chargeUpInfoUpdatePending.setPaymentName(editChargeUpRecordBo.getPaymentName());
        chargeUpInfoUpdatePending.setPaymentAccount(editChargeUpRecordBo.getPaymentAccount());
        chargeUpInfoUpdatePending.setChannel(editChargeUpRecordBo.getRepayChannel());
        chargeUpInfoUpdatePending.setStatus(ChargeUpUpdateStatusEnum.INIT.name());
        chargeUpInfoUpdatePending.setChargeUpDate(DateUtil.conver2Date(editChargeUpRecordBo.getChargeUpDate()));
        chargeUpInfoUpdatePending.setWorkNo(editChargeUpRecordBo.getWorkOrderNo());
        chargeUpInfoUpdatePending.setOverFlowAmount(editChargeUpRecordBo.getOverflowAmount());
        chargeUpInfoUpdatePending.setNewMatchRemarkType(editChargeUpRecordBo.getNewMatchRemarkType());
        chargeUpInfoUpdatePending.setNewMatchRemark(editChargeUpRecordBo.getNewMatchRemark());
        chargeUpInfoUpdatePending.setMatchRemark(editChargeUpRecordBo.getMatchRemark());
        chargeUpInfoUpdatePending.setNewRepayUid(editChargeUpRecordBo.getNewRepayUid());
        chargeUpInfoUpdatePending.setRepayUid(editChargeUpRecordBo.getRepayUid());
        chargeUpInfoUpdatePending.setRequest(JSON.toJSONString(editChargeUpRecordReqBO));
        return chargeUpInfoUpdatePending;
    }

    private static ChargeUpInfoUpdateWorkOrder getChargeUpInfoUpdateWorkOrder(EditChargeUpWorkerOrderBo editChargeUpRecordBo) {
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = new ChargeUpInfoUpdateWorkOrder();
        chargeUpInfoUpdateWorkOrder.setWorkOrderNo(editChargeUpRecordBo.getWorkOrderNo());
        chargeUpInfoUpdateWorkOrder.setTaskNo(editChargeUpRecordBo.getTaskNo());
        chargeUpInfoUpdateWorkOrder.setUpdateCount(1);
        chargeUpInfoUpdateWorkOrder.setRequestScene(editChargeUpRecordBo.getRequestSceneEnum().name());
        chargeUpInfoUpdateWorkOrder.setStatus(WorkOrderStatusEnum.APPROVING.name());
        chargeUpInfoUpdateWorkOrder.setOperator(editChargeUpRecordBo.getOperator());
        chargeUpInfoUpdateWorkOrder.setOperateDate(new Date());
        chargeUpInfoUpdateWorkOrder.setPathList(JSON.toJSONString(editChargeUpRecordBo.getAttachmentNos()));
        return chargeUpInfoUpdateWorkOrder;
    }

    /**
     * 查询工单
     * @param workOrderNo workOrderNo
     * @return ChargeUpInfoUpdateWorkOrder
     */
    public ChargeUpInfoUpdateWorkOrder queryWorkOrderByWorkOrderNo(String workOrderNo) {
        return chargeUpdateRepo.findOneByWorkOrderNo(workOrderNo);
    }

    /**
     * 查询工单详情
     * @param workOrderNo workOrderNo
     * @return list
     */
    public List<ChargeUpInfoUpdatePending> findAllByWorkOrderNo(String workOrderNo) {
        return chargeUpInfoUpdatePendingRepo.findAllByWorkOrderNo(workOrderNo);
    }

    /**
     * 查询工单更新记录
     * @param bankSerial bankSerial
     * @param status status
     * @return long
     */
    public long findUpdateCount(String bankSerial, String status) {
        return chargeUpInfoUpdatePendingRepo.findUpdateCount(bankSerial, status);
    }

    /**
     * 查询工单更新记录
     * @param workOrderNo workOrderNo
     * @param bankSerial bankSerial
     * @param status status
     * @return ChargeUpInfoUpdatePending
     */
    public ChargeUpInfoUpdatePending findByWorkOrderNoAndBankSerial(String workOrderNo, String bankSerial, String status) {
        return chargeUpInfoUpdatePendingRepo.findByWorkOrderNoAndBankSerial(workOrderNo, bankSerial, status);
    }

    /**
     * 更新工单状态
     * @param workOrderNo workOrderNo
     * @param workOrderStatusEnum workOrderStatusEnum
     * @param message message
     */
    public void updateChargeUpUpdateWorkOrder(String workOrderNo, String workOrderStatusEnum, String message) {
        chargeUpdateRepo.updateStatus(workOrderNo, workOrderStatusEnum, message);
    }

    /**
     * 更新工单信息
     * @param workOrderNo workOrderNo
     * @param taskNo taskNo
     */
    public void updateChargeUpUpdateWorkOrderInfo(String workOrderNo, String taskNo) {
        ChargeUpInfoUpdateWorkOrder chargeUpInfoUpdateWorkOrder = new ChargeUpInfoUpdateWorkOrder();
        chargeUpInfoUpdateWorkOrder.setTaskNo(taskNo);
        chargeUpdateRepo.updateChargeUpUpdateWorkOrderInfo(workOrderNo, chargeUpInfoUpdateWorkOrder);
    }

    /**
     * 更新工单详情
     * @param workOrderNo workOrderNo
     * @param bankSerial bankSerial
     * @param status status
     * @param message message
     */
    public void updateChargeUpInfoUpdatePending(String workOrderNo, String bankSerial, String status, String message) {
        chargeUpInfoUpdatePendingRepo.updateStatus(workOrderNo, bankSerial, status, message);
    }

}
