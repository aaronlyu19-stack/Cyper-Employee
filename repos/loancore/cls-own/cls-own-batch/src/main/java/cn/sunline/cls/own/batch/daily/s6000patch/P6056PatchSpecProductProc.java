package cn.sunline.cls.own.batch.daily.s6000patch;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanExt;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import cn.sunline.cls.own.batch.daily.SpecialProductProcessCommonService;
import cn.sunline.cls.param.def.ProductSub;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import org.springframework.util.ObjectUtils;
import java.util.Map;

/**
 * 特殊产品免息处理
 * -->在宽限期内没还款，将减免利息放入到当期利息ctd_int及sche_int中，并将调整利息致为0
 * -->全部是特殊的处理，不再放在公共的入账处理中，直接在此类中处理
 * @author yuyang
 */
public class P6056PatchSpecProductProc implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private SpecialProductProcessCommonService specialProductProcessCommonService;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		ClsLoan loan = info.getLoan();
		logger.debug("首期免息的特殊产品处理");
		logger.debug("billNo --------------- " + loan.getBillNo());
		//备用金
		processImprest(info, loan);
		//免息券
		processFreeCoupon(info, loan);
		return line;
	}

	/**
	 * 备用金处理逻辑
	 * @param info
	 * @param loan
	 */
	private void processImprest(LoanInfo info, ClsLoan loan){
		try{
			if (info.getProductSub().repayFreeIntInd == null
					|| !info.getProductSub().repayFreeIntInd.getBooleanValue()){
				return;
			}

			for(ClsTerm term : info.getTermMap().values()){

				if(!term.getTermStatus().isOverDue()) continue;

				// 没到宽限期的不处理
				if (!batchFacility.shouldProcess(term.getGraceDate())){
					continue;
				}
				//判断当前期数是否在追回分期内
				ProductSub productSub = info.getProductSub();
				if(specialProductProcessCommonService.jumpRetriveByTermNo(term.getTermNo(),productSub, loan.getLoanTerm())){
					continue;
				}
				// 利息处理
				specialProductProcessCommonService.procInt(info, loan, term);

				// 担保费处理
				specialProductProcessCommonService.procGuarFee(info, loan, term);
			}

		}catch (Exception e) {
			logger.error("首期免息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}

	}

	private void processFreeCoupon(LoanInfo info, ClsLoan loan){
		try{
			ClsLoanExt loanExt = info.getClsLoanExt();
			if (ObjectUtils.isEmpty(specialProductProcessCommonService.praseLoanExtBo(loanExt))){
				return;
			}
			for(ClsTerm term : info.getTermMap().values()){

				if(!SpecialProductProcessCommonService.FIRST_TREM.equals(term.getTermNo())){
					continue;
				}

				if(!term.getTermStatus().isOverDue()){
					continue;
				}
				// 没过宽限期的不处理
				if (!batchFacility.shouldProcess(term.getGraceDate())){
					continue;
				}
				//追回返现
				if (specialProductProcessCommonService.existRebateConfig(loanExt)){
					specialProductProcessCommonService.processRebateRevoke(info, term);
				}else {
					// 利息处理
					specialProductProcessCommonService.procFreeCouponInt(info, loan, term);

					// 担保费处理
					specialProductProcessCommonService.procFreeCouponGuarFee(info, loan, term);
				}
			}

		}catch (Exception e) {
			logger.error("首期免息作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}

	}

}
