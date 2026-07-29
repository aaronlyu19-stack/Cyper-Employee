package cn.sunline.cls.base.facility.posting;

import java.text.MessageFormat;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.util.KcNumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.joda.time.Months;
import org.joda.time.Years;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.AgingChgMode;
import cn.sunline.cls.param.enums.AgingType;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.KC;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 账龄计算
 * 
 * @author yuyang
 */
@Component
public class AgeCodeManager{
	private Logger logger = LoggerFactory.getLogger(getClass());

	private static final int AGE_CD_HST_LENGTH = 36;
	private static final String AGE_CD_0 = "0";

	@Autowired
	private BlockCodeManager blockCodeManager;
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	/**
	 * 账龄计算
	 * 
	 * @param info
	 */
	public void updateAgeCode(LoanInfo info, AgingChgMode mode) {
		logger.debug("计算借据[{}]账龄，逾期账龄为[{}],逾期日期[{}]", info.getLoan().getBillNo(), info.getLoan().getAgeCd(), info.getLoan().getOverDueDate() == null ? null : KC.date.format(info.getLoan().getOverDueDate(),KC.datetimePattern.DATE));
		ClsLoan loan = info.getLoan();
		// 原账龄
		int origAgeCd = Integer.parseInt(loan.getAgeCd());
		// 新账龄
		int newAgeCd = 0;
		
		CycleType cycleType = info.getProduct().cycleTypeMap.get(info.getLoan().getRepayMethod());
		AgingType agingType = loan.getAgingType();
		
		DateTime nowDate = new DateTime(info.getProcessDate());
		if(!info.isBatch()) {
			// 不是批量 -1， 应该是xfr前-1
			nowDate = nowDate.minusDays(1);
		}
		DateTime agingDate = null;
		
		
		// loan上信息更新不及时 需要遍历term
		for (ClsTerm term : info.getTermMap().values()) {
			if(term.getTermStatus().isOverDue()) {
				// 未还清
				if(agingType == AgingType.G && KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getGraceDate()) >= 0) {
					agingDate = new DateTime(term.getGraceDate());
					break;
				} else if( KC.date.truncatedDateCompareTo(info.getProcessDate(), term.getPmtDueDate()) >= 0) {
					// pmtDueDate、cycleDate 不区分
					agingDate = new DateTime(term.getPmtDueDate());
					break;
				}
			}
			if(term.getTermStatus() == TermStatus.U) {
				break;
			}
		}
		
		if(agingDate != null ){
			int periodNo = 0;
			
			switch (cycleType) {
			case D:
				periodNo = Days.daysBetween(agingDate, nowDate).getDays();
				break;
			case M:
			case A:
				periodNo = Months.monthsBetween(agingDate, nowDate).getMonths();
				break;
			case Y:
				periodNo = Years.yearsBetween(agingDate, nowDate).getYears();
				break;
				
			default:
				RespCode.E_002.exception("未知产品周期类型" + cycleType);
			}
			
			newAgeCd = periodNo/loan.getCycleInterval() + 1;
			if(newAgeCd > 9){
				newAgeCd = 9;
			}
			logger.debug("间隔类型[{}]，间隔数值[{}]，间隔期数[{}]，新账龄[{}]", cycleType, loan.getCycleInterval(), periodNo, newAgeCd);
		}
		
		int termAgeCd = newAgeCd;
		for (ClsTerm term : info.getTermMap().values()) {
			if(KcNumberUtils.gtZero(term.getDueBal())){
				term.setAgeCd(String.valueOf(termAgeCd));
				if(termAgeCd > 0){
					termAgeCd--;
				}
			} else {
				term.setAgeCd(AGE_CD_0);
			}
		}
		
		// 更新账龄及锁定码
		if (origAgeCd != newAgeCd){
			// 设置新账龄
			this.updateAgeCdHst(loan);
			loan.setAgeCd(String.valueOf(newAgeCd));
			
			if(newAgeCd > Integer.parseInt(loan.getAgeCdMax())){
				loan.setAgeCdMax(String.valueOf(newAgeCd));
			}
			
			// 设置最后账龄提升日期
			if(newAgeCd > origAgeCd){
				loan.setLastAgingDate(info.getProcessDate());
			}
			
			// 设置新锁定码
			String newBlockCode = loan.getBlockCode();
			// 判断原账龄是否是拖欠, 如果是则remove掉原先的锁定码
			if(origAgeCd >0){
				newBlockCode = blockCodeManager.removeBlockCode(newBlockCode, String.valueOf(origAgeCd));
			}
			
			// 判断新账龄是否需要上锁定码, 如果需要上, 则增加锁定码
			if(newAgeCd >0){
				newBlockCode = blockCodeManager.addBlockCode(newBlockCode, String.valueOf(newAgeCd));
			}
			
			loan.setBlockCode(newBlockCode);
			
			//4.2.2版本新增 账龄改变保存历史
			this.saveLoanAgeHst(loan, mode, String.valueOf(newAgeCd), String.valueOf(origAgeCd), info.getProcessDate());
		} else if(mode == AgingChgMode.C) {
			// 周期日不管是否变动都需要出账龄历史
			this.saveLoanAgeHst(loan, mode, String.valueOf(newAgeCd), String.valueOf(origAgeCd), info.getProcessDate());
		}
		
	}


	/**
	 * 期供账龄复位
	 * 
	 * @param term
	 */
	public void resetAgeCode(ClsTerm term){
		term.setAgeCd(AGE_CD_0);
	}
	
	/**
	 * 保存账龄历史
	 * @author chenpengyu 13526652680
	 * 2017年7月11日 下午3:26:58
	 */
	public void saveLoanAgeHst(ClsLoan loan, AgingChgMode mode, String newAgeCd, String origAgeCd, Date processDate) {
		ClsLoanAgeHst hst = new ClsLoanAgeHst();
		hst.setOrg(loan.getOrg());
		hst.setAgingChgMode(mode);
		hst.setCustId(loan.getCustId());
		hst.setLoanAcctNo(loan.getLoanAcctNo());
		hst.setBillNo(loan.getBillNo());
		hst.setAgeCd(newAgeCd);
		hst.setAgeCdLast(origAgeCd);
		if(mode == AgingChgMode.C) {
			// 账单日 记录账期信息
			if(KC.date.truncatedDateCompareTo(processDate, loan.getExpireDate()) >= 0) {
				hst.setMemo(MessageFormat.format("账期 {0}/{1}", loan.getTermNo(), loan.getLoanTerm()));
			} else {
				hst.setMemo(MessageFormat.format("账期 {0}/{1}", loan.getTermNo() - 1, loan.getLoanTerm()));
			}
		}
		hst.setSetupDate(processDate);
		em.persist(hst);
	}
	
	
	/**
	 * 更新账龄历史信息
	 * 
	 * @param loan
	 */
	public void updateAgeCdHst(ClsLoan loan){
		loan.setAgeCdLast(loan.getAgeCd());
		String origHst = StringUtils.defaultString(loan.getAgeCdHst());
		
		if(origHst.length() < AGE_CD_HST_LENGTH){
			loan.setAgeCdHst(loan.getAgeCd() + origHst);
		}else{
			loan.setAgeCdHst(loan.getAgeCd() + origHst.substring(0, AGE_CD_HST_LENGTH-1));
		}
	}
	
}
