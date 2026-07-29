package cn.sunline.cls.own.batch.daily.s6001;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import cn.sunline.batch.listener.BatchSkipListener;
import cn.sunline.batch.listener.DefaultBatchSkipListener;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;

@Component
public class Stmt6001SkipLintener extends DefaultBatchSkipListener {

	private Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);

	@Override
	public Map<String,String> achieveHandMethod(Object item, Throwable t) {
		Map<String,String> map = new HashMap<>();
		try {
			ClsStmt stmt = (ClsStmt) item;
			map.put(stmt.getLoanAcctNo()+"-"+stmt.getStmtNo(),stmt.getStmtNo());
			logger.info("批量处理过程异常数据{}-{}", stmt.getLoanAcctNo(), stmt.getStmtNo());
		} catch (Exception e) {
			logger.error("账单制批量处理异常{}",e.getMessage());
		}
		return map;
	}

}
