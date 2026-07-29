package cn.sunline.cls.own.batch.daily.s8000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsAcct;
import cn.sunline.cls.param.enums.AcctType;

/**
 * 查询溢缴款账户
 * 
 * @author gaomeiling
 */
public class R8000Deposit extends DBReader<Long, ClsAcct> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@PersistenceContext(unitName = "default")
	protected EntityManager em;
	
	QClsAcct qClsAcct = QClsAcct.clsAcct;

	@Override
	protected List<Long> loadKeys() {
		logger.info("**********溢缴款账户日终批量启动  跑批日期：{}**********",batchFacility.getSystemStatus().getBizDate());
		List<Long> keys = new JPAQueryFactory(em).select(qClsAcct.id).from(qClsAcct).where(qClsAcct.acctType.eq(AcctType.D)).fetch();
		return keys;
	}

	@Override
	protected ClsAcct loadItemByKey(Long key) {
		return em.find(ClsAcct.class, key);
	}

}
