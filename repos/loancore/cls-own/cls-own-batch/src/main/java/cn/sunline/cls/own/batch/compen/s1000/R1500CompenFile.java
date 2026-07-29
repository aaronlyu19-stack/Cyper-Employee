package cn.sunline.cls.own.batch.compen.s1000;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsFundCompenOrder;
import cn.sunline.cls.param.enums.CompenOrderStatus;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * R1000CompenInfo
 *
 * @author mengfs
 * @date 2017/7/13
 */
public class R1500CompenFile extends DBLargeReader<ClsFundCompenOrder, ClsFundCompenOrder> {
//    private Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(name = "default")
	private EntityManager em;

	QClsFundCompenOrder qClsFundCompenOrder = QClsFundCompenOrder.clsFundCompenOrder;


	@Override
	protected JPAQuery<ClsFundCompenOrder> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).selectFrom(qClsFundCompenOrder).where(qClsFundCompenOrder.compenOrderStatus.eq(CompenOrderStatus.U));
	}

	@Override
	protected ClsFundCompenOrder loadItemByKey(ClsFundCompenOrder compenOrder) {
		return compenOrder;
	}
}
