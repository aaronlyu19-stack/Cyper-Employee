package cn.sunline.cls.own.batch.deduct.s7000;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.Posting;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.yer.dictionary.exchange.pp.ReceiveRespItem;

/**
 * 批量代收支付回盘处理
 * 
 * @author yuyang
 */
public class P7101LoadDeductFile implements ItemProcessor<LineItem<ReceiveRespItem>, ClsOrder> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private OrderInquirer orderInquirer;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
	private Posting posting;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public ClsOrder process(LineItem<ReceiveRespItem> line) throws Exception {
		logger.debug("批量代收支付回盘处理");
		
		try{
			ReceiveRespItem item = line.getLineObject();
			
			// 回盘文件域校验
			checkReceiveRespItem(item);
			
			// 订单校验
			ClsOrder order = orderInquirer.findOrderByOrderId(item.orderId);
			if(order == null){
				logger.debug(item.toString());
				throw new ProcessException("未匹配到订单, 订单号{}", item.orderId.toString());
			}
			if(order.getOrderStatus()!=OrderStatus.J){
				throw new ProcessException("订单, 订单号{}", item.orderId.toString());
			}
			orderManager.updateResp(order, Indicator.N, RespCode.valueOf(item.respCode), item.dealAmt, item.dealTime, batchFacility.getSystemStatus().getBizDateTime());
			
			// 交易入账
			LoanInfo info = new LoanInfo();
			info.setProcessDate(batchFacility.getBatchDate());
			info.setBatch(false);
			info.setOrder(order);
			info.setLoan(loanInquirer.findLoanByBillNo(order.getBillNo()));
			ClsTxn txn = txnManager.saveTxn(order, info);
			posting.txnPosting(info, txn, null, null);//TODO 
			// 更新loan
			loanManager.statLoan(info);
			
			// TODO 短信通知 并返回
			
			return null;
		}catch (Exception e) {
			logger.error("批量代收支付回盘处理异常, 第{}行, 订单号{}", line.getLineNumber(), line.getLineObject().orderId);
			throw e;
		}
	}
	
	/**
	 * 回盘文件域校验
	 * 
	 * @param resp
	 */
	private void checkReceiveRespItem(ReceiveRespItem resp) {
		String msg = KC.validate.validateToMsgString(resp);
		if(StringUtils.isNotBlank(msg)){
			RespCode.E_001.exception(msg);
		}
	}
}
