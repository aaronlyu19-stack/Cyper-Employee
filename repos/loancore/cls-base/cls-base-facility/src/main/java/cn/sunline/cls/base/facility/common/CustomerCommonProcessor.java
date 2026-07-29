package cn.sunline.cls.base.facility.common;

import cn.sunline.rpc.common.txn.process.*;
import cn.sunline.rpc.common.txn.process.IProcessFilter.ExecuteStatus;

import java.util.List;

/**
 * <pre>
 * 自定义CommonProcessor,增加在事务执行前后的扩展
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/3
 */
public class CustomerCommonProcessor extends CommonProcessor {

    private CustomerProcessFilter customerProcessFilter;

    @Override
    public ExecuteStatus doProcessFiltersExecute(Context<ReqInfo, RespInfo> context, List<IProcessFilter<Context<ReqInfo, RespInfo>>> filters, boolean isReadOnly) {
        if (isReadOnly || customerProcessFilter == null) {
            return super.doProcessFiltersExecute(context, filters, isReadOnly);
        }
        try {
            customerProcessFilter.beforeProcess(context);
            return super.doProcessFiltersExecute(context, filters, isReadOnly);
        } finally {
            customerProcessFilter.afterProcess(context);
        }
    }

    public void setCustomerProcessFilter(CustomerProcessFilter customerProcessFilter) {
        this.customerProcessFilter = customerProcessFilter;
    }
}
