package cn.sunline.cls.own.batch.dataclean;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.QCarrierMigrateLockDirtyUids;

/**
 * 单写验证----dirtyDataUid表数据清理(订单制)
 * @author admin
 *
 */
public class ROrderSingleDtDirtyDataUid extends DBLargeReader<Long, CarrierMigrateLockDirtyUids> {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QCarrierMigrateLockDirtyUids qQCarrierMigrateLockDirtyUids = QCarrierMigrateLockDirtyUids.carrierMigrateLockDirtyUids;
	
	//BILL (账单制) ORDER (订单制)
	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qQCarrierMigrateLockDirtyUids.id)
				.from(qQCarrierMigrateLockDirtyUids)
				.where(qQCarrierMigrateLockDirtyUids.type.isNotNull()
						.and(qQCarrierMigrateLockDirtyUids.type.eq("ORDER")));
	}

	@Override
	protected CarrierMigrateLockDirtyUids loadItemByKey(Long key) {
		return em.find(CarrierMigrateLockDirtyUids.class, key);
	}
}
