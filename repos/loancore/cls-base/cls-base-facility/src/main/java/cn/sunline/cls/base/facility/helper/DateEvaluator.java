package cn.sunline.cls.base.facility.helper;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;

import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.AgingType;
import cn.sunline.cls.param.enums.CycleAdjType;
import cn.sunline.cls.param.enums.CycleType;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.KC;
import cn.sunline.common.exception.ProcessException;
import org.springframework.util.CollectionUtils;

/**
 * loan的日期计算
 * 
 * @author yuyang
 */
@Component
public class DateEvaluator {
	
	private static final String CYCLE_TYPE_ERROR = "周期类型异常: ";
	private static final String CYCLE_ADJ_TYPE_ERROR = "结息日月末调整类型异常: ";
	private static final String PMT_DUE_DAY_TYPE_ERROR = "还款日调整类型异常: ";
	private static final String CAL_LOAN_EXPIREDATE_ERROR = "计算借据过期时间异常: ";
	
	
	/**
	 * 获取结息日
	 * 
	 * @param withdrawDate
	 * @param product
	 * @return
	 */
	public Integer getCycleDay(Date withdrawDate, RepayMethod repayMethod, Product product){
		DateTime cycleDate = new DateTime(withdrawDate);
		int cycleDay = cycleDate.getDayOfMonth();
		
		if(cycleDay <=28){
			return cycleDay;
		}
		
		CycleAdjType cycleAdjType = product.cycleAdjTypeMap.get(repayMethod);
		if (cycleAdjType != null) {
			Integer cycleAdjValue = product.cycleAdjValueMap.get(repayMethod);
			switch (cycleAdjType) {
			case T:
				break;
			case A:
				cycleDay = cycleDate.minusDays(cycleAdjValue).getDayOfMonth();
				break;
			case D:
				cycleDay = cycleDate.plusDays(cycleAdjValue).getDayOfMonth();
				break;
			case S:
			case N:
				cycleDay = cycleAdjValue;
				break;
			default:
				throw new IllegalArgumentException(CYCLE_ADJ_TYPE_ERROR +cycleAdjType);
			}
		}
		return cycleDay;
	}
	
	
	/**
	 * 获取结息日
	 * 
	 * @param withdrawDate
	 * @param product
	 * @return
	 */
	public Integer getCycleDay(Date withdrawDate, Product product){
		DateTime cycleDate = new DateTime(withdrawDate);
		int cycleDay = cycleDate.getDayOfMonth();
		if(cycleDay <=28){
			return cycleDay;
		}
		CycleAdjType cycleAdjType = product.cycleAdjType;
		if (cycleAdjType != null) {
			Integer cycleAdjValue = product.cycleAdjValue;
			switch (cycleAdjType) {
			case T:
				break;
			case A:
				cycleDay = cycleDate.minusDays(cycleAdjValue).getDayOfMonth();
				break;
			case D:
				cycleDay = cycleDate.plusDays(cycleAdjValue).getDayOfMonth();
				break;
			case S:
			case N:
				cycleDay = cycleAdjValue;
				break;
			default:
				throw new IllegalArgumentException(CYCLE_ADJ_TYPE_ERROR +cycleAdjType);
			}
		}
		return cycleDay;
	}
	
	
	/**
	 * 计算下一到期还款日期
	 * 
	 * @param nextCycleDate
	 * @param product
	 * @return
	 */
	public Date getPmtDueDate(Date nextCycleDate, Product product){
		DateTime pmtDueDate = new DateTime(nextCycleDate);
		if (product.pmtDueDayType != null) {
			switch (product.pmtDueDayType){
			case C:
				break;
//			case D:
//				DateTime cycleDate = new DateTime(nextCycleDate);
//				pmtDueDate = pmtDueDate.plusDays(product.pmtDueDayValue);
//				// 若还款日<=当月28日, 不做额外处理
//				if(cycleDate.getMonthOfYear()==pmtDueDate.getMonthOfYear() && pmtDueDate.getDayOfMonth() <=28){
//					break;
//				}
//				
//				// 若还款日跳过月末
//				if(product.pmtDueDaySkip.getValue()){
//					int day = cycleDate.getDayOfMonth() +product.pmtDueDayValue -28;
//					pmtDueDate = cycleDate.plusMonths(1);
//					pmtDueDate = pmtDueDate.dayOfMonth().setCopy(day);
//					break;
//				}
//				break;
			default:
				throw new IllegalArgumentException(PMT_DUE_DAY_TYPE_ERROR +product.pmtDueDayType);
			}
		}
		
		return pmtDueDate.toDate();
	}
	
	/**
	 * 计算约定还款日期
	 * 
	 * @param pmtDueDate
	 * @param product
	 * @return
	 */
	public Date getDdDate(Date pmtDueDate, Product product){
		return product.ddDays==null ? null : KC.date.addDays(pmtDueDate, -product.ddDays);
	}
	
	/**
	 * 计算宽限日期
	 * 
	 * @param pmtDueDate
	 * @param product
	 * @return
	 */
	public Date getGraceDate(Date pmtDueDate, Product product){
		return KC.date.addDays(pmtDueDate, product.graceDays);
	}
	
	/**
	 * 根据loan获取nextAgingDate
	 * @param loan
	 * @param type
	 * @return
	 */
	public Date getNextAgingDate(ClsLoan loan, AgingType type){
		switch (type) {
		case C:
			return loan.getNextCycleDate();
		case P:
			return loan.getPmtDueDate();
		case G:
			return loan.getGraceDate();
		default:
			throw new ProcessException("账龄提升日期类型异常: " + type);
		}
	}
	
	/**
	 * 获取借据到期日期
	 * 
	 * @param firstCycleDate
	 * @param term
	 * @param repayMethod
	 * @return
	 */
	public Date getExpiredDate(Date firstCycleDate, Integer term, RepayMethod repayMethod, CycleType cycleType, Integer cycleInterval){
		if(repayMethod==RepayMethod.AT){
			switch (cycleType) {
			case D:
				return new DateTime(firstCycleDate).plusDays(cycleInterval).toDate();
			case M:
				return new DateTime(firstCycleDate).plusMonths(cycleInterval).toDate();
			default:
				throw new IllegalArgumentException(CYCLE_TYPE_ERROR +cycleType);
			}
		}else{
			switch (cycleType) {
			case D:
				return new DateTime(firstCycleDate).plusDays(cycleInterval * (term-1)).toDate();
			case M:
				return new DateTime(firstCycleDate).plusMonths(cycleInterval * (term-1)).toDate();
			default:
				throw new IllegalArgumentException(CYCLE_TYPE_ERROR +cycleType);
			}
		}
	}

	public Date getExpiredDateNew(LoanInfo info){
		List<ScheduleReq> scheduleReqs = info.getScheduleList();
		if(CollectionUtils.isEmpty(scheduleReqs)){
			throw new IllegalArgumentException(CAL_LOAN_EXPIREDATE_ERROR);
		}
		return scheduleReqs.stream().max(Comparator.comparing(ScheduleReq::getPmtDueDate)).map(ScheduleReq::getPmtDueDate).get();
	}
	
	
	/**
	 * 根据周期间隔类型和周期间隔值查询产品
	 * @param date
	 * @param repayMethod
	 * @param interval
	 * @return
	 */
	public Date getNextDate(Date date, RepayMethod repayMethod, CycleType cycleType, Integer interval){
		return DateUtils.getCycleDate(date, repayMethod, cycleType, interval).toDate();
	}
}
