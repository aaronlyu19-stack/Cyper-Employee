package cn.sunline.cls.own.batch.ledgers;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanLog;
import cn.sunline.cls.own.batch.ledger.LedgerRecItem;
import cn.sunline.common.KC;

public class RledgersBusiness extends DBLargeReader<String, LedgerRecItem> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	QClsLoanLog clsLoanLog = QClsLoanLog.clsLoanLog;

	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		logger.debug("batchDate ------------"
				+ KC.date.format(batchFacility.getSystemStatus().getBizDate(), KC.datetimePattern.DATE));
		return new JPAQueryFactory(em).select(clsLoanLog.billNo).from(clsLoanLog)
				.where(clsLoanLog.adjustStatus.isNull().or(clsLoanLog.adjustStatus.ne("S"))).groupBy(clsLoanLog.billNo);

	}

	@Override
	protected LedgerRecItem loadItemByKey(String key) {
		LedgerRecItem item = new LedgerRecItem();
		List<ClsLoanLog> unLedgerList = new JPAQueryFactory(em).select(clsLoanLog).from(clsLoanLog)
				.where(clsLoanLog.billNo.eq(key).and(clsLoanLog.adjustStatus.isNull()))
				.orderBy(clsLoanLog.eventId.asc()).fetch();
		List<ClsLoanLog> failLedgerList = new JPAQueryFactory(em).select(clsLoanLog).from(clsLoanLog)
				.where(clsLoanLog.billNo.eq(key).and(clsLoanLog.adjustStatus.eq("F"))).orderBy(clsLoanLog.eventId.asc())
				.fetch();

		item.setBillNo(key);
		item.setUnLedgerList(unLedgerList);
		item.setFailLedgerList(failLedgerList);
		return item;
	}
}
