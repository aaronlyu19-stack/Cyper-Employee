package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrderWithBLOBs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * date 2019/5/9
 * time 下午2:57
 *
 * @author lilongsheng
 */
@Slf4j
@Service
public class AbortOfflineWorkService {

    @Autowired
    private OfflineRepayService offlineRepayService;

    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;

    @Autowired
    private LoanRpcService loanRpcService;

    public void abortOfflineWrok(String workOrderNos) {
        String[] splits = workOrderNos.split(",");
        List<String> workOrderNoList = new ArrayList<>(Arrays.asList(splits));
        for (String workOrderNo : workOrderNoList) {
            OfflineRepayWorkOrderWithBLOBs record = offlineRepayWorkOrderService.queryRecord(workOrderNo, null);
            if (Objects.isNull(record)) {
                log.warn("找不到对应工单信息，请核对工单号:{}", workOrderNo);
                loanRpcService.cancelRepayPlans(workOrderNo);
                continue;
            }
            if (StringUtils.isBlank(record.getTaskNo())) {
                offlineRepayService.onReceiveExpiredMessage(workOrderNo);
            } else {
                offlineRepayService.resetStatus(Constants.EXCEPTION_REJECT, null, WorkOrderStatusEnum.EXCEPTION, workOrderNo);
            }
        }

    }
}
