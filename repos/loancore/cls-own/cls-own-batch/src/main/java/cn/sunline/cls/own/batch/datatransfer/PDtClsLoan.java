package cn.sunline.cls.own.batch.datatransfer;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.param.enums.AgingType;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.UnmemoStatus;
import cn.sunline.common.enums.Indicator;

/**
 * 数据迁移 
 * @author admin
 *
 */
public class PDtClsLoan implements ItemProcessor<LineItem<CasSGrayscaleClsLoan>, CasSGrayscaleClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsLoan process(LineItem<CasSGrayscaleClsLoan> line) throws Exception {
		CasSGrayscaleClsLoan casLoan = line.getLineObject();
		logger.debug("billNo --------------- " + casLoan.getBil_no());
		
		QClsLoan qCasLoan = QClsLoan.clsLoan;
		ClsLoan clsLoan = new JPAQueryFactory(clsEm).select(qCasLoan).from(qCasLoan).where(qCasLoan.billNo.eq(casLoan.getBil_no())).fetchOne();
		ClsLoan loan  = new ClsLoan();
		if(null != clsLoan){
			loan = clsLoan;
		}
		loan.setOrg("SHUHE");
		loan.setBillNo(casLoan.getBil_no());
		loan.setLoanAcctNo(casLoan.getLoa_act_no());
		loan.setUid(casLoan.getUid());
		loan.setCusOrderNo(casLoan.getCus_odr_no());
		loan.setCustId(casLoan.getCst_id());
		loan.setExBizOrderId(casLoan.getEx_biz_odr_id());;
		loan.setLoanRegId(casLoan.getLoa_reg_id());
		loan.setProductGroupCd(casLoan.getPrd_grp_cd());
		loan.setProductCd(casLoan.getPrd_cd());
		loan.setProductSubCd(casLoan.getPrd_sub_cd());
		loan.setLoanType(casLoan.getLoa_typ());
		loan.setLoanTerm(casLoan.getLoa_trm());
		loan.setInitTerm(casLoan.getIni_trm());
		loan.setLoanPrin(casLoan.getLoa_prc());
		loan.setLoanOrigPrin(casLoan.getLoa_ori_prc());
		loan.setRepayMethod(casLoan.getRpy_mtd());
		loan.setLendingDate(casLoan.getWdr_dte());
		loan.setWithdrawDate(casLoan.getWdr_dte());
		loan.setLendingAmt(casLoan.getWdr_amt());
		loan.setWithdrawAmt(casLoan.getWdr_amt());
		loan.setLoanServFee(BigDecimal.ZERO);
		loan.setTermServFee(BigDecimal.ZERO);
		loan.setGuaranteeFee(casLoan.getGrt_fee());
		loan.setTermFee(BigDecimal.ZERO);
		loan.setTermNo(casLoan.getTrm_no());
		loan.setPaidOutTermNo(casLoan.getPad_out_trm_no());
		loan.setXfrOutPrin(casLoan.getXfr_out_prc());
		loan.setCycleDay(casLoan.getCyc_day());
		loan.setCycleInterval(casLoan.getCyc_itv());
		loan.setNextCycleDate(casLoan.getNxt_cyc_dte());
		loan.setPmtDueDate(casLoan.getPmt_due_dte());
		loan.setGraceDate(casLoan.getGrc_dte());
		loan.setOverDueDate(casLoan.getOve_due_dte());
		loan.setOverdueDays(casLoan.getOve_due_day());
		loan.setOverDueTerm(casLoan.getOve_due_trm());
		loan.setOverDuePrin(casLoan.getOve_due_prc());
		loan.setOverDueInt(casLoan.getOve_due_int());
		loan.setOverDuePen(casLoan.getOve_due_pen());
		loan.setOverDueComp(casLoan.getOve_due_cmp());
		loan.setOverDueMulctFee(BigDecimal.ZERO);
		loan.setOverDueTxnFee(BigDecimal.ZERO);
		loan.setOverDueLoanServFee(BigDecimal.ZERO);
		loan.setOverDueTermServFee(BigDecimal.ZERO);
		loan.setOverDueFee(BigDecimal.ZERO);
		
		loan.setOverDueLateFee(casLoan.getOve_due_lte_fee());
		loan.setOverDueGuaranteeFee(casLoan.getOve_due_grt_fee());
		loan.setOverDueAmt(casLoan.getOve_due_amt());
		loan.setCtdPaidAmt(BigDecimal.ZERO);
		
		loan.setPaidPrin(casLoan.getPad_prc());
		loan.setPaidInt(casLoan.getPad_int());
		loan.setPaidPen(casLoan.getPad_pen());
		loan.setPaidComp(casLoan.getPad_cmp());
		loan.setPaidMulctFee(BigDecimal.ZERO);
		loan.setPaidTxnFee(BigDecimal.ZERO);
		loan.setPaidLoanServFee(BigDecimal.ZERO);
		loan.setPaidTermServFee(BigDecimal.ZERO);
		loan.setPaidTermFee(BigDecimal.ZERO);
		
		loan.setPaidLateFee(casLoan.getPad_lte_fee());
		loan.setPaidGuaranteeFee(casLoan.getPad_grt_fee());
		loan.setPaidPreFee(casLoan.getPad_pre_fee());
		loan.setPaidAmt(casLoan.getPad_amt());
		loan.setTotInt(BigDecimal.ZERO);
		loan.setTotPen(BigDecimal.ZERO);
		loan.setTotComp(BigDecimal.ZERO);
		loan.setTotMulctFee(BigDecimal.ZERO);
		loan.setTotTxnFee(BigDecimal.ZERO);
		loan.setTotLateFee(BigDecimal.ZERO);
		loan.setLoanStatus(casLoan.getLoa_sts());
		loan.setLoanStatusHst(null);
		loan.setFiveTier(casLoan.getFiv_tie());
		loan.setFiveTierAuto(casLoan.getFiv_tie_aut());
		loan.setFiveTierManual(casLoan.getFiv_tie_man());
		loan.setBlockCode(casLoan.getBlc_cde());
		loan.setAgeCd(casLoan.getAge_cd());
		loan.setAgeCdLast("0");
		loan.setAgeCdMax(casLoan.getAge_cd_max());
		loan.setAgeCdHst(null);
		loan.setAgingType(AgingType.P);
		loan.setNextAgingDate(casLoan.getNxt_age_dte());
		loan.setLastCycleDate(casLoan.getLst_cyc_dte());
		loan.setLastLoanAction(casLoan.getLst_loa_act());
		loan.setLastActionDate(casLoan.getLst_act_dte());
		loan.setLastDdAmt(BigDecimal.ZERO);
		loan.setLastAgingDate(casLoan.getWdr_dte());
		
		
		loan.setLastRepayDate(casLoan.getLst_rpy_dte());
		loan.setSetupDate(casLoan.getSet_up_dte());
		loan.setExpireDate(casLoan.getExp_dte());
		loan.setInitExpireDate(casLoan.getIni_exp_dte());
		loan.setPaidOutDate(casLoan.getPad_out_dte());
		loan.setAdvRepayPrin(BigDecimal.ZERO);
		loan.setReturnAmt(casLoan.getRtn_amt());
		loan.setReturnCnt(0);
		loan.setCollectCnt(0);
		loan.setCycleChangeCnt(0);
		loan.setIntRatePeriod(RatePeriod.Y);
		loan.setIntRate(casLoan.getInt_rat());
		loan.setPenRadix(BucketRadix.CTD_PRIN);
		loan.setPenRatePeriod(RatePeriod.Y);
		loan.setPenRate(BigDecimal.ZERO);
		loan.setPenPurposeRate(BigDecimal.ZERO);
		loan.setCompRatePeriod(RatePeriod.Y);
		loan.setCompRate(BigDecimal.ZERO);
		loan.setIsJointLoan(Indicator.N);
		loan.setUnmemoStatus(UnmemoStatus.N);
		loan.setBank(casLoan.getBnk());
		loan.setAssetId(casLoan.getAst_id());
		loan.setLendFundId(casLoan.getLnd_fud_id());
		loan.setCurrRefundAmt(casLoan.getCur_rfd_amt());
		loan.setSchRefundAmt(casLoan.getSch_rfd_amt());
//		loan.setTotRefundAmt(casLoan.getTtl_rfg_amt());
		loan.setTotCompensateRefund(casLoan.getTtl_cms_rfd());
		loan.setOverDueStage(casLoan.getOve_due_stg());
//缺少上一日逾期阶段	LAST_OVER_DUE_STAGE	lst_ove_due_stg字段		
		
		
		
		loan.setBankCardId(casLoan.getBnk_crd_id());
		loan.setBusinessType(casLoan.getBiz_typ());
		loan.setRiskIntRate(casLoan.getRsk_int_rat());
		loan.setFundDepIntRate(casLoan.getFud_dep_int_rat());
		loan.setFundCostIntRate(casLoan.getFud_cst_int_rat());
		loan.setCreatedAt(casLoan.getCrt_at());
		loan.setUpdatedAt(casLoan.getUpd_at());
		clsEm.persist(loan);

		return null;
	}
}
