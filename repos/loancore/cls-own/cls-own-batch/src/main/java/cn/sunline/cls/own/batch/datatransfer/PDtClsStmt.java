package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.QClsStmt;

/**
 * 数据迁移 
 * @author admin
 *
 */
public class PDtClsStmt implements ItemProcessor<LineItem<CasSGrayscaleClsStmt>, CasSGrayscaleClsStmt> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsStmt process(LineItem<CasSGrayscaleClsStmt> line) throws Exception {
		CasSGrayscaleClsStmt casStmt = line.getLineObject();
		logger.debug("loa_act_no --------------- " + casStmt.getLoa_act_no());

		QClsStmt qClsLoanDef = QClsStmt.clsStmt;
		ClsStmt clsLoanAcct = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef).where(qClsLoanDef.loanAcctNo.eq(casStmt.getLoa_act_no())).fetchOne();
		ClsStmt  stmt  = new ClsStmt();
		if(null != clsLoanAcct){
			stmt = clsLoanAcct;
		}
		stmt.setOrg("SHUHE");
		stmt.setStmtId(casStmt.getStm_id());
		stmt.setCustId(casStmt.getCst_id());
		stmt.setUid(casStmt.getUid());
		stmt.setLoanAcctNo(casStmt.getLoa_act_no());
		stmt.setStmtNo(casStmt.getStm_no());
		stmt.setStmtDate(casStmt.getStm_dte());
		stmt.setPmtDueDate(casStmt.getPmt_due_dte());
		stmt.setStmtStatus(casStmt.getStm_sts());
		stmt.setCreatedAt(casStmt.getCrt_at());
		stmt.setUpdatedAt(casStmt.getUpd_at());
		
		clsEm.persist(stmt);

		return null;
	}
}
