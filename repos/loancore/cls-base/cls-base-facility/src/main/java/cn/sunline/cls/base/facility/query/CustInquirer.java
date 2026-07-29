package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.param.enums.AccountLimitStatus;
import cn.sunline.cls.param.enums.AcctType;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * 客户类通用查询
 * 
 * @see {@link cn.sunline.cls.base.facility.constants.ReadMe}
 * @author liruilin
 */
@Service
public class CustInquirer {
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsAcct qClsAcct  = QClsAcct.clsAcct;
	QClsCustStmtUpdate qClsCustStmtUpdate=QClsCustStmtUpdate.clsCustStmtUpdate;
	QClsAccountLimitWhite qClsAccountLimitWhite = QClsAccountLimitWhite.clsAccountLimitWhite;

	/**
	 * 根据客户ID查询溢缴款账户是否存在
	 * @param uid
	 * @return
	 */
	public ClsAcct findAcctDByUid(String uid) {
		return new JPAQueryFactory(em).selectFrom(qClsAcct).where(qClsAcct.uid.eq(uid).and(qClsAcct.acctType.eq(AcctType.D))).fetchFirst();
	}
	/**
	 * 按照合同还查询客户账单更新表
	 * @param contrNo
	 * @return
	 */
	public ClsCustStmtUpdate loadCustStmtByNo(String contrNo) {
		return new JPAQueryFactory(em).selectFrom(qClsCustStmtUpdate).where(qClsCustStmtUpdate.loanAcctNo.eq(contrNo)).fetchFirst();
	}

	/**
	 * 查询账户白名单额度
	 *
	 * @param uid          用户id
	 * @param businessType 业务类型
	 * @return 额度白名单配置
	 */
	public ClsAccountLimitWhite findAccountLimitWhite(String uid, String businessType) {
		return new JPAQueryFactory(em).selectFrom(qClsAccountLimitWhite)
				.where(qClsAccountLimitWhite.uid.eq(uid),
						qClsAccountLimitWhite.businessType.eq(businessType),
						qClsAccountLimitWhite.accountStatus.eq(AccountLimitStatus.N.name()))
				.fetchFirst();
	}
}