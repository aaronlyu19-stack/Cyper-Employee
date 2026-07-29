package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanAccount;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanAcct;
import cn.sunline.common.enums.Indicator;

/**
 * 数据迁移 
 * @author admin
 *
 */
public class PDtClsLoanAccount implements ItemProcessor<LineItem<CasSGrayscaleClsLoanAccount>, CasSGrayscaleClsLoanAccount> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsLoanAccount process(LineItem<CasSGrayscaleClsLoanAccount> line) throws Exception {
		CasSGrayscaleClsLoanAccount casLoanAccount = line.getLineObject();
		logger.debug("loa_act_no --------------- " + casLoanAccount.getLoa_act_no());
		QClsLoanAcct qLoanacct = QClsLoanAcct.clsLoanAcct;
		ClsLoanAcct clsLoanAcct = new JPAQueryFactory(clsEm).select(qLoanacct).from(qLoanacct).where(qLoanacct.loanAcctNo.eq(casLoanAccount.getLoa_act_no())).fetchOne();
		ClsLoanAcct acct = new ClsLoanAcct();
		if(null != clsLoanAcct){
			acct = clsLoanAcct;
		}
		acct.setOrg("SHUHE");
		acct.setCustId(casLoanAccount.getCst_id());
		acct.setUid(casLoanAccount.getUid());
		acct.setLoanAcctNo(casLoanAccount.getLoa_act_no());
		acct.setProductGroupCd(casLoanAccount.getPrd_grp_cd());
		acct.setProductGroupType(casLoanAccount.getPrd_grp_typ());
		acct.setSetupDate(casLoanAccount.getSet_up_dte());
		acct.setStmtDay(casLoanAccount.getStm_day());
		acct.setIsValid(Indicator.Y);
		acct.setNextStmtDate(casLoanAccount.getNxt_mon_1st_day());
		acct.setLastStmtDate(casLoanAccount.getLst_mon_1st_day());
		acct.setApplyDate(casLoanAccount.getApl_dte());
		acct.setPmtDay(casLoanAccount.getPmt_day());
		acct.setChannel(casLoanAccount.getChl());
		acct.setCreatedAt(casLoanAccount.getCrt_at());
		acct.setUpdatedAt(casLoanAccount.getUpd_at());
		
		clsEm.persist(acct);

		return null;
	}
}
