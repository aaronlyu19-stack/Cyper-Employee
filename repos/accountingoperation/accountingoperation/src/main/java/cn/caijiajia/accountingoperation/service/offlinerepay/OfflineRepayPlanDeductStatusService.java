package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayPlanDeductStatus;
import cn.caijiajia.accountingoperation.domain.OfflineRepayPlanDeductStatusExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayPlanDeductStatusMapper;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Date:2019/1/9
 * Time:上午9:34
 *
 * @author:lilongsheng
 */
@Slf4j
@Service
public class OfflineRepayPlanDeductStatusService {

    @Autowired
    private OfflineRepayPlanDeductStatusMapper offlineRepayPlanDeductStatusMapper;

    private static final String MSG_REPAY_SUCCESS = "正常入账";
    private static final String MSG_REPAY_FAILED = "冲账失败";

    public Integer getRepaymentTotal(String workOrderNo, ArrayList<String> workOrderStatus) {
        return offlineRepayPlanDeductStatusMapper.getRepaymentTotal(workOrderNo, workOrderStatus);
    }

    Map<String, String> getBalanceTotal(String workOrderNo, List<String> planNos, List<String> workOrderStatus) {
        return offlineRepayPlanDeductStatusMapper.getBalanceTotal(workOrderNo, planNos, workOrderStatus);
    }

    public void insertDeductPlanStatuses(final String workOrderNo, List<String> stagePlanNos) {
        List<OfflineRepayPlanDeductStatus> deductStatuses = getOfflineRepayPlanDeductStatuses(workOrderNo, stagePlanNos);
        offlineRepayPlanDeductStatusMapper.insertBatch(deductStatuses);
    }

    private List<OfflineRepayPlanDeductStatus> getOfflineRepayPlanDeductStatuses(String workOrderNo, List<String> stagePlanNos) {
        return stagePlanNos.stream().map(stagePlanNo -> {
            OfflineRepayPlanDeductStatus status = new OfflineRepayPlanDeductStatus();
            status.setWorkOrderNo(workOrderNo);
            status.setStagePlanNo(stagePlanNo);
            status.setStatus(WorkOrderStatusEnum.PENDING.toString());
            return status;
        }).collect(Collectors.toList());
    }

    int countByWorkOrderNo(String workOrderNo) {
        return offlineRepayPlanDeductStatusMapper.countByWorkOrderNo(workOrderNo);
    }

    void updateDeductStatusByWorkOrderNo(String workOrderNo, String status) {
        OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setStatus(status);
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    public void updateByWorkOrderNoAndPlanNo(String workOrderNo, String stagePlanNo, WorkOrderStatusEnum status, String exceptionMsg) {

        OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setWorkOrderNo(workOrderNo);
        updateRecord.setStagePlanNo(stagePlanNo);
        updateRecord.setStatus(status.toString());
        updateRecord.setExceptionMsg(exceptionMsg);

        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo)
                .andStagePlanNoEqualTo(stagePlanNo);
        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    public void updateDeductPlan(String workOrderNo, RepayDetailBo.RepayDetailPlan repayDetail) {
        String stagePlanNo = repayDetail.getStagePlanNo();

        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo)
                .andStagePlanNoEqualTo(stagePlanNo);

        OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();

        //
        Integer repayAmount = repayDetail.getRealRepayAmount();
        Integer repayPrinciple = repayDetail.getPrinciple();
        Integer repayFee = repayDetail.getFee();
        Integer repayLateFee = repayDetail.getLateFee();
        Integer repayInterest = repayDetail.getInterest();
        Integer repayAmcFee = repayDetail.getAmcFee();
        // 保费字段，目前无地方储存，先查出以后备用
        Integer repayWarrantyFee = 0;

        updateRecord.setStatus(WorkOrderStatusEnum.FINISHED.name());
        updateRecord.setExceptionMsg(MSG_REPAY_SUCCESS);
        updateRecord.setAmount(repayAmount);
        updateRecord.setPrincipal(repayPrinciple);
        updateRecord.setFee(repayFee);
        updateRecord.setLateFee(repayLateFee);
        updateRecord.setInterest(repayInterest);
        updateRecord.setAmcFee(repayAmcFee);

        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    /**
     * 部分还款时，未还款分期处理
     *
     * @param workOrderNo
     * @param stagePlanNos
     */
    public void updateDeductPlan(String workOrderNo, List<String> stagePlanNos){
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria()
                .andWorkOrderNoEqualTo(workOrderNo)
                .andStagePlanNoIn(stagePlanNos);

        OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setStatus(WorkOrderStatusEnum.FINISHED.name());
        updateRecord.setExceptionMsg("");
        updateRecord.setAmount(0);
        updateRecord.setPrincipal(0);
        updateRecord.setFee(0);
        updateRecord.setLateFee(0);
        updateRecord.setInterest(0);
        updateRecord.setAmcFee(0);
        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    int countByWorkOrderNoAndStatus(String workOrderNo, WorkOrderStatusEnum orderStatus) {
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        OfflineRepayPlanDeductStatusExample.Criteria criteria = example.createCriteria();
        criteria.andWorkOrderNoEqualTo(workOrderNo);
        if(orderStatus != null){
            criteria.andStatusEqualTo(orderStatus.toString());
        }
        return offlineRepayPlanDeductStatusMapper.countByExample(example);
    }

    public int updateStatus(String workOrderNo, Set<String> sourceStatus2, String targetStatus) {
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusIn(new ArrayList<>(sourceStatus2));
        final OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setStatus(targetStatus);
        return offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    public void updateWorkOrderNo(String taskNo, String workOrderNo) {
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        final OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setWorkOrderNo(taskNo);
        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(updateRecord, example);
    }

    public List<OfflineRepayPlanDeductStatus> selectRecordWith(String workOrderNo, String workOrderStatus) {
        final OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo).andStatusEqualTo(workOrderStatus);
        return offlineRepayPlanDeductStatusMapper.selectByExample(example);
    }

    public void initializationRecordByWorkOrderNo(String workOrderNo) {
        final OfflineRepayPlanDeductStatus updateRecord = new OfflineRepayPlanDeductStatus();
        updateRecord.setWorkOrderNo(workOrderNo);
        updateRecord.setStatus(WorkOrderStatusEnum.PENDING.toString());
        offlineRepayPlanDeductStatusMapper.initializationRecordByWorkOrderNo(updateRecord);
    }

    public void updateStatusExceptionMsg(String workOrderNo, WorkOrderStatusEnum workOrderStatusEnum, String exceptionStr){
        OfflineRepayPlanDeductStatus record = new OfflineRepayPlanDeductStatus();
        record.setStatus(workOrderStatusEnum.name());
        record.setExceptionMsg(exceptionStr);

        OfflineRepayPlanDeductStatusExample example = new OfflineRepayPlanDeductStatusExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        offlineRepayPlanDeductStatusMapper.updateByExampleSelective(record, example);
    }
}
