package cn.sunline.cls.own.batch.daily.s6000patch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.TermManager;

/**
 * 期供统计
 * 
 * @author yuyang
 */
public class P6065PatchStatTerm implements ItemProcessor<LineItem<LoanInfo>, LineItem<LoanInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TermManager termManager;

	@Override
	public LineItem<LoanInfo> process(LineItem<LoanInfo> line) throws Exception {
		LoanInfo info = line.getLineObject();
		if (logger.isDebugEnabled()) {
			logger.debug("期供统计处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
		}
		
		try{
			termManager.updateTerm(info);
		}catch (Exception e) {
			logger.error("期供统计作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
			throw e;
		}
		return line;
	}

}
