package cn.sunline.cls.own.batch.compen.s2000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import cn.sunline.cls.param.enums.PostingFlag;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

/**
 * R1000CompenInfo
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class R2100CompenPosting extends DBLargeReader<ClsFundCompenOrder,ClsFundCompenOrder> {

	@PersistenceContext(name = "default")
	private EntityManager em;
	
	QClsFundCompenOrder qClsFundCompenOrder=QClsFundCompenOrder.clsFundCompenOrder;

	@Override
	protected JPAQuery<ClsFundCompenOrder> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).selectFrom(qClsFundCompenOrder)
				.where(qClsFundCompenOrder.compenOrderStatus.eq(CompenOrderStatus.S),
						qClsFundCompenOrder.postingFlag.eq(PostingFlag.FFF)
				);
	}

	@Override
	protected ClsFundCompenOrder loadItemByKey(ClsFundCompenOrder compenOrder) {
		return compenOrder;
	}
}
