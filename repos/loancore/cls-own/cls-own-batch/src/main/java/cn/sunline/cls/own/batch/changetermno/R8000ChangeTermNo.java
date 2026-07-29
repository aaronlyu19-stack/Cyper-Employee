package cn.sunline.cls.own.batch.changetermno;

import java.util.Objects;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.param.enums.LoanStatus;

/**
 *  按期供的到期还款日加载需要修改的数据
 * 
 * @author qinlin
 */
public class R8000ChangeTermNo<INFO> extends DBLargeReader<Long, LoanInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	@Autowired
	private  LoanInquirer loanInquirer;

	QClsTerm qClsTerm = QClsTerm.clsTerm;


	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		logger.debug("修改TermNo批量开始，业务时间[{}]", batchFacility.getSystemStatus().getBizDate());
		JPAQuery<Long> termIdList = new JPAQueryFactory(em).select(qClsTerm.id)
				.from(qClsTerm)
				.where(qClsTerm.pmtDueDate.eq(batchFacility.getSystemStatus().getBizDate()));
		return termIdList;
	}


	@Override
	protected LoanInfo loadItemByKey(Long aLong) {
		LoanInfo loanInfo = new LoanInfo();
		ClsTerm clsTerm = new JPAQueryFactory(em).select(qClsTerm)
				.from(qClsTerm).where(qClsTerm.id.eq(aLong)).fetchOne();
		if(!Objects.isNull(clsTerm)){
			String billNo = clsTerm.getBillNo();
			ClsLoan clsLoan = loanInquirer.findLoanByBillNo(billNo);
			if(!Objects.isNull(clsLoan)){
				LoanStatus loanStatus = clsLoan.getLoanStatus();
				if(!loanStatus.isEnd()){
					loanInfo.setLoan(clsLoan);
					loanInfo.setCurrTerm(clsTerm);
				}
			}
		}
		return loanInfo;
	}

}