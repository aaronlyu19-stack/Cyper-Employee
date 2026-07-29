package cn.sunline.cls.own.batch.ddbx.s3000.claim;

import cn.sunline.batch.listener.BatchSkipListener;
import cn.sunline.batch.listener.DefaultBatchSkipListener;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component("ddbxClaimSkipListener")
public class DdbxClaimSkipListener extends DefaultBatchSkipListener {

	private Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);

	@Override
	public Map<String,String> achieveHandMethod(Object item, Throwable t) {
		Map<String,String> map = new HashMap<>();
		try {
			LineItem<ClaimItem> line = (LineItem<ClaimItem>) item;
			if(line==null) {
				logger.info("数据是空的");
				return null;
			}
			ClaimItem info = line.getLineObject();
			map.put(info.getClsLoan().getLoanAcctNo()+"-"+info.getClsLoan().getBillNo(),info.getClsLoan().getBillNo());
			logger.info("批量预处理过程异常数据{}-{}", info.getClsLoan().getLoanAcctNo(), info.getClsLoan().getBillNo());
		} catch (Exception e) {
			logger.error("批量预处理skip处理异常{}",e.getMessage());
			logger.error("msg", e);
		}
		return map;
	}
}
