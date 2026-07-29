package cn.sunline.cls.own.batch.export.s3000;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 生成放款订单清单对账文件
 *
 * @author mengfs
 */
public class R3011RepayOrderHeadExport extends DBReader<OrderHeadExportItem, OrderHeadExportItem> {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	QClsOrder qClsOrder = QClsOrder.clsOrder;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	@Override
	protected List<OrderHeadExportItem> loadKeys() {
		List<OrderHeadExportItem> list = new ArrayList<>();

		BooleanExpression successSql = (qClsOrder.orderStatus.eq(OrderStatus.S).and(qClsOrder.postDate.eq(batchStatusFacility.getBatchDate())));
		BooleanExpression failSql = (qClsOrder.orderStatus.eq(OrderStatus.F).and(qClsOrder.respTime.between(batchStatusFacility.getBatchDate(),batchStatusFacility.getSystemStatus().getBizDate())));
        BooleanExpression processingSql = (qClsOrder.orderStatus.eq(OrderStatus.J));
		BooleanExpression baseSql = qClsOrder.orderType.in(OrderType.REPAY_DEPOSIT,OrderType.REPAY_CURR,OrderType.REPAY_ALL,OrderType.DD_REPAY, OrderType.OVER_DUE_REPAY).and(successSql.or(failSql).or(processingSql));

		// 头数据
		Tuple tuple = new JPAQueryFactory(em).select(
				  qClsOrder.count()
				, qClsOrder.orderAmt.sum()
		).from(qClsOrder).leftJoin(qClsContract).on(qClsOrder.loanAcctNo.eq(qClsContract.loanAcctNo)).where(baseSql).fetchOne();

		OrderHeadExportItem head = new OrderHeadExportItem();
		head.clearDate = batchStatusFacility.getBatchDate();
		head.clearNum = tuple.get(0,Long.class);
		head.sumAmt = tuple.get(1, BigDecimal.class);
		list.add(head);

		return list;
	}

	@Override
	protected OrderHeadExportItem loadItemByKey(OrderHeadExportItem item){
		return item;
	}
}
