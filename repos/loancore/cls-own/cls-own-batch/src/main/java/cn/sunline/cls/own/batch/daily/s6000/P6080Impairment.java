package cn.sunline.cls.own.batch.daily.s6000;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.def.FiveTierAccting;
import cn.sunline.cls.param.enums.FiveTier;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;

/** 
 * 每日计提减值准备金
 * 
 * @author Lisy
 * @version 1.0 
 */
public class P6080Impairment implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private UnifiedParameterFacility parameterFacility;
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			logger.debug("贷款减值准备处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
			
			ClsLoan loan = info.getLoan();
			
			//已核销交易不出减值准备，因为核销交易本身已经包括减值准备
			if(LoanStatus.W == loan.getLoanStatus()) return line;
			
			//减值准备参数应只有一个
			FiveTierAccting fiveTierAccting = parameterFacility.retrieveParameterObject(null, FiveTierAccting.class);
			if(fiveTierAccting!=null){
				Map<FiveTier, BigDecimal> rateMap = fiveTierAccting.fiveTierAcctingRateMap;
				BigDecimal rate = rateMap.get(loan.getFiveTier());
				
				if(rate == null) return line;
				
//			BigDecimal decreasePrin = rate.multiply(loan.getOverDuePrin().add(loan.getXfrOutPrin())).setScale(RESULT_SCALE, ROUNDING_MODE);
//
//			if(decreasePrin.compareTo(loan.getImpairmentAmt()) != 0){
//				//1.借据级，此处Bal_sheet无意义
//				//2.减值准备金额为0的时候也应出具交易
//				//3、不等于原来的减值计提金额才出会计
//				txnManager.saveTxnGl(loan, null, PRINCIPAL, decreasePrin, TxnCode.G981, BalSheet.N, info.getProcessDate());
//				loan.setImpairmentAmt(decreasePrin);
//				logger.debug("五级分类[{}]，计提金额[{}]",loan.getFiveTier(),decreasePrin);
//			}
				
			}
		}
		
		return line;
	}
}