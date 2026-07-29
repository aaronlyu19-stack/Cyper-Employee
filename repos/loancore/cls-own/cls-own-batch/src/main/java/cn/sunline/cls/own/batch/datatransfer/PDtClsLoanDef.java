package cn.sunline.cls.own.batch.datatransfer;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoanDef;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.LoanFeeMethod;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.common.enums.Indicator;

/**
 * 数据迁移 
 * @author admin
 *
 */
public class PDtClsLoanDef implements ItemProcessor<LineItem<CasSGrayscaleClsLoanDef>, CasSGrayscaleClsLoanDef> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsLoanDef process(LineItem<CasSGrayscaleClsLoanDef> line) throws Exception {
		CasSGrayscaleClsLoanDef casDef = line.getLineObject();
		logger.debug("Loa_reg_id --------------- " + casDef.getLoa_reg_id());
		QClsLoanDef qClsLoanDef = QClsLoanDef.clsLoanDef;
		ClsLoanDef clsLoanDef = new JPAQueryFactory(clsEm).select(qClsLoanDef).from(qClsLoanDef).where(qClsLoanDef.loanRegId.eq(casDef.getLoa_reg_id())).fetchOne();
		ClsLoanDef  loanDef  = new ClsLoanDef();
		if(null != clsLoanDef){
			loanDef = clsLoanDef;
		}
		loanDef.setOrg("SHUHE");
		loanDef.setExBizOrderId(casDef.getEx_biz_odr_id());
		loanDef.setCustId(casDef.getCst_id());
		loanDef.setUid(casDef.getUid());
		loanDef.setLoanAcctNo(casDef.getLoa_act_no());
		loanDef.setBillNo(casDef.getBil_no());
		loanDef.setLoanRegId(casDef.getLoa_reg_id());
		loanDef.setProductGroupCd(casDef.getPrd_grp_cd());
		loanDef.setProductCd(casDef.getPrd_cd());
		loanDef.setProductSubCd(casDef.getPrd_sub_cd());
		loanDef.setLoanTerm(casDef.getLoa_trm());
		loanDef.setCycleInterval(casDef.getCyc_itv());
		loanDef.setWithdrawAmt(casDef.getWdr_amt());
		loanDef.setRepayMethod(casDef.getRpy_mtd());
		loanDef.setIntRatePeriod(casDef.getInt_rat_per());
		loanDef.setIntRate(casDef.getBse_rat());
		
		loanDef.setFloatRate(BigDecimal.ZERO);
		loanDef.setPenRadix(BucketRadix.OVER_DUE_PRIN);
		loanDef.setPenRatePeriod(RatePeriod.Y);
		loanDef.setPenRate(BigDecimal.ZERO);
		loanDef.setPenUpRate(BigDecimal.ZERO);
		loanDef.setPenPurposeRate(BigDecimal.ZERO);
		loanDef.setCompRatePeriod(RatePeriod.Y);
		loanDef.setCompRate(BigDecimal.ZERO);
		loanDef.setLoanServFeeMethod(LoanFeeMethod.F);
		loanDef.setLoanServFeeRadix(BucketRadix.WITHDRAW_AMT);
		loanDef.setLoanServFeeRate(BigDecimal.ZERO);
		loanDef.setLoanServFeeVal(BigDecimal.ZERO);
		loanDef.setTermServFeeMethod(LoanFeeMethod.T);
		loanDef.setTermServFeeRadix(BucketRadix.WITHDRAW_AMT);
		loanDef.setTermServFeeRate(BigDecimal.ZERO);
		loanDef.setTermServFeeVal(BigDecimal.ZERO);
		loanDef.setGuaranteeFeeMethod(LoanFeeMethod.T);
		loanDef.setGuaranteeFeeRadix(BucketRadix.WITHDRAW_AMT);
		loanDef.setGuaranteeFeeRate(BigDecimal.ZERO);
		loanDef.setGuaranteeFeeVal(BigDecimal.ZERO);
		loanDef.setIsJointLoan(Indicator.N);
		
		loanDef.setRiskIntRate(casDef.getRsk_int_rat());
		loanDef.setFundDepIntRate(casDef.getFud_dep_int_rat());
		loanDef.setFundCostIntRate(casDef.getFud_cst_int_rat());
		loanDef.setCreatedAt(casDef.getCrt_at());
		loanDef.setUpdatedAt(casDef.getUpd_at());
		
		clsEm.persist(loanDef);

		return null;
	}
}
