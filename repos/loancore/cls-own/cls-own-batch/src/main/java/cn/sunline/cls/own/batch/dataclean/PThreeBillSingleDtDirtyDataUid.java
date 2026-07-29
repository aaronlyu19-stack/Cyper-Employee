package cn.sunline.cls.own.batch.dataclean;

import java.util.Collection;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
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
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.server.repos.RClsTerm;
import cn.sunline.cls.infrastructure.server.repos.RClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.CarrierMigrateLockDirtyUids;
import cn.sunline.cls.infrastructure.shared.model.ClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTermTag;
import cn.sunline.cls.param.enums.ProductGroupType;

/**
 * 表数据清理（单写，账单制处理）--3号库
 * @author admin
 *
 */
public class PThreeBillSingleDtDirtyDataUid implements ItemProcessor<LineItem<DataCleanInfo>, CarrierMigrateLockDirtyUids> {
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
	private RClsStmt rClsStmt;
	
	@Autowired
	private RClsLedgerSeq rClsLedgerSeq;
	
	@Override
	public CarrierMigrateLockDirtyUids process(LineItem<DataCleanInfo> line) throws Exception {
		DataCleanInfo info = line.getLineObject();
		CarrierMigrateLockDirtyUids carrierMigrateLockDirtyUids = info.getCarrierMigrateLockDirtyUids();
		String uid = carrierMigrateLockDirtyUids.getUid();
		String createdBy = info.getCreateBy();
		logger.info("单写清理，账单制，carrierMigrateLockDirtyUids[{}],createdBy[{}] --------------- ",uid,createdBy);
		if(StringUtils.isBlank(createdBy)){
			return null;
		}
		
		// 清理CLS_LOAN_ACCT表(查询订单制的借款账户信息)
		QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
		List<ClsLoanAcct> clsLoanAccts = new JPAQueryFactory(clsEm).select(qClsLoanAcct).from(qClsLoanAcct)
				.where(qClsLoanAcct.uid.eq(uid)
						.and(qClsLoanAcct.productGroupType.eq(ProductGroupType.Z.name()))
						.and(qClsLoanAcct.createdBy.eq(createdBy))).fetch();
		if (isNotEmpty(clsLoanAccts)) {
			logger.info("查询loanAcct,size[{}] ---------------",clsLoanAccts.size());
			for(ClsLoanAcct clsLoanAcct : clsLoanAccts){
				// 清理cls_loan表
				QClsLoan qClsLoan = QClsLoan.clsLoan;
				List<ClsLoan> clsLoans = new JPAQueryFactory(clsEm).select(qClsLoan).from(qClsLoan)
						.where(qClsLoan.uid.eq(uid)
								.and(qClsLoan.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))
								.and(qClsLoan.createdBy.eq(createdBy))).fetch();
				
				
				/**
				 * 循环loan，根据billno去删除数据
				 */
				if (isNotEmpty(clsLoans)) {
					logger.info("查询loan,size[{}] ---------------",clsLoans.size());
					for(ClsLoan loan : clsLoans){
						// 清理CLS_LOAN_DEF表
						QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
						List<ClsLoanDef> clsLoanDef = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef)
								.where(qClsLoanDef.uid.eq(uid)
										.and(qClsLoanDef.billNo.eq(loan.getBillNo()))
										.and(qClsLoanDef.createdBy.eq(createdBy))).fetch();
						if (isNotEmpty(clsLoanDef)) {
							logger.info("CLS_LOAN_DEF ,size[{}] ---------------",clsLoanDef.size());
							rClsLoanDef.deleteAll(clsLoanDef);
							logger.info("清理CLS_LOAN_DEF表成功---------------");
						}

						// 清理CLS_LOAN_REG表
						QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
						List<ClsLoanReg> clsLoanReg = new JPAQueryFactory(clsEm).select(qClsLoanReg).from(qClsLoanReg)
								.where(qClsLoanReg.uid.eq(uid)
										.and(qClsLoanReg.billNo.eq(loan.getBillNo()))
										.and(qClsLoanReg.createdBy.eq(createdBy))).fetch();
						if (isNotEmpty(clsLoanReg)) {
							logger.info("CLS_LOAN_REG ,size[{}] ---------------",clsLoanReg.size());
							rClsLoanReg.deleteAll(clsLoanReg);
							logger.info("清理CLS_LOAN_REG表成功 ---------------");
						}

						// 清理CLS_TERM表
						QClsTerm qClsTerm = QClsTerm.clsTerm;
						List<ClsTerm> clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm)
								.where(qClsTerm.uid.eq(uid)
										.and(qClsTerm.billNo.eq(loan.getBillNo()))
										.and(qClsTerm.createdBy.eq(createdBy))).fetch();
						if (isNotEmpty(clsTerm)) {
							logger.info("CLS_TERM ,size[{}] ---------------",clsTerm.size());
							rClsTerm.deleteAll(clsTerm);
							logger.info("清理CLS_TERM表成功 ---------------");
						}

						
						
						QClsLoanTag qClsLoanTag = QClsLoanTag.clsLoanTag;
						List<ClsLoanTag> clsLoanTag = new JPAQueryFactory(clsEm).select(qClsLoanTag).from(qClsLoanTag)
								.where(qClsLoanTag.billNo.eq(loan.getBillNo())
										.and(qClsLoanTag.createdBy.eq(createdBy))).fetch();
						if(isNotEmpty(clsLoanTag)){
							logger.info("clsLoanTag,size[{}] ---------------",clsLoanTag.size());
							rClsLoanTag.deleteAll(clsLoanTag);
							logger.info("清理clsLoanTag表成功,billNo[{}] ---------------", loan.getBillNo());
						}


						QClsTermTag qClsTermTag = QClsTermTag.clsTermTag;
						List<ClsTermTag> clsTermTag = new JPAQueryFactory(clsEm).select(qClsTermTag).from(qClsTermTag)
								.where(qClsTermTag.billNo.eq(loan.getBillNo())
										.and(qClsTermTag.createdBy.eq(createdBy))).fetch();
						if(isNotEmpty(clsTermTag)){
							logger.info("clsTermTag,size[{}] ---------------", clsTermTag.size());
							rClsTermTag.deleteAll(clsTermTag);
							logger.info("清理clsTermTag表成功,billNo[{}] ---------------", loan.getBillNo());
						}

						// 清理CLS_STMT表
						QClsStmt qClsStmt = QClsStmt.clsStmt;
						List<ClsStmt> clsStmt = new JPAQueryFactory(clsEm).select(qClsStmt).from(qClsStmt)
								.where(qClsStmt.uid.eq(uid)
										.and(qClsStmt.createdBy.eq(createdBy))).fetch();
						if (isNotEmpty(clsStmt)) {
							logger.info("CLS_STMT,size[{}] ---------------",clsStmt.size());
							rClsStmt.deleteAll(clsStmt);
							logger.info("清理CLS_STMT表成功---------------");
						}

						// 清理ClsLedgerSeq
						QClsLedgerSeq qClsLedgerSeq = QClsLedgerSeq.clsLedgerSeq;
						List<ClsLedgerSeq> clsLedgerSeq = new JPAQueryFactory(clsEm).select(qClsLedgerSeq).from(qClsLedgerSeq)
								.where(qClsLedgerSeq.billNo.eq(loan.getBillNo())
										.and(qClsLedgerSeq.createdBy.eq(createdBy))).fetch();
						if(isNotEmpty(clsLedgerSeq)){
							logger.info("clsLedgerSeq,size[{}] ---------------", clsLedgerSeq.size());
							rClsLedgerSeq.deleteAll(clsLedgerSeq);
							logger.info("清理clsLedgerSeq表成功,billNo[{}] ---------------", loan.getBillNo());
						}

					}

					/**
					 * loan循环都执行完，删除loan表的数据
					 */
					logger.info("clsLoan ,size[{}] ---------------" ,clsLoans.size());
					rClsLoan.deleteAll(clsLoans);
					logger.info("清理clsLoan表成功");
				}
				
				
				// 清理完之后，考虑到风控拒绝的数据，需要再关联后再删除一次
				QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
				List<ClsLoanDef> clsLoanDefs = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef)
						.where(qClsLoanDef.uid.eq(uid)
								.and(qClsLoanDef.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))
								.and(qClsLoanDef.createdBy.eq(createdBy))).fetch();
				logger.info("再次清理clsLoanDef ,size[{}]--------------- " ,clsLoanDefs.size());
				rClsLoanDef.deleteAll(clsLoanDefs);
				logger.info("再次清理clsLoanDef表成功--------------- ");
				
				// 再次删除ClsLoanReg
				QClsLoanReg qClsLoanReg = QClsLoanReg.clsLoanReg;
				List<ClsLoanReg> clsLoanRegs = new JPAQueryFactory(clsEm).select(qClsLoanReg).from(qClsLoanReg)
						.where(qClsLoanReg.uid.eq(uid)
								.and(qClsLoanReg.loanAcctNo.eq(clsLoanAcct.getLoanAcctNo()))
								.and(qClsLoanReg.createdBy.eq(createdBy))).fetch();
				logger.info("再次清理clsLoanReg ,size[{}]--------------- " ,clsLoanRegs.size());
				rClsLoanReg.deleteAll(clsLoanRegs);
				logger.info("再次清理clsLoanReg表成功--------------- ");
			}

			/**
			 * 借款账户表的数据都执行完，删除loanAcct表的数据
			 */
			logger.info("CLS_LOAN_ACCT,size[{}] ---------------", clsLoanAccts.size());
			rClsLoanAcct.deleteAll(clsLoanAccts);
			logger.info("清理CLS_LOAN_ACCT表成功");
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
