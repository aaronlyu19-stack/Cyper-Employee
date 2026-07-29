package cn.sunline.cls.own.batch.trust.s3000;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.common.KC;

/**
 * 装载借据文件
 * 
 * @author yuyang
 */
public class R3001SynLoan extends DBLargeReader<ClsLoan, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Value("#{env['OrgCode']}")
	private String OrgCode;

	QClsLoan qClsLoan=QClsLoan.clsLoan;


	@Override
	protected JPAQuery<ClsLoan> loadKeysJPAQuery() {
		Date batchDate = batchStatusFacility.getBatchDate();
		logger.debug("batchDate ------------" + KC.date.format(batchDate, KC.datetimePattern.DATE));
		return new JPAQueryFactory(em).selectFrom(qClsLoan)
				.where(qClsLoan.setupDate.eq(batchDate));
	}

	@Override
	protected ClsLoan loadItemByKey(ClsLoan item){
		return item;
	}
}



