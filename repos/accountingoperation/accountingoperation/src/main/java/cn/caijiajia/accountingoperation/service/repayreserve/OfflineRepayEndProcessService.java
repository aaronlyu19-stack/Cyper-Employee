package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bizflow.OfflineRepayReserveContext;
import cn.caijiajia.accountingoperation.bo.offlinerepay.SelectedBo;
import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcess;
import cn.caijiajia.accountingoperation.domain.OfflineRepayReserveProcessExample;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.proxy.OfflineRepayProxy;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @description: 线下还款结束
 * @author: xiajiyun
 * @createDate: 2021-07-09 2:22 下午
 */
@Service
@Slf4j
public class OfflineRepayEndProcessService {

    private final static String EXCEPTION_MSG = "预约线下还款失败，预约单号 = %s";

    @Autowired
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;
    @Autowired
    private OfflineRepayProxy offlineRepayProxy;
    @Autowired
    private ReserveCommonService reserveCommonService;
    @Autowired
    private OfflineRepayReserveProcessMapper offlineRepayReserveProcessMapper;

    /**
     * 更新预约状态为失败，并释放挂帐流水的冻结金额
     *
     * @param processContext
     * @param context
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void process(ProcessContext<OfflineRepayReserveContext> processContext,
                        OfflineRepayReserveContext context) {
        OfflineRepayReserveProcess repayReserveProcess = context.getRepayReserveProcess();
        // 更新预约流程表终态
        OfflineRepayReserveProcess offlineRepayReserveProcess = new OfflineRepayReserveProcess();
        offlineRepayReserveProcess.setReserveStatus(ReserveStatusEnum.FAIL.name());

        OfflineRepayReserveProcessExample tagBatchExample = new OfflineRepayReserveProcessExample();
        tagBatchExample.createCriteria()
                .andIdEqualTo(context.getRepayReserveProcess().getId());
        int flag = offlineRepayReserveProcessMapper.updateByExampleSelective(offlineRepayReserveProcess, tagBatchExample);
        Checker.checkAndThrowException(flag != 1, "更新线下还款预约流程表失败");

        // 释放冻结金额
        List<SelectedBo> selectedBos = handleOfflineReserveRepayProcessService.updateOverFlowPaymentByFrozenAmount(repayReserveProcess);

        // 有冻结金额的流水，将状态再冻结
        handleOfflineReserveRepayProcessService.updateOverFlowPaymentByStatus(selectedBos, false);
    }


    /**
     * 线下还款工单状态置为失败
     *
     * @param reserveNo 预约单号
     */
    public void updateOfflineRepayWorkOrder(String reserveNo) {
        // 获取最新预约单信息
        OfflineRepayReserveProcess offlineRepayReserveProcess = reserveCommonService.getOfflineRepayReserveProcess(reserveNo);
        String offlineRepayWorkNo = offlineRepayReserveProcess.getOfflineRepayWorkNo();
        if (StringUtils.isNotBlank(offlineRepayWorkNo)) {
            // 线下还款工单状态置为失败
            String exceptionMsg = String.format(EXCEPTION_MSG, reserveNo);
            offlineRepayProxy.updateOfflineRepayWorkOrder(offlineRepayWorkNo, WorkOrderStatusEnum.FAIL, exceptionMsg);
            log.info("线下还款工单状态置为失败, workOrderNo = {}", reserveNo);
        }
    }


}
