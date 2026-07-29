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
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.param.enums.LoanAction;

/**
 * 生成放款订单清单对账文件
 * 
 * @author mengfs
 */
public class R3001WithdrawOrderHeadExport extends DBReader<OrderHeadExportItem, OrderHeadExportItem> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	@Override
	protected List<OrderHeadExportItem> loadKeys() {
		List<OrderHeadExportItem> list = new ArrayList<>();

		//BooleanExpression whereSql = qClsLoanReg.loanRegStatus.in(LoanRegStatus.S,LoanRegStatus.C).and(qClsLoanReg.loanAction.eq(LoanAction.A)).and(qClsLoanReg.setupDate.eq(batchStatusFacility.getBatchDate()));
        BooleanExpression whereSql = qClsLoanReg.loanAction.eq(LoanAction.A).and(qClsLoanReg.setupDate.eq(batchStatusFacility.getBatchDate()));
		// 头
		Tuple tuple = new JPAQueryFactory(em).select(qClsLoanReg.count(), qClsLoanReg.withdrawAmt.sum()).from(qClsLoanReg).where(whereSql).fetchOne();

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
