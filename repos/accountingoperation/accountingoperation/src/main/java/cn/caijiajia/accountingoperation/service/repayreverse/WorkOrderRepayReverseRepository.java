package cn.caijiajia.accountingoperation.service.repayreverse;

import cn.caijiajia.accountingoperation.common.bo.workorder.RepayReverseBo;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseExample;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.mapper.WorkOrderRepayReverseMapper;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * date 2019/7/23
 * time 下午8:03
 *
 * @author lilongsheng
 */
@Repository
public class WorkOrderRepayReverseRepository {
    @Autowired
    private WorkOrderRepayReverseMapper workOrderRepayReverseMapper;

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByWorkOrderNo(String workOrderNo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andWorkOrderNoEqualTo(workOrderNo);
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            return new ArrayList<>();
        }
        return workOrderRepayReverseWithBLOBs;
    }

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByAccountTradeId(Long accountTradeId) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andAccountTradeIdEqualTo(accountTradeId);
        List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isEmpty(workOrderRepayReverseWithBLOBs)) {
            return new ArrayList<>();
        }
        return workOrderRepayReverseWithBLOBs;
    }

    public void updateAuditorByWorkOrderNo(RepayReverseBo repayReverseBo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        WorkOrderRepayReverseExample.Criteria criteria = example.createCriteria().andWorkOrderNoEqualTo(repayReverseBo.getWorkOrderNo());
        if (StringUtils.isNotBlank(repayReverseBo.getIncomeSerial())) {
            criteria.andIncomeSerialEqualTo(repayReverseBo.getIncomeSerial());
        }
        if (StringUtils.isNotBlank(repayReverseBo.getStagePlanNo())) {
            criteria.andStagePlanNoEqualTo(repayReverseBo.getStagePlanNo());
        }

        WorkOrderRepayReverseWithBLOBs updateRecord = new WorkOrderRepayReverseWithBLOBs();
        if (StringUtils.isNotBlank(repayReverseBo.getAuditor())) {
            updateRecord.setAuditor(repayReverseBo.getAuditor());
        }
        if (!Objects.isNull(repayReverseBo.getDate())) {
            updateRecord.setAuditDate(repayReverseBo.getDate());
        }
        if (!Objects.isNull(repayReverseBo.getWorkOrderStatusEnum())) {
            updateRecord.setStatus(repayReverseBo.getWorkOrderStatusEnum().name());
        }
        if (StringUtils.isNotBlank(repayReverseBo.getRejectReason())) {
            updateRecord.setRejectReason(repayReverseBo.getRejectReason());
        }
        workOrderRepayReverseMapper.updateByExampleSelective(updateRecord, example);
    }

    public int countByStatus(Long accountTradeId, List<String> notFinishedStatus) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andStatusIn(notFinishedStatus).andAccountTradeIdEqualTo(accountTradeId);
        return workOrderRepayReverseMapper.countByExample(example);
    }

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByRepayReverseBo(RepayReverseBo repayReverseBo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        WorkOrderRepayReverseExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotBlank(repayReverseBo.getWorkOrderNo())) {
            criteria.andWorkOrderNoEqualTo(repayReverseBo.getWorkOrderNo());
        }
        if (StringUtils.isNotBlank(repayReverseBo.getStagePlanNo())) {
            criteria.andStagePlanNoEqualTo(repayReverseBo.getStagePlanNo());
        }
        if (StringUtils.isNotEmpty(repayReverseBo.getStageOrderNo())) {
            criteria.andStageOrderNoEqualTo(repayReverseBo.getStageOrderNo());
        }
        if (StringUtils.isNotBlank(repayReverseBo.getIncomeSerial())) {
            criteria.andIncomeSerialEqualTo(repayReverseBo.getIncomeSerial());
        }
        return workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 获取冲销完成和审核中的分期
     * @param incomeSerial
     * @return
     */
    public List<WorkOrderRepayReverseWithBLOBs> selectApprovingAndFinishedRepayReverseList(String incomeSerial) {
        List<String> notNeedShowStatus = Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name(),WorkOrderStatusEnum.SUCCESS.name(),
                                                            WorkOrderStatusEnum.APPROVING.name());
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andIncomeSerialEqualTo(incomeSerial)
                .andStatusIn(notNeedShowStatus)
                .andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode());
        return workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 获取冲销完成的分期
     * @param workOrderNo
     * @return
     */
    public List<WorkOrderRepayReverseWithBLOBs> selectFinishedRepayReverseList(String workOrderNo) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andStageOrderNoEqualTo(workOrderNo)
                .andStatusIn(Lists.newArrayList(WorkOrderStatusEnum.FINISHED.name()))
                .andTcCodeEqualTo(TradeTypeEnum.REPAYMENT.getTcCode());
        return workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
    }

    /**
     * 获取冲销工单
     * @param statuses   工单状态
     * @param updateAt  更新时间
     * @param workOrderType 工单类型
     * @return   冲销工单
     */
    public List<WorkOrderRepayReverseWithBLOBs> queryReverseByStatusAndUpdateAt(List<WorkOrderStatusEnum> statuses, Date updateAt, String workOrderType) {
        WorkOrderRepayReverseExample example = new WorkOrderRepayReverseExample();
        example.createCriteria().andStatusIn(statuses.stream().map(WorkOrderStatusEnum::name).distinct().collect(Collectors.toList()))
                .andWorkOrderTypeEqualTo(workOrderType)
                .andUpdatedAtGreaterThan(updateAt);
        return workOrderRepayReverseMapper.selectByExampleWithBLOBs(example);
    }
}
