package cn.sunline.cls.base.facility.query;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.infrastructure.server.repos.RClsCutdayRec;
import cn.sunline.cls.infrastructure.shared.model.ClsCutdayRec;
import cn.sunline.cls.infrastructure.shared.model.QClsCutdayRec;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanLog;

/**
 * 台账通用查询
 * 
 * @author gaomeiling
 *
 */
@Service
public class AcctInquirer {

	@PersistenceContext(unitName = "default")
	private EntityManager em;

	private QClsCutdayRec qClsCutdayRec = QClsCutdayRec.clsCutdayRec;
	private QClsLoanLog qClsLoanLog = QClsLoanLog.clsLoanLog;
	@Autowired
	private RClsCutdayRec rClsCutdayRec;

	/**
	 * 根据日切日期查询日切记录表
	 * 
	 * @param cutDayDate
	 * @return
	 */
	public ClsCutdayRec findCutdayByDate(Date cutDayDate) {
		return new JPAQueryFactory(em).selectFrom(qClsCutdayRec).where(qClsCutdayRec.cutDayDate.eq(cutDayDate))
				.fetchFirst();
	}

	/**
	 * 实例化cutdayByDate日切记录表
	 * 
	 * @param cutdayByDate
	 */
	public ClsCutdayRec saveCutdayRec(ClsCutdayRec cutdayByDate) {
		return rClsCutdayRec.save(cutdayByDate);
	}
	/**
	 * 查询CLS_LOAN_LOG表，查询条件创建日期<=当前业务日期，调整状态adjustStatus不等于S
	 * @param date 
	 */
	public List<String> findLoanLog(Date date) {
		return new JPAQueryFactory(em).select(qClsLoanLog.adjustStatus).from(qClsLoanLog).where(qClsLoanLog.createdAt.loe(date).and((qClsLoanLog.adjustStatus.isNull()).or(qClsLoanLog.adjustStatus.ne("S")))).fetch();
	}

}
