package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.own.facility.context.CompenInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;

/**
 * P1000CompenLoan
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class P1001CompenLoan implements ItemProcessor<LineItem<CompenInfo>,CompenInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private CompenManager compenManager;
	@Autowired
	private LoanManager loanManager;

	@Override
	public CompenInfo process(LineItem<CompenInfo> compenInfoLineItem) throws Exception {
		CompenInfo compenInfo = compenInfoLineItem.getLineObject();
		if(!compenInfo.isCompenAll()){
			// 按期供代偿跳过
			return compenInfo;
		}

		if (loanManager.hasJourneyLoanReg(compenInfo.getLoan().getBillNo())) {
			logger.debug("存在未完成贷款变更，不执行代偿");
			return compenInfo;
		}

		ClsFundCompenOrder compenOrder = compenManager.preLoanCompen(compenInfo.getLoan(), compenInfo.getBizDate(), null, compenInfo.getReason());
		if(compenOrder !=null) {
			logger.debug("借据{}生成扣款订单，代偿总金额{}", compenOrder.getBillNo(),compenOrder.getCompenAmt());
		}
		
		return compenInfo;
	}
}
