package cn.sunline.cls.own.batch.daily.s6000;

import java.math.BigDecimal;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.attach.WriteOffItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;

/**
 * 自动核销
 * 
 * @author yuyang
 */
@Component
public class P6024WriteOff implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static final String WRITE_OFF_REASON_AUTO = "autoWriteOff";
	
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("自动核销处理, billNo[{}]", info.getLoan().getBillNo());
			}
			try {
				ClsLoan loan = info.getLoan();
				if(loan.getOverDueDate()==null) return line;
				
				if(!info.getProduct().isWriteOff.getBooleanValue()){
					logger.debug("自动核销标识[N]");
					return line;
				}
				
				int overDueDays = KC.date.daysBetween(loan.getOverDueDate(), info.getProcessDate()) +1;// 批量日期+1
				logger.debug("自动核销天数[{}], 逾期天数[{}]", info.getProduct().writeOffOverDueDays, overDueDays);
				
				if(overDueDays < info.getProduct().writeOffOverDueDays) return line;
				
				if(orderManager.hasJourneyOrder(loan.getBillNo())){
					logger.debug("存在在途支付订单, 不执行核销");
					return line;
				}

				if (loanManager.hasJourneyLoanReg(loan.getBillNo())) {
					logger.debug("存在未完成贷款变更，不执行核销");
					return line;
				}
				
				WriteOffItem attachInfo = new WriteOffItem();
				attachInfo.setOverDueDays(overDueDays);
				info.setAttachInfo(attachInfo);
				
				// 借据登记信息
				ClsLoanReg loanReg = loanManager.newLoanReg(info.getContr(), loan.getBillNo(),
						loan.getLoanPrin(), loan.getExBizOrderId(), loan.getRepayMethod(), LoanAction.W,
						BigDecimal.ZERO, null, null, null, Indicator.N, attachInfo, info);
				loanReg.setOptReason(WRITE_OFF_REASON_AUTO);
				loanReg.setOptTime(info.getProcessTime());
				em.persist(loanReg);
				
				// 核销
				actionHandler.excute(info);
				
			} catch (Exception e) {
				logger.error("自动核销作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		return line;
	}
}
