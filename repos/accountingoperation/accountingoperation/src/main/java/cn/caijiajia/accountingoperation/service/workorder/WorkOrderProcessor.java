package cn.caijiajia.accountingoperation.service.workorder;

import cn.caijiajia.accountingoperation.common.req.WorkOrderForm;

/**
 * Name: WorkOrderProcessor<br>
 * Date: 2018/5/8<br>
 * Time: 下午3:26<br>
 *
 * @author yaocheng
 */
public interface WorkOrderProcessor {

    void rejectWorkOrder(WorkOrderForm form);

    void approveWorkOrder(WorkOrderForm form);

}
