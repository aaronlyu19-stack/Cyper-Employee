package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import cn.sunline.cls.own.batch.utils.P6000EntityUtil;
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
public class P6065StatTerm implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private TermManager termManager;
	@Autowired
	private P6000EntityUtil p6000EntityUtil;

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		List<LoanInfo> infos = line.getLineObject();
		for (LoanInfo info : infos) {
			if(info.getLoan() == null){
				continue;
			}
			logger.debug("期供统计处理");
			logger.debug("billNo --------------- " + info.getLoan().getBillNo());
			
			try{
				termManager.updateTerm(info);
			}catch (Exception e) {
				logger.error("期供统计作业异常, 合同号{}", info.getLoan().getLoanAcctNo());
				throw e;
			}
		}
		p6000EntityUtil.flushEntity();
		return line;
	}

}
