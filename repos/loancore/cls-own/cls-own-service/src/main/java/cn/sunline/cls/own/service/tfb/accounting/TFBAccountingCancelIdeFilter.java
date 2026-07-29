package cn.sunline.cls.own.service.tfb.accounting;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelReq;
import cn.sunline.cls.own.service.api.tfb.proto.AccountingCancelResp;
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
 * 账务申请解锁 幂等处理
 *
 * @author wangtaotao
 */
public class TFBAccountingCancelIdeFilter extends AbstractProcessFilter<ClsTxnContext<AccountingCancelReq, AccountingCancelResp>> {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderInquirer orderInquirer;

    @Override
    public ExecuteStatus process(ClsTxnContext<AccountingCancelReq, AccountingCancelResp> context) {
        final AccountingCancelReq reqInfo = context.getReqInfo();
        final AccountingCancelResp respInfo = context.getRespInfo();
        // 流水号幂等校验
        final String bizSerial = reqInfo.getBizSerial();
        List<ClsOrder> clsOrderList = orderInquirer.findOrderByOrigOrderIdList(bizSerial);
        if (CollectionUtils.isEmpty(clsOrderList)) {
            RespCode.E_001.exception("账务锁单记录不存在,锁流水号:" + bizSerial);
        }
        final List<ClsOrder> orders = clsOrderList.stream().filter(order -> OrderType.ACCOUNTING_LOCK.equals(order.getOrderType()) && OrderStatus.J.equals(order.getOrderStatus())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orders)) {
            logger.info("流水号:{},账务锁单幂等,业务流水号已解锁,不做重复解锁", bizSerial);
            respInfo.setRespCode(RespCode.S_000.name());
            respInfo.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
            return ExecuteStatus.STOP;
        }
        context.setOrderList(orders);
        return ExecuteStatus.CONTINUE;
    }

}

