package cn.sunline.cls.own.batch.trust.s3000;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;

/**
 * 装载期供费用表文件
 *
 * @author yuyang
 */
public class R3005SynTermFee extends DBLargeReader<String, List<ClsTermFee>> {
	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Value("#{env['OrgCode']}")
	private String OrgCode;
	QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	QClsTxn qClsTxn = QClsTxn.clsTxn;

	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		Date batchDate = batchStatusFacility.getBatchDate();
		return new JPAQueryFactory(em).select(qClsTxn.billNo).distinct().from(qClsTxn).where(qClsTxn.postDate.eq(batchDate));

	}

	@Override
	protected List<ClsTermFee> loadItemByKey(String key) {
		return new JPAQueryFactory(em).selectFrom(qClsTermFee).where(qClsTermFee.billNo.eq(key)).fetch();

	}
}