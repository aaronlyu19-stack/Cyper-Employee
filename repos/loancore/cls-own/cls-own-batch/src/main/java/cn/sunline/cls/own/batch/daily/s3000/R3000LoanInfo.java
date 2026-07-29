package cn.sunline.cls.own.batch.daily.s3000;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.KC;

/**
 * 大地保险逾期结转处理
 * 
 * @author huyc
 */
public class R3000LoanInfo extends DBLargeReader<String, LoanInfo> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private LoanCoreAppConfig loanCoreAppConfig;

	@Autowired
	private LoanInfo3000Service loanInfo3000Service;
	
	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	QClsLoan qLoan = QClsLoan.clsLoan;

	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		logger.debug("大地保险日终批量开始，加载org[{}]的loan数据", KC.threadLocal.getCurrentOrg());
		return new JPAQueryFactory(em).select(qLoan.billNo)
				.from(qLoan)
				.where(qLoan.bank.in(loanCoreAppConfig.getDailyJobCfgBo().getNotSupportArcuPenBank())
						,qLoan.loanStatus.in(LoanStatus.N, LoanStatus.O, LoanStatus.T)
						, qLoan.org.eq(KC.threadLocal.getCurrentOrg())
						, qLoan.setupDate.loe(batchFacility.getBatchDate()));
	}

	@Override
	protected LoanInfo loadItemByKey(String key) {
		return loanInfo3000Service.loadItemByKey(key);
	}
}
