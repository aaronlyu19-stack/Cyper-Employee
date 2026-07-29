package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.constants.LoanEventConstants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.enums.CollectionReason;

/**
 * 催收处理
 * 
 * @author yuyang
 */
public class P6070Collection implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private static final String AGE_CD_0 = "0";
	
	@Autowired
	private BlockCodeManager blockCodeManager;
	
	@Autowired
	private LoanManager loanManager;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			logger.debug("催收处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
			
			try{
				ClsLoan loan = info.getLoan();
				
				// 原催收原因
				CollectionReason origReason = loan.getCollectReason();
				// 新催收原因
				CollectionReason newReason = null;
				
				// 锁定码入催
				CollectionReason blockCodeReason = checkBlockCode(loan.getBlockCode());
				
				// 账龄拖欠入催
				CollectionReason ageCdReason = checkAgeCd(loan.getAgeCd());
				
				// 设置新原因码为等级最高的原因码
				if(ageCdReason != null){
					if(loan.getOverDueAmt().compareTo(info.getProduct().collectInMaxAmt) <=0){
						logger.debug("逾期免催, 免催金额[{}], 逾期金额[{}]", info.getProduct().collectInMaxAmt, loan.getOverDueAmt());
					}else{
						newReason = ageCdReason;
					}
				}else if(blockCodeReason != null){
					newReason = blockCodeReason;
				}
				
				// 不催
				if (origReason==null && newReason==null){
					return line;
				}
				
				logger.debug("原入催原因码 ---------- " +origReason);
				logger.debug("新入催原因码 ---------- " +newReason);
				
				// 入催
				if(origReason==null && newReason!=null){
					loan.setCollectReason(newReason);
					loan.setCollectBegDate(info.getProcessDate());
					loan.setCollectEndDate(null);
					loan.setCollectCnt(loan.getCollectCnt() + 1);
					
					// 记录事件
					loanManager.saveLoanEvent(loan, LoanEventConstants.COLLECT_IN, info.getProcessTime(), "入催, 原因码["+newReason+"|"+newReason.getDesc()+"]");
					
					logger.debug("入催");
				}		
				// 出催
				else if(origReason!=null && newReason==null){
					loan.setCollectEndDate(info.getProcessDate());
					loan.setCollectReason(null);
					
					// 记录事件
					loanManager.saveLoanEvent(loan, LoanEventConstants.COLLECT_OUT, info.getProcessTime(), "出催");
					
					logger.debug("出催");
				}
				
			}catch (Exception e) {
				logger.error("催收处理作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		return line;
	}
	
	/**
	 * 锁定码入催
	 * 
	 * @param blockCode
	 * @return
	 */
	private CollectionReason checkBlockCode(String blockCode){
		if(blockCodeManager.getCollectionInd(blockCode).getBooleanValue()){
			logger.debug("符合锁定码入催");
			logger.debug("blockCode ------------ " + blockCode);
			
			return CollectionReason.B;
		}
		return null;
	}
	
	/**
	 * 账龄入催
	 * 
	 * @param ageCd
	 * @return
	 */
	private CollectionReason checkAgeCd(String ageCd){
		if(!AGE_CD_0.equals(ageCd)){
			logger.debug("符合账龄入催");
			logger.debug("ageCd ---------------- " + ageCd);
			
			return CollectionReason.A;
		}
		return null;
	}
}
