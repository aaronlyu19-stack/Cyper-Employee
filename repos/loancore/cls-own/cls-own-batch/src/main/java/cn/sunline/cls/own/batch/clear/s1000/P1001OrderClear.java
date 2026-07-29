package cn.sunline.cls.own.batch.clear.s1000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.param.enums.ClearStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.exchange.pp.OrderClearItem;

/**
 * 支付订单对账
 * 
 * @author yuyang
 */
public class P1001OrderClear implements ItemProcessor<LineItem<OrderClearItem>, ClsOrder> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private OrderInquirer orderInquirer;
	
	
	@Override
	public ClsOrder process(LineItem<OrderClearItem> line) throws Exception {
		try{
			OrderClearItem item = line.getLineObject();
			ClsOrder order = orderInquirer.findOrderByOrderId(item.orderId);
			// 默认成功
			boolean isContrast = true;
			String memo = "对账成功";
			
			try {
				Assert.notNull(order, "无效的订单号: " + item.orderId);
				
				if(RespCode.isSuccess(item.respCode)){
					Assert.isTrue(!(item.dealAmt.compareTo(order.getDealAmt()) != 0), "订单金额不匹配, 对账金额: " + item.dealAmt + ", 订单入账金额: " + order.getDealAmt());
				}else{
					Assert.isTrue(!(item.dealAmt.compareTo(order.getOrderAmt()) != 0), "订单金额不匹配, 对账金额: " + item.dealAmt + ", 订单生成金额: " + order.getOrderAmt());
				}
//                Assert.isTrue(KC.date.truncatedDateCompareTo(item.dealTime, order.getDealTime()) != 0, "订单时间不匹配, 对账时间: " + item.dealTime + ", 订单时间: " + order.getDealTime());
				Assert.isTrue(item.respCode.equals(order.getRespCode()), "返回码不匹配, 对账返回码: " + item.respCode + ", 订单返回码: " + order.getRespCode());
			} catch (Exception e) {
				logger.debug(e.getMessage());
				
				isContrast = false;
				memo = e.getMessage();
			}
			
			if (order != null) {
				order.setClearStatus(isContrast ? ClearStatus.S : ClearStatus.F);
				order.setClearDate(batchFacility.getBatchDate());
				order.setClearMemo(memo);
				logger.debug("# 对账结果:订单[{}],对账状态[{}],对账结果[{}]",order.getOrderId(),order.getClearStatus(),order.getClearMemo());
			}
			
			return order;
		} catch (Exception e) {
			logger.error("支付订单对账作业异常, 第{}行, 订单号{}", line.getLineNumber(), line.getLineObject().orderId);
			throw e;
		}
	}
}
