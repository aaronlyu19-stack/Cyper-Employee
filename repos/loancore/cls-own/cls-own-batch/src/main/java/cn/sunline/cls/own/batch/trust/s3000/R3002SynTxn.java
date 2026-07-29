package cn.sunline.cls.own.batch.trust.s3000;

import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;


/**
 * 装载交易流水文件
 * 
 * @author yuyang
 */
public class R3002SynTxn extends DBLargeReader<ClsTxn, ClsTxn> {
	@Autowired
	private BatchStatusFacility batchStatusFacility;

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	QClsTxn qClsTxn=QClsTxn.clsTxn;


	@Override
	protected JPAQuery<ClsTxn> loadKeysJPAQuery() {
		Date batchDate = batchStatusFacility.getBatchDate();
		return new JPAQueryFactory(em).selectFrom(qClsTxn)
				.where(qClsTxn.postDate.eq(batchDate));
	}

	@Override
	protected ClsTxn loadItemByKey(ClsTxn item){
		return item;
	}
}



