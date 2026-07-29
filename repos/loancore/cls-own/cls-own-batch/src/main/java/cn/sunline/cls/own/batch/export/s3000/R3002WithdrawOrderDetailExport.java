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
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.param.enums.LoanAction;

/**
 * 生成放款订单清单对账文件
 * 
 * @author mengfs
 */
public class R3002WithdrawOrderDetailExport extends DBReader<WithdrawOrderDetailExportItem, WithdrawOrderDetailExportItem> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;

	@Autowired
	private BatchStatusFacility batchStatusFacility;

	QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
	QClsLoanAcct qClsContract = QClsLoanAcct.clsLoanAcct;

	@Override
	protected List<WithdrawOrderDetailExportItem> loadKeys() {
		List<WithdrawOrderDetailExportItem> list = new ArrayList<>();

		//BooleanExpression whereSql = qClsLoanReg.loanRegStatus.in(LoanRegStatus.S,LoanRegStatus.C).and(qClsLoanReg.loanAction.eq(LoanAction.A)).and(qClsLoanReg.setupDate.eq(batchStatusFacility.getBatchDate()));
        BooleanExpression whereSql = qClsLoanReg.loanAction.eq(LoanAction.A).and(qClsLoanReg.setupDate.eq(batchStatusFacility.getBatchDate()));
		// 详细数据
		List<Tuple> fetch = new JPAQueryFactory(em).select(
				  qClsLoanReg.exBizOrderId
				, qClsLoanReg.loanAcctNo
				, qClsLoanReg.billNo
				, qClsLoanReg.productCd
				, qClsLoanReg.setupDate
				, qClsLoanReg.withdrawAmt
//				, qClsContract.fundPartnerCd//TODO 相同合同多个资方
		).from(qClsLoanReg).leftJoin(qClsContract).on(qClsLoanReg.loanAcctNo.eq(qClsContract.loanAcctNo)).where(whereSql).fetch();

		for(Tuple tuple : fetch){
			WithdrawOrderDetailExportItem item = new WithdrawOrderDetailExportItem();
			item.exBizOrderId=tuple.get(qClsLoanReg.exBizOrderId);
			item.contrNo=tuple.get(qClsLoanReg.loanAcctNo);
			item.billNo=tuple.get(qClsLoanReg.billNo);
			item.productCd=tuple.get(qClsLoanReg.productCd);
			item.withdrawDate=tuple.get(qClsLoanReg.setupDate);
			item.withdrawAmt=tuple.get(qClsLoanReg.withdrawAmt);
//			item.fundPartnerCd=tuple.get(qClsContract.fundPartnerCd);//TODO 相同合同多个资方
			list.add(item);
		}
		return list;
	}

	@Override
	protected WithdrawOrderDetailExportItem loadItemByKey(WithdrawOrderDetailExportItem item){
		return item;
	}
}
