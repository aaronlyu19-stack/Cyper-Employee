package cn.sunline.cls.own.batch.dataclean;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.QCarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.QDataCleanCreatedByCheck;

/**
 * 单写验证----dirtyDataUid表数据清理(订单制)--3号库
 * @author admin
 *
 */
public class RThreeOrderSingleDtDirtyDataUid extends DBLargeReader<Long, DataCleanInfo> {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QCarrierMigrateLockDirtyUids qQCarrierMigrateLockDirtyUids = QCarrierMigrateLockDirtyUids.carrierMigrateLockDirtyUids;
	QDataCleanCreatedByCheck qDataCleanCreatedByCheck = QDataCleanCreatedByCheck.dataCleanCreatedByCheck;
	
	//BILL (账单制) ORDER (订单制)
	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		
		return new JPAQueryFactory(em).select(qQCarrierMigrateLockDirtyUids.id)
				.from(qQCarrierMigrateLockDirtyUids)
				.where(qQCarrierMigrateLockDirtyUids.type.isNotNull()
						.and(qQCarrierMigrateLockDirtyUids.type.eq("ORDER")));
	}

	@Override
	protected DataCleanInfo loadItemByKey(Long key) {
		DataCleanInfo info = new DataCleanInfo();
		
		String createBy = new JPAQueryFactory(em).select(qDataCleanCreatedByCheck.createdBy)
				.from(qDataCleanCreatedByCheck)
				.where(qDataCleanCreatedByCheck.org.eq("SHUHE")).fetchOne();
		info.setCreateBy(createBy);
		info.setCarrierMigrateLockDirtyUids(em.find(CarrierMigrateLockDirtyUids.class, key));
		return info;
	}
}
