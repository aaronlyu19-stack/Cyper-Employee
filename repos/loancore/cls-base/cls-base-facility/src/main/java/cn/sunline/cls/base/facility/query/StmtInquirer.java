package cn.sunline.cls.base.facility.query;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.param.enums.StmtStatus;
import com.querydsl.core.BooleanBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.cls.base.facility.stmt.StmtParam;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;
import cn.sunline.common.StringUtils;

/**
 * @Author: Qin Ling
 * @Description: 账单通用查询
 * @Date:Create：in 2020/4/16 13:44
 */
@Service
public class StmtInquirer {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    private QClsStmt qClsStmt = QClsStmt.clsStmt;

    @Autowired
	private RClsStmt rClsStmt;

    /**
     * 根据合同号，账期查询账单信息
     * @param contrNo
     * @param stmtNo
     * @return
     */
    public ClsStmt findClsStmtByContrNoAndStmtNo(String contrNo,String stmtNo){
        ClsStmt clsStmt = new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.eq(contrNo),qClsStmt.stmtNo.eq(stmtNo)).fetchFirst();
        return clsStmt;
    }

    /**
     * 如果账单状态不为空：查询contrNo+stmtStatus  否则：查询contrNo
     * @param stmtParam
     * @return
     */
	public List<ClsStmt> findClsStmtByContrNoAndStatus(StmtParam stmtParam) {
		BooleanExpression expression = qClsStmt.loanAcctNo.eq(stmtParam.getContrNo());
		if(!CollectionUtils.isEmpty(stmtParam.getStmtNoList())){
			expression = expression.and(qClsStmt.stmtNo.in(stmtParam.getStmtNoList()));
		}
		if(StringUtils.isNotBlank(stmtParam.getRepayStatus())){
			expression = expression.and(qClsStmt.repayStatus.eq(stmtParam.getRepayStatus()));
		}
		
		return new JPAQueryFactory(em).selectFrom(qClsStmt).where(expression).fetch();
	}

	/**
	 * 账单查询
	 *
	 * @param loanAcctNos   合同号,必传
	 * @param stmtNos       账单
	 * @return
	 */
	public List<ClsStmt> findClsStmtPage(List<String> loanAcctNos, List<String> stmtNos) {
		BooleanBuilder booleanBuilder = new BooleanBuilder();
		booleanBuilder.and(qClsStmt.loanAcctNo.in(loanAcctNos));
		if (!CollectionUtils.isEmpty(stmtNos)) {
			booleanBuilder.and(qClsStmt.stmtNo.in(stmtNos));
		}
		return new JPAQueryFactory(em)
				.selectFrom(qClsStmt)
				.where(booleanBuilder)
				.orderBy(qClsStmt.pmtDueDate.desc())
				.fetch();
	}

	/**
	 * 根据合同号和期号查询ClsStmt表
	 * @param contrNo
	 * @param stmtNo
	 * @return
	 */
	public ClsStmt findClsStmtByCAndN(String contrNo, String stmtNo) {
		return new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.loanAcctNo.eq(contrNo).and(qClsStmt.stmtNo.eq(stmtNo))).fetchFirst();
	}

	/**
	 * 根据客户号和期号查询ClsStmt表
	 * @param uid
	 * @param stmtNo
	 * @return
	 */
	public ClsStmt findClsStmtByUidAndStmNo(String uid, String stmtNo) {
		return new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.uid.eq(uid).and(qClsStmt.stmtNo.eq(stmtNo))).fetchFirst();
	}

	/**
	 * 根据客户号和期号查询ClsStmt表
	 * @param uid
	 * @param stmtNos
	 * @return
	 */
	public List<ClsStmt> findClsStmtByUidAndStmNo(String uid, List<String> stmtNos) {
		return new JPAQueryFactory(em).selectFrom(qClsStmt).where(qClsStmt.uid.eq(uid).and(qClsStmt.stmtNo.in(stmtNos))).fetch();
	}

	/**
	 * 保存账单信息
	 * @return
	 */
	public void saveClsStmt(ClsStmt clsStmt) {
		rClsStmt.save(clsStmt);
	}

}
