package cn.sunline.cls.own.batch.deduct.s6000;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.exchange.pp.ReceiveReqItem;

/**
 * 批量代收支付报盘
 * 
 * @author pengjingbei
 */
public class P6001MakeDeductFile implements ItemProcessor<ClsOrder, ReceiveReqItem> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;

	@Override
	public ReceiveReqItem process(ClsOrder order) throws Exception {
		logger.debug("批量代收支付报盘");
		
		try{
			ReceiveReqItem item = new ReceiveReqItem();
			
			item.orderId = order.getOrderId();
			item.payOrgCd = order.getPayOrgCd();
			item.bankId = "";
			item.contrNo = order.getLoanAcctNo();
			item.txnAmt = order.getOrderAmt();
			item.txnDate = KC.date.format(order.getSetupDate(), "yyyyMMdd");
			
			order.setOrderStatus(OrderStatus.J);
			order.setSendTime(batchFacility.getSystemStatus().getBizDateTime());
			
			
			return item;
		}catch (Exception e) {
			logger.error("批量代收支付报盘作业异常, 订单号{}", order.getOrderId());
			throw e;
		}
	}
}
