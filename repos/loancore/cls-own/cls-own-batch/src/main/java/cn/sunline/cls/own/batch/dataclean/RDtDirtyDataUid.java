package cn.sunline.cls.own.batch.dataclean;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockCopyDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.QCarrierMigrateLockCopyDirtyUids;

/**
 * dirtyDataUid表数据清理
 * @author admin
 *
 */
public class RDtDirtyDataUid extends DBLargeReader<Long, CarrierMigrateLockCopyDirtyUids> {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QCarrierMigrateLockCopyDirtyUids qCarrierMigrateLockCopyDirtyUids = QCarrierMigrateLockCopyDirtyUids.carrierMigrateLockCopyDirtyUids;
	
	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qCarrierMigrateLockCopyDirtyUids.id).from(qCarrierMigrateLockCopyDirtyUids);
	}

	@Override
	protected CarrierMigrateLockCopyDirtyUids loadItemByKey(Long key) {
		return em.find(CarrierMigrateLockCopyDirtyUids.class, key);
	}
}
