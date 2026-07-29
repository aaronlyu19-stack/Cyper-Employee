package cn.sunline.cls.own.batch.daily.s6001;

import java.nio.ByteBuffer;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import cn.sunline.storage.StorageSystem;

/**
 * 账单制账单处理
 * 
 * @author huyc
 */
public class R6001StmtProc extends DBLargeReader<Long, ClsStmt> {

	@PersistenceContext(unitName = "default")
	protected EntityManager em;

	QClsStmt qClsStmt = QClsStmt.clsStmt;

	@Value("#{env['batchLoadKeyPageSize']?:100000}")
	private long batchLoadKeyPageSize;

	@Autowired
	StorageSystem storageSystem;

	@Override
	protected void writeKeysFile(cn.sunline.storage.model.Resource resource) throws Exception {
		Tuple offsetLimit = new JPAQueryFactory(em).select(qClsStmt.id.min(), qClsStmt.id.max()).from(qClsStmt).fetchOne();
		Long min = offsetLimit.get(0, Long.class);
		Long max = offsetLimit.get(1, Long.class);
		if (min != null && max != null) {
			Long count = 0L;
			Long position = 0L;
			for (long i = min; i <= max; i += batchLoadKeyPageSize) {
				JPAQuery<Long> query = new JPAQueryFactory(em).select(qClsStmt.id).from(qClsStmt);
				query.where(qClsStmt.id.between(i, i + batchLoadKeyPageSize),
						qClsStmt.repayStatus.eq(RepayStatus.U.name()), qClsStmt.org.eq(KC.threadLocal.getCurrentOrg()));
				query.orderBy(qClsStmt.id.asc());
				List<Long> keys = query.fetch();
				count += keys.size();
				for (Long key : keys) {
					byte[] bytes = KC.json.serializerNoType(key).getBytes(charset);
					byte[] lineBreakBytes = lineBreak.getBytes(charset);
					position = storageSystem.append(resource, ByteBuffer.wrap(bytes), false, position);
					position = storageSystem.append(resource, ByteBuffer.wrap(lineBreakBytes), false, position);
				}
				position = storageSystem.refresh(resource, position);
			}
		}
	}

	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsStmt.id).from(qClsStmt)
				.where(qClsStmt.repayStatus.eq(RepayStatus.U.name()), qClsStmt.org.eq(KC.threadLocal.getCurrentOrg()));
	}

	@Override
	protected ClsStmt loadItemByKey(Long key) {
		KC.threadLocal.setCurrentOrg(Constants.ORG);
		return em.find(ClsStmt.class, key);
	}
}
