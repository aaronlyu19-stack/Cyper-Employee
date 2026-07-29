package cn.sunline.cls.base.facility.deposit;

import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsAcctFlow;
import cn.sunline.cls.infrastructure.shared.model.QClsAcct;
import cn.sunline.cls.param.enums.AcctType;
import cn.sunline.common.StringUtils;

/**
 * 
 * @author gaomeiling
 *
 */
@Transactional
@Service
public class OpenDepositAccount {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	// 账户表
	private QClsAcct qClsAcct = QClsAcct.clsAcct;

	/**
	 * 根据uid、D(账户类型)查询
	 * 
	 * @param uid
	 * @return
	 */
	public ClsAcct findClsAcct(String uid) {
		return new JPAQueryFactory(em).selectFrom(qClsAcct)
				.where(qClsAcct.uid.eq(uid).and(qClsAcct.acctType.eq(AcctType.D))).fetchFirst();
	}

	/**
	 * 新增溢缴款账户
	 * 
	 * @param addClsAcct
	 */
	public void saveClsAcct(ClsAcct addClsAcct) {
		em.persist(addClsAcct);
	}

	/**
	 * 更新溢缴款账户
	 * @param clsAcct
	 */
	public void updateClsAcct(ClsAcct clsAcct) {
		em.merge(clsAcct);
//		new JPAQueryFactory(em).update(qClsAcct).set(qClsAcct.currBal, clsAcct.getCurrBal()).where(qClsAcct.id.eq(clsAcct.getId())).execute();
	}

	/**
	 * 新增溢缴款账户流水表
	 * @param clsAcctFlow
	 */
	public void saveClsAcctFlow(ClsAcctFlow clsAcctFlow) {
		em.merge(clsAcctFlow);
	}

	/**
	 * 溢缴款查询
	 * @param paramMap
	 * @return
	 */
	public ClsAcct selectClsAcct(Map<String, String> paramMap) {
		ClsAcct clsAcct = new ClsAcct();
		JPAQuery<ClsAcct> query = new JPAQueryFactory(em).selectFrom(qClsAcct);
		if(StringUtils.isNotBlank(paramMap.get("acctNo"))){
			clsAcct = query.where(qClsAcct.acctNo.eq(paramMap.get("acctNo"))).fetchFirst();
		}else{
			clsAcct = query.where(qClsAcct.uid.eq(paramMap.get("uid"))).fetchFirst();
		}
		return clsAcct;
	}

}
