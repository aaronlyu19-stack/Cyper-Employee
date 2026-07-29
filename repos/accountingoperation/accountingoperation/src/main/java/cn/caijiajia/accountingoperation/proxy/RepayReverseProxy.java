package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.common.bo.workorder.RepayReverseBo;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.service.repayreverse.WorkOrderRepayReverseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * date 2019/7/23
 * time 下午5:48
 *
 * @author lilongsheng
 */
@Slf4j
@Repository
@Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
public class RepayReverseProxy {

    @Autowired
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByWorkOrderNo(String workOrderNo) {

        return workOrderRepayReverseRepository.selectRecordByWorkOrderNo(workOrderNo);
    }

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByAccountTradeId(Long accountTradeId) {
        return workOrderRepayReverseRepository.selectRecordByAccountTradeId(accountTradeId);
    }

    public void updateRecordByWorkOrderNo(RepayReverseBo repayReverseBo) {

        workOrderRepayReverseRepository.updateAuditorByWorkOrderNo(repayReverseBo);

    }

    public void expireWorkOrder(RepayReverseBo repayReverseBo) {
        workOrderRepayReverseRepository.updateAuditorByWorkOrderNo(repayReverseBo);

    }

    public void rejectWorkOrder(RepayReverseBo repayReverseBo) {
        workOrderRepayReverseRepository.updateAuditorByWorkOrderNo(repayReverseBo);

    }

    public void successWorkOrder(RepayReverseBo repayReverseBo) {
        workOrderRepayReverseRepository.updateAuditorByWorkOrderNo(repayReverseBo);

    }

    public int countByStatus(Long accountTradeId, List<String> notFinishedStatus) {
        return workOrderRepayReverseRepository.countByStatus(accountTradeId, notFinishedStatus);

    }

    public List<WorkOrderRepayReverseWithBLOBs> selectRecordByRepayReverseBo(RepayReverseBo repayReverseBo) {
        return workOrderRepayReverseRepository.selectRecordByRepayReverseBo(repayReverseBo);
    }

}
