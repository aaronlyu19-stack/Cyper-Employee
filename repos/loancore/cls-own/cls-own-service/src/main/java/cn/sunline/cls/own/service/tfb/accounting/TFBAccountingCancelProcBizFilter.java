package cn.sunline.cls.own.service.tfb.accounting;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 账务申请解锁 业务处理
 *
 * @author wangtaotao
 */
public class TFBAccountingCancelProcBizFilter extends AbstractProcessFilter<ClsTxnContext<AccountingCancelReq, AccountingCancelResp>> {

    @Autowired
    private OrderManager orderManager;
    @Autowired
    private TermManager termManager;

    @Override
    public ExecuteStatus process(ClsTxnContext<AccountingCancelReq, AccountingCancelResp> context) {
        final AccountingCancelResp respInfo = context.getRespInfo();

        final List<ClsOrder> orderList = context.getOrderList();
        for (ClsOrder order : orderList) {
            if (OrderStatus.J.equals(order.getOrderStatus())) {
                // 账务解锁
                orderManager.updateOrderCancel(order);
                // 出息出费
                termManager.suspensionFeeRevoke(order.getBillNo());
            }
        }
        respInfo.setRespCode(RespCode.S_000.name());
        respInfo.setRespDesc(RespCode.S_000.getDesc() + "[账务解锁]");
        return ExecuteStatus.CONTINUE;
    }

}

