package cn.sunline.cls.own.batch.daily.s6000patch;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import cn.sunline.batch.listener.DefaultBatchSkipListener;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

@Component
public class Daily6000PatchSkipListener extends DefaultBatchSkipListener {

	private Logger logger = LoggerFactory.getLogger(Daily6000PatchSkipListener.class);

	@Override
	public Map<String,String> achieveHandMethod(Object item, Throwable t) {
		Map<String,String> map = new HashMap<>();
		try {
			LineItem<LoanInfo> line = (LineItem<LoanInfo>) item;
			LoanInfo info = line.getLineObject();
			ClsLoan loan = info.getLoan();
			map.put(info.getContr().getLoanAcctNo(),loan.getBillNo());
			logger.info("批量处理过程异常数据{}-{}", info.getContr().getLoanAcctNo(), loan.getBillNo());
		} catch (Exception e) {
			logger.error("批量skip处理异常{}", e.getMessage());
		}
		return map;
	}
}
