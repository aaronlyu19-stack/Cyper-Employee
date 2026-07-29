package cn.sunline.cls.own.batch.dataclean;

import java.util.Collection;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.server.repos.RClsLedgerSeq;
import cn.sunline.cls.infrastructure.server.repos.RClsLoan;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanDef;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanReg;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanTag;
import cn.sunline.cls.infrastructure.server.repos.RClsOrder;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.ClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.QClsOrder;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;
import cn.sunline.cls.param.enums.ProductGroupType;

/**
 * 表数据清理（单写，订单制处理）  不是大额贷和备用金
 * @author admin
 *
 */
public class POrderSingleDtDirtyDataNoHbHugeUid implements ItemProcessor<LineItem<DataCleanInfo>, CarrierMigrateLockDirtyUids> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;
	
	@Autowired
	private RClsLoanAcct rClsLoanAcct;
	
	@Autowired
	private RClsLoan rClsLoan;
	
	@Autowired
	private RClsLoanReg rClsLoanReg;
	
	@Autowired
	private RClsLoanDef rClsLoanDef;
	
	@Autowired
	private RClsLoanTag rClsLoanTag;
	
	@Autowired
	private RClsTerm rClsTerm;
	
	@Autowired
	private RClsTermTag rClsTermTag;
	
	@Autowired
	private RClsLedgerSeq rClsLedgerSeq;
	
	@Autowired
	private RClsOrder rClsOrder;
	
	
	@Override
	public CarrierMigrateLockDirtyUids process(LineItem<DataCleanInfo> line) throws Exception {
		DataCleanInfo info = line.getLineObject();
		CarrierMigrateLockDirtyUids carrierMigrateLockDirtyUids = info.getCarrierMigrateLockDirtyUids();
		String uid = carrierMigrateLockDirtyUids.getUid();
		String createdBy = info.getCreateBy();
		logger.info("dirtyDataUid[{}]，createdBy[{}]，非大额贷和备用金数据 --------------- ",uid,createdBy);

		// 清理CLS_LOAN_ACCT表(查询订单制的借款账户信息)关联CLS_LOAN_REG
		QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
		QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
		List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(clsEm).select(qClsLoanReg).from(qClsLoanAcct, qClsLoanReg)
				.where(qClsLoanAcct.uid.eq(uid)
						.and(qClsLoanAcct.loanAcctNo.eq(qClsLoanReg.loanAcctNo))
						.and(qClsLoanAcct.productGroupType.eq(ProductGroupType.D.name()))
						.and(qClsLoanReg.businessType.notIn("HB_IMPREST","HUGE_LOAN")
								.and(qClsLoanReg.createdBy.eq(createdBy))
								.and(qClsLoanAcct.createdBy.eq(createdBy)))).fetch();

		/**
		 * 循环loanReg，根据billno去删除数据
		 */
		if (isNotEmpty(clsLoanRegs)) {
			logger.info("查询loanReg,size[{}] ---------------",clsLoanRegs.size());
			for(ClsLoanReg loanReg : clsLoanRegs){
				logger.info("查询loanReg,businessType[{}],billNo[{}] ---------------"
						,loanReg.getBusinessType(),loanReg.getBillNo());
				
				
				
				// 清理CLS_LOAN表
				QClsLoan qClsLoan = QClsLoan.clsLoan;
				List<ClsLoan> clsLoan = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
						.where(qClsLoan.uid.eq(uid)
								.and(qClsLoan.billNo.eq(loanReg.getBillNo()))
								.and(qClsLoan.createdBy.eq(createdBy))).fetch();
				if (isNotEmpty(clsLoan)) {
					logger.info("CLS_LOAN ,size[{}] ---------------",clsLoan.size());
					rClsLoan.deleteAll(clsLoan);
					logger.info("清理CLS_LOAN表成功 ,billNo[{}]---------------", loanReg.getBillNo());
				}
				

				// 清理CLS_LOAN_ACCT表
				List<ClsLoanAcct> clsLoanAcct = new JPAQueryFactory(clsEm).select(qClsLoanAcct).from(qClsLoanAcct)
						.where(qClsLoanAcct.uid.eq(uid)
								.and(qClsLoanAcct.loanAcctNo.eq(loanReg.getLoanAcctNo()))
								.and(qClsLoanAcct.createdBy.eq(createdBy))).fetch();
				if (isNotEmpty(clsLoanAcct)) {
					logger.info("CLS_LOAN_ACCT ,size[{}] ---------------",clsLoan.size());
					rClsLoanAcct.deleteAll(clsLoanAcct);
					logger.info("清理CLS_LOAN_ACCT表成功 ,billNo[{}]---------------", loanReg.getBillNo());
				}


				// 清理CLS_LOAN_DEF表
				QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
				List<ClsLoanDef> clsLoanDef = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef)
						.where(qClsLoanDef.uid.eq(uid)
								.and(qClsLoanDef.billNo.eq(loanReg.getBillNo()))
								.and(qClsLoanDef.createdBy.eq(createdBy))).fetch();
				if (isNotEmpty(clsLoanDef)) {
					logger.info("CLS_LOAN_DEF ,size[{}] ---------------",clsLoanDef.size());
					rClsLoanDef.deleteAll(clsLoanDef);
					logger.info("清理CLS_LOAN_DEF表成功,billNo[{}]---------------", loanReg.getBillNo());
				}



				// 清理CLS_TERM表
				QClsTerm qClsTerm = QClsTerm.clsTerm;
				List<ClsTerm> clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
						.where(qClsTerm.uid.eq(uid)
								.and(qClsTerm.billNo.eq(loanReg.getBillNo()))
								.and(qClsTerm.createdBy.eq(createdBy))).fetch();
				if (isNotEmpty(clsTerm)) {
					logger.info("CLS_TERM ,size[{}] ---------------",clsTerm.size());
					rClsTerm.deleteAll(clsTerm);
					logger.info("清理CLS_TERM表成功 ,billNo[{}]---------------", loanReg.getBillNo());
				}

				
				
				// 清理ClsLoanTag表
				QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
				List<ClsLoanTag> clsLoanTag = new JPAQueryFactory(clsEm).select(qClsLoanTag).from(qClsLoanTag)
						.where(qClsLoanTag.billNo.eq(loanReg.getBillNo())
								.and(qClsLoanTag.createdBy.eq(createdBy))).fetch();
				if(isNotEmpty(clsLoanTag)){
					logger.info("clsLoanTag,size[{}] ---------------",clsLoanTag.size());
					rClsLoanTag.deleteAll(clsLoanTag);
					logger.info("清理clsLoanTag表成功,billNo[{}] ---------------", loanReg.getBillNo());
				}

				

				// 清理ClsTermTag表
				QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
				List<ClsTermTag> clsTermTag = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag)
						.where(qClsTermTag.billNo.eq(loanReg.getBillNo())
								.and(qClsTermTag.createdBy.eq(createdBy))).fetch();
				if(isNotEmpty(clsTermTag)){
					logger.info("clsTermTag,size[{}] ---------------", clsTermTag.size());
					rClsTermTag.deleteAll(clsTermTag);
					logger.info("清理clsTermTag表成功,billNo[{}] ---------------", loanReg.getBillNo());
				}


				// 清理ClsLedgerSeq表
				QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;
				List<ClsLedgerSeq> clsLedgerSeq = new JPAQueryFactory(clsEm).select(qClsLedgerSeq).from(qClsLedgerSeq)
						.where(qClsLedgerSeq.billNo.eq(loanReg.getBillNo())
								.and(qClsLedgerSeq.createdBy.eq(createdBy))).fetch();
				if(isNotEmpty(clsLedgerSeq)){
					logger.info("clsLedgerSeq,size[{}] ---------------", clsLedgerSeq.size());
					rClsLedgerSeq.deleteAll(clsLedgerSeq);
					logger.info("清理clsLedgerSeq表成功,billNo[{}] ---------------", loanReg.getBillNo());
				}
				
				// 清理ClsOrder表
				QClsOrder qClsOrder = QClsOrder.clsOrder;
				List<ClsOrder> clsOrders = new JPAQueryFactory(clsEm).select(qClsOrder).from(qClsOrder)
						.where(qClsOrder.billNo.eq(loanReg.getBillNo())
								.and(qClsOrder.createdBy.eq(createdBy))).fetch();
				if(isNotEmpty(clsOrders)){
					logger.info("clsOrders,size[{}] ---------------", clsOrders.size());
					rClsOrder.deleteAll(clsOrders);
					logger.info("清理clsOrder表成功,billNo[{}] ---------------", loanReg.getBillNo());
				}
				
			}

			/**
			 * loanReg循环都执行完，删除loanReg表的数据
			 */
			logger.info("clsLoanReg ,size[{}] ---------------" ,clsLoanRegs.size());
			rClsLoanReg.deleteAll(clsLoanRegs);
			logger.info("清理clsLoanReg表成功");
		}

		return null;
	}

	private boolean isNotEmpty(Collection<?> collection) {
		if (!CollectionUtils.isEmpty(collection)) {
			return true;
		}
		return false;
	}
}
