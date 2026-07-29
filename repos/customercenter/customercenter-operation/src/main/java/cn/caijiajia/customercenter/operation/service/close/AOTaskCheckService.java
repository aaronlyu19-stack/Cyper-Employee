package cn.caijiajia.customercenter.operation.service.close;

import cn.caijiajia.accountingoperation.common.req.WorkOrderQueryReq;
import cn.caijiajia.accountingoperation.common.resp.WorkOrderQueryResp;
import cn.caijiajia.accountingoperation.feignclient.WorkOrderManageFeignClient;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import de.danielbechler.util.Collections;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 功能描述：账务运营工单注销校验，需校验是否有未终态的运营工单
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
@Service
@Slf4j
public class AOTaskCheckService implements CloseCheckServiceInterface {

    @Resource
    private WorkOrderManageFeignClient workerOrderManageFeignClient;

    /**
     * 账务运营工单注销校验
     *
     * @param uid 用户uid
     * @return 注销校验结果
     */
    @Override
    public SystemCheckResult checkClose(String uid) {
        SystemCheckResult checkResult = SystemCheckResult.builder()
                .systemType(getSystemType())
                .build();
        try {
            WorkOrderQueryReq workOrderQueryReq = WorkOrderQueryReq.builder()
                    .uid(uid)
                    .build();
            //获取处理中工单，包括补偿退款、还款冲销、重建订单三种工单
            WorkOrderQueryResp workOrderQueryResp = workerOrderManageFeignClient.queryUnfinishWorkOrder(workOrderQueryReq);
            List<WorkOrderQueryResp.WorkOrderDetailVo> workOrderList = workOrderQueryResp.getWorkOrderDetailVoList();
            //若无处理中工单,则可注销
            if (Collections.isEmpty(workOrderList)) {
                checkResult.markAsPassed();
                return checkResult;
            }
            //若有处理中工单,则不可注销
            CloseCheckDetail detail = buildCloseCheckDetail(workOrderList);
            LogUtil.info("账务运营工单注销校验未通过", "checkClose", uid, detail);
            checkResult.markAsNotPassed(detail);
        } catch (Exception e) {
            LogUtil.warn("账务运营工单注销校验异常", "checkClose", e, uid);
            checkResult.markAsFailed(e);
        }
        return checkResult;
    }

    /**
     * 构建工单校验详情
     *
     * @param workOrderList 非终态工单列表
     * @return 系统枚举
     */
    private CloseCheckDetail buildCloseCheckDetail(List<WorkOrderQueryResp.WorkOrderDetailVo> workOrderList) {
        List<CloseCheckDetail.WorkOrder> workerOrders = workOrderList.stream()
                .map(workOrder -> CloseCheckDetail.WorkOrder.builder()
                        .workOrderNo(workOrder.getWorkOrderNo())
                        .workOrderType(workOrder.getWorkOrderType())
                        .build())
                .collect(Collectors.toList());
        return CloseCheckDetail.builder()
                .workerOrders(workerOrders)
                .build();
    }

    /**
     * 获取系统类型
     *
     * @return 系统枚举
     */
    @Override
    public InternalCheckSystemEnum getSystemType() {
        return InternalCheckSystemEnum.AO_TASK;
    }

}
