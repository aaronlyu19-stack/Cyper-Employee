package cn.sunline.cls.own.batch.daily.s6000patch;

import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.helper.DateEvaluator;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.common.KC;

/**
 * 结转日处理
 * 
 * @author yuyang
 */
public class P6050PatchCycleDay implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private DateEvaluator dateEvaluator;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		logger.debug("结转日处理");
		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		
		try{
			ClsLoan loan = info.getLoan();
			
			// 判断是否结转日
			if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), info.getProcessDate()) >0) return line;
			if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), loan.getExpireDate()) >0) return line;
			logger.debug("结转日处理开始");
			
			// 重置当期还款金额
			loan.setCtdPaidAmt(BigDecimal.ZERO);
			
			// 设置上个结转日 上个约扣日
			loan.setLastCycleDate(loan.getNextCycleDate());
			
			if(KC.date.truncatedDateCompareTo(loan.getNextCycleDate(), loan.getExpireDate()) == 0){
				logger.debug("最后一期，最后一个账单日，下个结转日不跳转");
				return line;
			}
			
			// 设置下个结转日
			if (info.getCurrTerm() != null) {
				loan.setNextCycleDate(info.getCurrTerm().getPmtDueDate());
				logger.info("更新loan上下个结息日期NextCycleDate={}",loan.getNextCycleDate());
			}
			// 存在提前还当期、未来 会提前结转，提前结转nextCycleDate不变、nextPmtDate改变
			Date pmtDueDate = dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct());
			if(KC.date.truncatedDateCompareTo(pmtDueDate, loan.getPmtDueDate()) > 0){
				
				// 设置到期还款日
				loan.setPmtDueDate(dateEvaluator.getPmtDueDate(loan.getNextCycleDate(), info.getProduct()));
				
				// 设置宽限日
				if(!loan.getLoanStatus().isOverDue()){
					// 设置约定还款日
					loan.setLastDdDate(loan.getDdDate());
					loan.setDdDate(dateEvaluator.getDdDate(loan.getPmtDueDate(), info.getProduct()));
					loan.setGraceDate(dateEvaluator.getGraceDate(loan.getPmtDueDate(), info.getProduct()));
				}
			}
		}catch (Exception e) {
			logger.error("结转日处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}
	
}
