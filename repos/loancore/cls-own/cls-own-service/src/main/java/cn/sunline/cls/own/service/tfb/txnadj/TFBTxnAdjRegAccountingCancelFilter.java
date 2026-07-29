package cn.sunline.cls.own.service.tfb.txnadj;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBTxnAdjRegResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;


/**
 * 调账 账务解锁
 *
 * @author wangtaotao
 */
public class TFBTxnAdjRegAccountingCancelFilter extends AbstractProcessFilter<ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp>> {

    @Autowired
    private OrderInquirer orderInquirer;
    @Autowired
    private OrderManager orderManager;
    @Autowired
    private TermManager termManager;

    @Override
    public ExecuteStatus process(ClsTxnContext<TFBTxnAdjRegReq, TFBTxnAdjRegResp> context) {
        final TFBTxnAdjRegReq reqInfo = context.getReqInfo();
        final String billNo = reqInfo.getBillNo();

        final List<ClsOrder> orderList = orderInquirer.findOrderList(Lists.newArrayList(billNo), OrderType.ACCOUNTING_LOCK, OrderStatus.J);
        if (CollectionUtils.isNotEmpty(orderList)) {
            for (ClsOrder order : orderList) {
                // 账务解锁
                orderManager.updateOrderCancel(order);
                // 出息出费
                termManager.suspensionFeeRevoke(order.getBillNo());
            }
        }

        return ExecuteStatus.CONTINUE;
    }

}
