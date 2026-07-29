package cn.sunline.cls.own.service.tfb.accounting;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingApplyResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账务申请锁单 幂等处理
 *
 * @author wangtaotao
 */
public class TFBAccountingApplyIdeFilter extends AbstractProcessFilter<ClsTxnContext<AccountingApplyReq, AccountingApplyResp>> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderInquirer orderInquirer;
    @Autowired
    private OrderManager orderManager;

    @Override
    public ExecuteStatus process(ClsTxnContext<AccountingApplyReq, AccountingApplyResp> context) {
        final AccountingApplyReq reqInfo = context.getReqInfo();
        final AccountingApplyResp respInfo = context.getRespInfo();
        // 流水号幂等校验
        final String bizSerial = reqInfo.getBizSerial();
        List<ClsOrder> clsOrderList = orderInquirer.findOrderByOrigOrderIdList(bizSerial);
        if (CollectionUtils.isNotEmpty(clsOrderList)) {
            final boolean idempotent = clsOrderList.stream().anyMatch(clsOrder -> OrderType.ACCOUNTING_LOCK.equals(clsOrder.getOrderType()));
            if (idempotent) {
                logger.info("流水号:{},账务锁单幂等,业务流水号已存在库中,不做重复锁单", bizSerial);
                respInfo.setRespCode(RespCode.S_000.name());
                respInfo.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
                return ExecuteStatus.STOP;
            }
        }
        // 订单幂等
        final List<String> orderNoList = reqInfo.getOrderNoList();
        final List<ClsOrder> orderList = orderInquirer.findOrderList(orderNoList, OrderType.ACCOUNTING_LOCK, OrderStatus.J);
        if (CollectionUtils.isNotEmpty(orderList)) {
            final List<String> idempotentOrderNos = orderList.stream().map(ClsOrder::getBillNo).distinct().collect(Collectors.toList());
            final String idempotentOrderNo = idempotentOrderNos.toString();
            logger.info("订单号:{},账务锁单幂等,锁单记录已存在库中,不做重复锁单", idempotentOrderNo);
            orderNoList.removeAll(idempotentOrderNos);
            reqInfo.setOrderNoList(orderNoList);
        }
        // 在途校验
        List<String> journeyOrderList = orderManager.journeyOrder(orderNoList);
        if (CollectionUtils.isNotEmpty(journeyOrderList)) {
            final String journeyOrder = journeyOrderList.toString();
            RespCode.E_001.exception(String.format("流水号:%s,存在在途订单:%s", bizSerial, journeyOrder));
        }
        return ExecuteStatus.CONTINUE;
    }

}

