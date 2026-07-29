package cn.sunline.cls.own.batch.deduct.s3000;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;

/**
 *  正常代扣
 * 
 * @author pengjingbei
 */
public class R3001DdOrder extends DBLargeReader<String, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoan qLoan = QClsLoan.clsLoan;
	
	/**
	 * 未还清的loan，ddDate <= bizDate <= pmtDueDate的正常借据
	 */
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		Date bizDate = batchStatusFacility.getSystemStatus().getBizDate();
		logger.debug("batchDate ------------" + KC.date.format(bizDate, KC.datetimePattern.DATE));
		return new JPAQueryFactory(em).select(qLoan.billNo).from(qLoan)
				.where(qLoan.loanStatus.eq(LoanStatus.N),
						qLoan.ddDate.loe(bizDate),
						qLoan.pmtDueDate.goe(bizDate),
						qLoan.paidOutDate.isNull())
				;
	}

	@Override
	protected ClsLoan loadItemByKey(String key) {
		return em.find(ClsLoan.class, key);
	}
}
