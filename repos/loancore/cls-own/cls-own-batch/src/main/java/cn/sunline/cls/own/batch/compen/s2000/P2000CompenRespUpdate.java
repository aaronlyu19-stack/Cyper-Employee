package cn.sunline.cls.own.batch.compen.s2000;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.base.facility.loan.interest.IntSettleManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * P2000CompenRe
 *
 * @author mengfs
 * @date 2017/7/17
 */
public class P2000CompenRespUpdate implements ItemProcessor<LineItem<CompenRespItem>,ClsFundCompenOrder> {
	private Logger logger= LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer orderInquirer;

	@Autowired
	private IntSettleManager intSettleManager;

	@Autowired
	private LoanInquirer loanInquirer;
	
	@Override
	public ClsFundCompenOrder process(LineItem<CompenRespItem> compenRespItem) throws Exception {
		CompenRespItem item = compenRespItem.getLineObject();
		
		ClsFundCompenOrder compenOrder = orderInquirer.findCompenOrderByOrderId(item.compenOrderId);
		
		if(compenOrder ==null){
			logger.debug("订单状态没有找到，跳过订单{}",item.compenOrderId);
			return null;
		}
		
		if(compenOrder.getCompenOrderStatus() == CompenOrderStatus.S || compenOrder.getPostingFlag()== PostingFlag.F00){
			logger.debug("订单状态【已完成】或【已入账】，跳过订单{}",item.compenOrderId);
			return null;
		}
		
		if(compenOrder.getCompenOrderStatus() != CompenOrderStatus.J){
			logger.debug("订单状态不是【处理中】，跳过订单{}",item.compenOrderId);
			return null;
		}

		if(RespCode.isSuccess(item.respCode)){
			compenOrder.setCompenOrderStatus(CompenOrderStatus.S);
			if(item.compenAmt.compareTo(compenOrder.getCompenAmt())!=0){
				logger.info("订单[{}]代偿金额[{}]与回盘金额[{}]不一致，按成功处理，由业务系统自行清算",compenOrder.getFundCompenId(),compenOrder.getCompenAmt(),item.compenAmt);
			}
		}else if(RespCode.isFailure(item.respCode)){
			compenOrder.setCompenOrderStatus(CompenOrderStatus.F);
			ClsLoanReg loanReg = loanInquirer.findLoanRegByOrderId(compenOrder.getFundCompenId());
			if(loanReg != null)loanReg.setLoanRegStatus(LoanRegStatus.F);
			// 代偿失败的订单，需要清空在途金额
			intSettleManager.cleanTransitBnp(loanInquirer.findLoanByBillNo(compenOrder.getBillNo()));
			return null;
		}else {
			logger.debug("回盘订单状态是【处理中】，跳过订单{}",item.compenOrderId);
			return null;
		}
		
		return compenOrder;
	}
}
