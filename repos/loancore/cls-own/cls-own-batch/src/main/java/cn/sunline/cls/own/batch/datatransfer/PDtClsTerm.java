package cn.sunline.cls.own.batch.datatransfer;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;

/**
 * 数据迁移  ClsTerm
 * @author admin
 *
 */
public class PDtClsTerm implements ItemProcessor<LineItem<CasSGrayscaleClsTerm>, CasSGrayscaleClsTerm> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default") 
	private EntityManager clsEm;

	@Override
	public CasSGrayscaleClsTerm process(LineItem<CasSGrayscaleClsTerm> line) throws Exception {
		CasSGrayscaleClsTerm casTerm = line.getLineObject();
		logger.debug("casTerm迁移，termId --------------- " + casTerm.getTrm_id());
		
		QClsTerm qClsTerm = QClsTerm.clsTerm;
		ClsTerm clsTerm = new JPAQueryFactory(clsEm).select(qClsTerm).from(qClsTerm).where(qClsTerm.termId.eq(casTerm.getTrm_id())).fetchOne();
		ClsTerm term  = new ClsTerm();
		if(null != clsTerm){
			term = clsTerm;
		}
		
		term.setOrg("SHUHE");
		term.setTermId(casTerm.getTrm_id());
		term.setLoanRegId(casTerm.getLoa_reg_id());
		term.setCustId(casTerm.getCst_id());
		term.setLoanAcctNo(casTerm.getLoa_act_no());
		term.setUid(casTerm.getUid());
		term.setStmtNo(casTerm.getStm_no());
		term.setBillNo(casTerm.getBil_no());
		term.setProductCd(casTerm.getPrd_cd());
		term.setProductSubCd(casTerm.getPrd_sub_cd());
		term.setTermType(casTerm.getTrm_typ());
		term.setTermNo(casTerm.getTrm_no());
		term.setPmtDueDate(casTerm.getPmt_due_dte());
		term.setGraceDate(casTerm.getGrc_dte());
		term.setTermStatus(casTerm.getTrm_sts());
		term.setAgeCd(casTerm.getAge_cd());
		term.setOverdueDays(casTerm.getOve_due_day());
		term.setDueBal(casTerm.getDue_bal());
		term.setOrigSchdPrin(casTerm.getOri_sch_prc());
		term.setOrigSchdInt(casTerm.getOri_sch_int());
		term.setOrigSchdGuarFee(casTerm.getOri_sch_grt_fee());
		term.setOrigSchdAmt(casTerm.getOri_sch_amt());
		term.setSchdPrin(casTerm.getSch_prc());
		term.setSchdInt(casTerm.getSch_int());
		term.setSchdLoanServFee(BigDecimal.ZERO);
		term.setSchdTermServFee(BigDecimal.ZERO);
		term.setOrigSchdGuarFee(casTerm.getOri_sch_grt_fee());
		term.setSchdTermFee(BigDecimal.ZERO);
		term.setSchdAmt(casTerm.getSch_amt());
		term.setCtdPrin(casTerm.getCtd_prc());
		term.setPastPrin(BigDecimal.ZERO);
		term.setCtdInt(casTerm.getCtd_int());
		term.setAcruInt(BigDecimal.ZERO);
		term.setCtdIntDelay(BigDecimal.ZERO);
		term.setAcruIntDelay(BigDecimal.ZERO);
		term.setCtdPen(casTerm.getCtd_pen());
		term.setAcruPen(BigDecimal.ZERO);
		term.setCtdPenPurpose(BigDecimal.ZERO);
		term.setAcruPenPurpose(BigDecimal.ZERO);
		term.setCtdComp(casTerm.getCtd_cmp());
		term.setAcruComp(BigDecimal.ZERO);
		term.setCtdMulctFee(BigDecimal.ZERO);
		term.setCtdLateFee(casTerm.getCtd_lte_fee());
		term.setCtdTxnFee(BigDecimal.ZERO);
		term.setCtdLoanServFee(BigDecimal.ZERO);
		term.setCtdTermServFee(BigDecimal.ZERO);
		term.setCtdGuaranteeFee(casTerm.getCtd_grt_fee());
		term.setCtdTermFee(BigDecimal.ZERO);
		
		// 优惠信息
		term.setCoupPrin(BigDecimal.ZERO);
		term.setCoupInt(casTerm.getCou_int());
		term.setCoupGuarFee(casTerm.getCou_grt_fee());
		term.setCoupAmt(casTerm.getCou_amt());
		
		//减免信息
		term.setWavInt(BigDecimal.ZERO);
		term.setWavPen(BigDecimal.ZERO);
		term.setWavComp(BigDecimal.ZERO);
		term.setWavMulctFee(BigDecimal.ZERO);
		term.setWavLateFee(BigDecimal.ZERO);
		term.setWavTxnFee(BigDecimal.ZERO);
		term.setWavLoanServFee(BigDecimal.ZERO);
		term.setWavTermServFee(BigDecimal.ZERO);
		term.setWavGuaranteeFee(BigDecimal.ZERO);
		term.setWavTermFee(BigDecimal.ZERO);
		term.setWavAmt(BigDecimal.ZERO);
		
		// 累计信息
		term.setTotInt(casTerm.getTtl_int());
		term.setTotPen(casTerm.getTtl_pen());
		term.setTotComp(casTerm.getTtl_cmp());
		term.setTotMulctFee(BigDecimal.ZERO);
		term.setTotLateFee(casTerm.getTtl_lte_fee());
		term.setTotTxnFee(BigDecimal.ZERO);
		
		//在途信息
		term.setTransitInt(BigDecimal.ZERO);
		term.setTransitIntDelay(BigDecimal.ZERO);
		term.setTransitPen(BigDecimal.ZERO);
		term.setTransitPenPurpose(BigDecimal.ZERO);
		term.setTransitComp(BigDecimal.ZERO);
		term.setTransitMulctFee(BigDecimal.ZERO);
		term.setTransitLateFee(BigDecimal.ZERO);
		
		// 计提信息
		term.setAcctingInt(BigDecimal.ZERO);
		
		term.setSetupDate(casTerm.getSet_up_dte());
		term.setPaidOutDate(casTerm.getPad_out_dte());
		
		// 利率信息
		term.setIntRate(BigDecimal.ZERO);
		term.setAcctingPen(BigDecimal.ZERO);
		term.setPenRate(BigDecimal.ZERO);
		term.setPenUpRate(BigDecimal.ZERO);
		term.setPenPurposeRate(BigDecimal.ZERO);
		term.setCompRate(BigDecimal.ZERO);
		
		term.setHstMaxOverdueStage(casTerm.getHst_max_ovd_stg());
		term.setOverDueStage(casTerm.getOve_due_stg());
		
		// 调整信息
		term.setAdjPrin(casTerm.getAdj_prc());
		term.setAdjInt(casTerm.getAdj_int());
		term.setAdjPen(casTerm.getAdj_pen());
		term.setAdjGuarFee(casTerm.getAdj_grt_fee());
		term.setAdjComp(casTerm.getAdj_cmp());
		term.setAdjPreFee(casTerm.getAdj_pre_fee());
		
		// 应还信息
		term.setSchdTotalPrin(casTerm.getSch_ttl_prc());
		term.setSchdTotalInt(casTerm.getSch_ttl_int());
		term.setSchdTotalGuarFee(casTerm.getSch_ttl_grt_fee());
		term.setSchdTotalPen(casTerm.getSch_ttl_pen());
		term.setSchdTotalComp(casTerm.getSch_ttl_cmp());
		term.setSchdTotalLateFee(casTerm.getSch_ttl_lte_fee());
		term.setSchdTotalPreFee(casTerm.getSch_ttl_pre_fee());
		
		// 已还信息
		term.setPaidPrin(casTerm.getPad_prc());
		term.setPaidInt(casTerm.getPad_int());
		term.setPaidPen(casTerm.getPad_pen());
		term.setPaidMulctFee(BigDecimal.ZERO);
		term.setPaidLateFee(casTerm.getPad_lte_fee());
		term.setPaidTxnFee(BigDecimal.ZERO);
		term.setPaidComp(casTerm.getPad_cmp());
		term.setPaidLoanServFee(BigDecimal.ZERO);
		term.setPaidTermServFee(BigDecimal.ZERO);
		term.setPaidGuaranteeFee(casTerm.getPad_grt_fee());
		term.setPaidTermFee(BigDecimal.ZERO);
		term.setPaidPreFee(casTerm.getPad_pre_fee());
		term.setPaidAmt(casTerm.getPad_amt());
		
		// 未还信息
		term.setUnpaidPrin(casTerm.getNpd_prc());
		term.setUnpaidInt(casTerm.getNpd_int());
		term.setUnpaidGuarFee(casTerm.getNpd_grt_fee());
		term.setUnpaidPen(casTerm.getNpd_pen());
		term.setUnpaidComp(casTerm.getNpd_cmp());
		term.setUnpaidLateFee(casTerm.getNpd_lte_fee());
		term.setUnpaidPreFee(casTerm.getNpd_pre_fee());
		
		term.setDeductType(casTerm.getDdt_typ());
		
		term.setCreatedAt(casTerm.getCrt_at());
		term.setCreatedBy("MIGRATION");
		term.setUpdatedAt(casTerm.getUpd_at());
		term.setUpdatedBy("MIGRATION");
		
		clsEm.persist(term);

		return null;
	}
}
