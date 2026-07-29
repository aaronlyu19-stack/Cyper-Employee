package cn.sunline.cls.own.batch.export.s1000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.QClsTxn;
import cn.sunline.cls.param.api.UnifiedParameterService;
import cn.sunline.cls.param.def.Organization;
import cn.sunline.cls.param.enums.DbCrInd;
import cn.sunline.cls.param.enums.TermType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.KC;

/**
 * 催收卸数文件
 * 
 * 增量推送：
 * 借据   期供   各项余额   流水(首次逾期时推所有,之后只推增量)
 * 
 * @author chenpengyu 13526652680
 * 2017年6月7日 下午3:43:36
 */
public class R1000OverdueDataSync extends DBLargeReader<String, I1000OverDueInfo> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private UnifiedParameterFacility parameterFacility;

	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private OrderInquirer orderInquirer;
	
	private QClsLoan qClsLoan = QClsLoan.clsLoan;
	private QClsTerm qClsTerm = QClsTerm.clsTerm;
	private QClsTermFee qClsTermFee = QClsTermFee.clsTermFee;
	private QClsTxn qClsTxn = QClsTxn.clsTxn;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsLoan.billNo).from(qClsLoan).where(
				qClsLoan.collectBegDate.isNotNull(),
				qClsLoan.collectEndDate.isNull().or(qClsLoan.collectEndDate.between(batchFacility.getLastBatchDate(), batchFacility.getBatchDate())))
				;
	}

	@Override
	protected I1000OverDueInfo loadItemByKey(String billNo) {
		I1000OverDueInfo info = new I1000OverDueInfo();
		ClsLoan loan = loanInquirer.findLoanByBillNo(billNo);
		info.setBatchDate(batchFacility.getBatchDate());
		
		Organization org = parameterFacility.retrieveParameterObject(UnifiedParameterService.GLOBAL_KEY, Organization.class);
		
		if(org==null || 
				(org.isCollectFullDate != null && org.isCollectFullDate.getBooleanValue())) {  //全量开关
			// FIXME 给全量感觉还是会有问题。。。如果贷款终止，未来期会消失的，催收可没有删除未来期的机制；或者是催收要知道未来期被干掉了
			info.setTermList(loanInquirer.findTermByBillNo(loan.getBillNo()));
			info.setTermFeeList(loanInquirer.findTermFeeListByBillNo(billNo));
			info.setTxnList(orderInquirer.findCreditTxnByBillNo(billNo));
			
		} else {  //增量开关
			
			if(KC.date.truncatedDateCompareTo(loan.getCollectBegDate(), batchFacility.getBatchDate()) == 0 && loan.getCollectEndDate() == null && loan.getCollectCnt() == 1) {  //首逾全量推的数据
				
				info.setTermList(loanInquirer.findTermByBillNo(loan.getBillNo()));
				info.setTermFeeList(loanInquirer.findTermFeeListByBillNo(billNo));
				info.setTxnList(orderInquirer.findCreditTxnByBillNo(billNo));
				
			} else {  //其它给增量
				
				List<ClsTerm> addTermList = new JPAQueryFactory(em).selectFrom(qClsTerm)
						.where(qClsTerm.setupDate.between(batchFacility.getLastBatchDate(), batchFacility.getBatchDate())).fetch();
				List<ClsTermFee> addTermFeeList = new JPAQueryFactory(em).select(qClsTermFee).from(qClsTerm, qClsTermFee)
						.where(qClsTerm.billNo.eq(qClsTermFee.billNo).and(qClsTerm.setupDate.between(batchFacility.getLastBatchDate(), batchFacility.getBatchDate()))).fetch();
				List<ClsTxn> addTxnList = new JPAQueryFactory(em).selectFrom(qClsTxn)
						.where(qClsTxn.dbCrInd.eq(DbCrInd.C).and(qClsTxn.txnDate.between(batchFacility.getLastBatchDate(), batchFacility.getBatchDate()))).fetch();
				
				info.setTermList(addTermList);
				info.setTermFeeList(addTermFeeList);
				info.setTxnList(addTxnList);
			}
			
		}
		
		info.setXfrOutTerm(new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(loan.getBillNo()), qClsTerm.termType.in(TermType.J, TermType.P)).fetchOne());
		info.setLoan(loan);
		
		return info;
	}
	
}
