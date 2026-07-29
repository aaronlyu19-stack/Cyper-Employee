package cn.sunline.cls.own.batch.daily.s6000pre;

import cn.sunline.batch.listener.BatchSkipListener;
import cn.sunline.batch.listener.DefaultBatchSkipListener;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component("dailyPre6000SkipListener")
public class DailyPre6000SkipListener extends DefaultBatchSkipListener {

	private Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);

	@Override
	public Map<String,String> achieveHandMethod(Object item, Throwable t) {
		Map<String,String> map = new HashMap<>();
		try {
			LineItem<List<LoanInfo>> line = (LineItem<List<LoanInfo>>) item;
			if(line==null) {
				logger.info("数据是空的");
				return null;
			}
			List<LoanInfo> infos = line.getLineObject();
			for (LoanInfo info : infos) {
				map.put(info.getContr().getLoanAcctNo()+"-"+info.getLoan().getBillNo(),info.getLoan().getBillNo());
				logger.info("批量预处理过程异常数据{}-{}", info.getContr().getLoanAcctNo(), info.getLoan().getBillNo());
			}
		} catch (Exception e) {
			logger.error("批量预处理skip处理异常{}",e.getMessage());
			logger.error("msg", e);
		}
		return map;
	}
}
