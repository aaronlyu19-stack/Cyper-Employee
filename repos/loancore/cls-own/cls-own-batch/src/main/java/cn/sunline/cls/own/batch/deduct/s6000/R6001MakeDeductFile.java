package cn.sunline.cls.own.batch.deduct.s6000;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.yer.dictionary.enums.InstructionType;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * 批量代收支付报盘
 *
 * @author pengjingbei
 */
public class R6001MakeDeductFile extends DBReader<String, ClsOrder> {

	@PersistenceContext(unitName = "default")
	private EntityManager em;


	@Override
	protected List<String> loadKeys() {
		QClsOrder q = QClsOrder.clsOrder;
		return new JPAQueryFactory(em).select(q.orderId).from(q)
				.where(q.orderStatus.eq(OrderStatus.U), q.instrType.eq(InstructionType.BD))
				.fetch();
	}

	@Override
	protected ClsOrder loadItemByKey(String key) {
		return em.find(ClsOrder.class, key);
	}
}
