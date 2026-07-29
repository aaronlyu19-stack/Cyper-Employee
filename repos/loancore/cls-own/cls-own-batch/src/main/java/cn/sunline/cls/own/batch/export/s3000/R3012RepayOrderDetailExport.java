package cn.sunline.cls.own.batch.export.s3000;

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
public class R3012RepayOrderDetailExport extends DBReader<RepayOrderDetailExportItem, RepayOrderDetailExportItem> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	QClsOrder qClsOrder = QClsOrder.clsOrder;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	@Override
	protected List<RepayOrderDetailExportItem> loadKeys() {
		List<RepayOrderDetailExportItem> list = new ArrayList<>();

		BooleanExpression successSql = (qClsOrder.orderStatus.eq(OrderStatus.S).and(qClsOrder.postDate.eq(batchStatusFacility.getBatchDate())));
		BooleanExpression failSql = (qClsOrder.orderStatus.eq(OrderStatus.F).and(qClsOrder.respTime.between(batchStatusFacility.getBatchDate(),batchStatusFacility.getSystemStatus().getBizDate())));
		BooleanExpression processingSql = (qClsOrder.orderStatus.eq(OrderStatus.J));
		BooleanExpression baseSql = qClsOrder.orderType.in(OrderType.REPAY_DEPOSIT,OrderType.REPAY_CURR,OrderType.REPAY_ALL,OrderType.DD_REPAY, OrderType.OVER_DUE_REPAY).and(successSql.or(failSql).or(processingSql));

		//new CaseBuilder().when(qClsOrder.orderStatus.eq(OrderStatus.S)).then(qClsOrder.dealAmt).otherwise(qClsOrder.orderAmt);
		//new CaseBuilder().when(qClsOrder.orderStatus.eq(OrderStatus.S)).then(qClsOrder.postDate).otherwise(qClsOrder.respTime);

		// 详细数据
		List<Tuple> success = new JPAQueryFactory(em).select(
				  qClsOrder.origOrderId
				, qClsOrder.loanAcctNo
				, qClsOrder.billNo
				, qClsOrder.orderId
				, qClsOrder.orderType
				, qClsOrder.orderAmt
				, qClsOrder.respTime
				, qClsOrder.dealAmt
				, qClsOrder.postDate
				, qClsOrder.orderStatus
//				, qClsContract.fundPartnerCd //TODO 相同合同多个资方
		).from(qClsOrder).leftJoin(qClsContract).on(qClsOrder.loanAcctNo.eq(qClsContract.loanAcctNo)).where(baseSql).fetch();

		for(Tuple tuple : success){
			RepayOrderDetailExportItem item = new RepayOrderDetailExportItem();
			item.exTxnSeq=tuple.get(qClsOrder.origOrderId);
			item.contrNo=tuple.get(qClsOrder.loanAcctNo);
			item.billNo=tuple.get(qClsOrder.billNo);
			item.orderId=tuple.get(qClsOrder.orderId);
			item.orderType=tuple.get(qClsOrder.orderType);
			item.orderStatus=tuple.get(qClsOrder.orderStatus);
//			item.fundPartnerCd=tuple.get(qClsContract.fundPartnerCd); //TODO 相同合同多个资方

			// 订单生成数据
			item.orderAmt=tuple.get(qClsOrder.orderAmt);
			item.respDate =tuple.get(qClsOrder.respTime);

			if(tuple.get(qClsOrder.orderStatus) == OrderStatus.S){
				// 成功使用入账金额和日期
				item.dealAmt=tuple.get(qClsOrder.dealAmt);
				item.postDate=tuple.get(qClsOrder.postDate);
			}

			list.add(item);
		}
		return list;
	}

	@Override
	protected RepayOrderDetailExportItem loadItemByKey(RepayOrderDetailExportItem item){
		return item;
	}
}
