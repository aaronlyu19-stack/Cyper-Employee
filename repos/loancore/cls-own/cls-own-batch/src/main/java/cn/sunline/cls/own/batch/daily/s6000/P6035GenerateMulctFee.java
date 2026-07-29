package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.fee.FeeAcruManager;
import cn.sunline.common.KC;

/**
 * 罚金收取作业
 * TODO 按照term入账
 * @author yuyang
 */
@Component
public class P6035GenerateMulctFee implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	@Autowired
	private FeeAcruManager feeAcruManager;
	
	
	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if(logger.isDebugEnabled()) {
				logger.debug("罚金收取, billNo[{}]", info.getLoan().getBillNo());
			}
			
			try{
				if(!feeAcruManager.isMulctFee(info.getLoan(), info.getProduct())){
					logger.debug("借据[{}]或产品[{}]不收取罚金，不记罚金", info.getLoan().getBillNo(), info.getProduct().productCd);
					return line;
				}
				
				// 处理罚金补记
				feeAcruManager.acruMulctFeeFillUp(info, KC.date.addDays(batchFacility.getLastBatchDate(), 1), info.getProcessDate());
				
				// 记录罚金
				feeAcruManager.acruMulctFee(info);
				
			}catch (Exception e) {
				logger.error("罚金收取作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		return line;
	}
	
}
