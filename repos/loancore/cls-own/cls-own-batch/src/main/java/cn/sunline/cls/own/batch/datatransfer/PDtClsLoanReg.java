package cn.sunline.cls.own.batch.datatransfer;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanReg;
import cn.sunline.common.enums.Indicator;

/**
 * 数据迁移  ClsLoanReg
 * @author admin
 *
 */
public class PDtClsLoanReg implements ItemProcessor<LineItem<CasSGrayscaleClsLoanReg>, CasSGrayscaleClsLoanReg> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;
	
	@Override
	public CasSGrayscaleClsLoanReg process(LineItem<CasSGrayscaleClsLoanReg> line) throws Exception {
		CasSGrayscaleClsLoanReg casLoanReg = line.getLineObject();
		logger.debug("ClsLoanReg迁移，Loa_reg_id --------------- " + casLoanReg.getLoa_reg_id());
		QClsLoanReg qCasLoanReg = QClsLoanReg.clsLoanReg;
		ClsLoanReg clsLoanReg = new JPAQueryFactory(clsEm).select(qCasLoanReg).from(qCasLoanReg).where(qCasLoanReg.loanRegId.eq(casLoanReg.getLoa_reg_id())).fetchOne();
		ClsLoanReg loanReg  = new ClsLoanReg();
		if(null != clsLoanReg){
			loanReg = clsLoanReg;
		}
		loanReg.setOrg("SHUHE");
		loanReg.setLoanRegId(casLoanReg.getLoa_reg_id());
		loanReg.setCusOrderNo(casLoanReg.getCus_odr_no());
		loanReg.setExBizOrderId(casLoanReg.getEx_biz_odr_id());
		loanReg.setCustId(casLoanReg.getCst_id());
		loanReg.setUid(casLoanReg.getUid());
		loanReg.setLoanAcctNo(casLoanReg.getLoa_act_no());
		loanReg.setBillNo(casLoanReg.getBil_no());
		loanReg.setProductGroupCd(casLoanReg.getPrd_grp_cd());
		loanReg.setProductCd(casLoanReg.getPrd_cd());
		loanReg.setProductSubCd(casLoanReg.getPrd_sub_cd());
		loanReg.setLoanType(casLoanReg.getLoa_typ());
		loanReg.setLendingAmt(casLoanReg.getWdr_amt());//---------
		loanReg.setLoanPrin(casLoanReg.getWdr_amt());
		loanReg.setWithdrawAmt(casLoanReg.getWdr_amt());
		loanReg.setRepayMethod(casLoanReg.getRpy_mtd());
		loanReg.setLoanAction(casLoanReg.getLoa_act());
		loanReg.setActionDate(casLoanReg.getAct_dte());
		loanReg.setLoanRegStatus(casLoanReg.getLoa_reg_sts());
		loanReg.setSetupDate(casLoanReg.getSet_up_dte());
		loanReg.setBank(casLoanReg.getBnk());
		loanReg.setAssetId(casLoanReg.getAst_id());
		loanReg.setLendFundId(casLoanReg.getLnd_fud_id());
		loanReg.setOptMemo(casLoanReg.getOpt_mom());
		loanReg.setBusinessType(casLoanReg.getBiz_typ());
		loanReg.setTxnFeeAmt(BigDecimal.ZERO);
		loanReg.setIsNeedAudit(Indicator.N);
		loanReg.setCreatedAt(casLoanReg.getCrt_at());
		loanReg.setCreatedBy("MIGRATION");
		loanReg.setUpdatedAt(casLoanReg.getUpd_at());
		loanReg.setUpdatedBy("MIGRATION");
		
		clsEm.persist(loanReg);

		return null;
	}
}