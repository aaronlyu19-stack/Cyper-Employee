package cn.sunline.cls.own.batch.changetermno;

import java.util.Date;
import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;

/**
 *  按期供的到期还款日修改termNo
 * @author qinlin
 */
public class P8000ChangeTermNo implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	@Autowired
	private RClsLoan rClsLoan;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		ClsLoan loan = info.getLoan();
		ClsTerm currTerm = info.getCurrTerm();
		if(!Objects.isNull(loan) && !Objects.isNull(currTerm)){
			Boolean isChange = false;
			Integer termNoLoan = loan.getTermNo();
			Date nextCycleDate = loan.getNextCycleDate();
			Date pmtDueDateLoan = loan.getPmtDueDate();
			Date graceDateLoan = loan.getGraceDate();
			Date pmtDueDate = currTerm.getPmtDueDate();
			Integer termNoTerm = currTerm.getTermNo();
			Date graceDate = currTerm.getGraceDate();
			Date expireDateLoan = loan.getExpireDate();
			if(pmtDueDate.compareTo(nextCycleDate) !=0){
				isChange = true;
				loan.setNextCycleDate(pmtDueDate);
				logger.info("billNo：[{}],termId：[{}],loan.nextCycleDate：[{}],term.pmtDueDate：[{}]",loan.getBillNo(),currTerm.getTermId(),nextCycleDate,pmtDueDate);
			}
			if(termNoLoan < termNoTerm){
				isChange = true;
				loan.setTermNo(termNoTerm);
				logger.info("billNo：[{}],termId：[{}],loan.termNo：[{}],term.termNo：[{}]",loan.getBillNo(),currTerm.getTermId(),termNoLoan,termNoTerm);
			}
			if(pmtDueDate.compareTo(pmtDueDateLoan) !=0){
				isChange = true;
				loan.setPmtDueDate(pmtDueDate);
				logger.info("billNo：[{}],termId：[{}],loan.pmtDueDate：[{}],term.pmtDueDate：[{}]",loan.getBillNo(),currTerm.getTermId(),pmtDueDateLoan,pmtDueDate);
			}
			if(pmtDueDate.compareTo(expireDateLoan) >0){
				isChange = true;
				loan.setExpireDate(pmtDueDate);
				logger.info("billNo：[{}],termId：[{}],loan.expireDate：[{}],term.pmtDueDate：[{}]",loan.getBillNo(),currTerm.getTermId(),expireDateLoan,pmtDueDate);
			}
			if(isChange){
				rClsLoan.save(loan);
			}
		}
		return line;
	}
}
