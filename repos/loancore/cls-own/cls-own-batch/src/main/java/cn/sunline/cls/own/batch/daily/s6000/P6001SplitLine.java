package cn.sunline.cls.own.batch.daily.s6000;

import java.util.List;

import org.springframework.batch.item.ItemProcessor;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;

/**
 * 超级宇宙霹雳无敌分割线
 * 
 * @author yuyang
 */
public class P6001SplitLine implements ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>> {
//	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public LineItem<List<LoanInfo>> process(LineItem<List<LoanInfo>> line) throws Exception {
		
//		logger.debug("*******************************************");
//		logger.debug("**** May the force always be with you ! ***");
//		logger.debug("*******************************************");
		
		return line;
	}
}

