package cn.sunline.cls.own.service.tnq.repay;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayPageQueryReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayPageQueryResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <pre>
 * 线下还款预约信息参数检查
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveRepayPageQueryCheckFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayPageQueryReq, OfflineReserveRepayPageQueryResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayPageQueryReq, OfflineReserveRepayPageQueryResp> context) {

        OfflineReserveRepayPageQueryReq req = context.getReqInfo();

        if (req.getPageNo() == null) {
            req.setPageNo(1);
        }
        if (req.getPageSize() == null) {
            req.setPageSize(100);
        }

        return ExecuteStatus.CONTINUE;
    }

}
