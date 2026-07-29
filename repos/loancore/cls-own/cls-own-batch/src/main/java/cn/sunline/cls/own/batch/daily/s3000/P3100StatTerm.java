package cn.sunline.cls.own.batch.daily.s3000;

import java.math.BigDecimal;
import java.util.*;

import cn.sunline.cls.base.facility.common.RepayCommonService;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.OverDueStage;
import cn.sunline.cls.param.enums.TermStatus;

/**
 * 期供统计
 * 
 * @author yuyang
 */
public class P3100StatTerm implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private BatchStatusFacility batchFacility;

	@Autowired
	private TermManager termManager;

	@Autowired
	private RepayCommonService repayCommonService;

	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if(info == null){
			return line;
		}
		logger.debug("期供统计处理");
		logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		Date  batchDate = batchFacility.getBatchDate();
		ClsLoan loan= info.getLoan();
		try{
			List<ClsTerm> termList = info.getTermList();
			//处理term的逾期状态
			Date overDueDate=null;
			//结转日转term_no和nextCycleDate
			calClsLoan(info, batchDate, loan);
			if(termList!=null && termList.size()>0){
				for(ClsTerm term:termList){
					//先处理当天逾期的数据 
					if((TermStatus.U.equals(term.getTermStatus()) || TermStatus.X.equals(term.getTermStatus())) && term.getPmtDueDate().equals(batchDate)){
						//再判断所有的未还是否大于0
					    BigDecimal unpaidAmt = term.getUnpaidPrin().add(term.getUnpaidInt()).add(term.getUnpaidGuarFee())
					    		.add(term.getUnpaidPen()).add(term.getUnpaidComp()).add(term.getUnpaidLateFee());
					    if(unpaidAmt.compareTo(BigDecimal.ZERO)>0){
					    	term.setTermStatus(TermStatus.O);
					    	//到期日日终进行ctd金额结转
					    	term.setCtdPrin(term.getUnpaidPrin());
					    	term.setCtdInt(term.getUnpaidInt());
					    	term.setCtdPen(term.getUnpaidPen());
					    	term.setCompAmt(term.getUnpaidComp());
					    	term.setCtdLateFee(term.getUnpaidLateFee());
					    	term.setCtdGuaranteeFee(term.getUnpaidGuarFee());
					    	term.setDueBal(term.getUnpaidPrin().add(term.getCtdInt()).add(term.getUnpaidPen())
					    			.add(term.getUnpaidComp()).add(term.getUnpaidLateFee()).add(term.getUnpaidGuarFee()));
					    }
					}
					
					//对逾期的term计算逾期天数和逾期状态
					if (term.getTermStatus().isOverDue()) {
						if(overDueDate==null){
							overDueDate=term.getPmtDueDate();
						}else{
							if(overDueDate.compareTo(term.getPmtDueDate())>0){
								overDueDate=term.getPmtDueDate();
							}
						}
						
						Integer termOverDueDays = cn.sunline.cls.base.facility.util.DateUtils.getOverDueDays(term.getPmtDueDate(), info.getProcessDate(), info.isBatch());
						String overDueStage = termManager.calOverDueStage(termOverDueDays);
								//calOverDueStage(termOverDueDays);
						term.setOverDueStage(overDueStage);
						term.setOverdueDays(termOverDueDays);
						
						// 更新最大逾期阶段
						boolean isGtOrig = OverDueStage.isGtOrigOverdueStage(term.getHstMaxOverdueStage(), term.getOverDueStage());
						if (isGtOrig) {
							term.setHstMaxOverdueStage(term.getOverDueStage());
						}
					}
				}
			}
			
			//处理借据逾期状态
			if(overDueDate!=null){
				loan.setLoanStatus(LoanStatus.O);
				loan.setOverDueDate(overDueDate);//逾期起始日期
				Integer loanOverDueDays = DateUtils.getOverDueDays(loan.getOverDueDate(), info.getProcessDate(), info.isBatch());
				loan.setOverdueDays(loanOverDueDays);
				// 逾期阶段
				loan.setOverDueStage(termManager.calOverDueStage(loanOverDueDays));
				
			}
			
			//逾期结转调台账处理
			//先判断当日日终批量结束时借据的逾期状态和上一日日终借据逾期状态是否相等
			repayCommonService.generateShiftExceedStatus( info, loan);

			p6000EntityUtil.p3100StatTermFlushEntity();
			return line;
		}catch (Exception e) {
			logger.error("期供统计作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
	}

	private void calClsLoan(LoanInfo info, Date  batchDate,ClsLoan loan){
		info.getTermMap().forEach((key,value) ->{
			if(value.getPmtDueDate().equals(batchDate)){
				loan.setLastCycleDate(loan.getNextCycleDate());
				if(loan.getTermNo().intValue() != loan.getLoanTerm().intValue()){
					loan.setNextCycleDate(info.getTermMap().get(loan.getTermNo()+1).getPmtDueDate());
					loan.setTermNo(loan.getTermNo() +1);
				}
				return;
			}
		});
	}

}
