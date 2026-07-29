package cn.sunline.cls.base.service.filter;

import java.util.Calendar;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 公共逻辑处理器[创建交易上下文]
 * 
 * @author fengliming
 */
public class LoadBizDateFilter extends AbstractProcessFilter<ClsTxnContext<?, ?>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private SystemStatusService globalManagementService;

	@Override
	public ExecuteStatus process(ClsTxnContext<?, ?> context) {
		try {
			Date processDate = globalManagementService.getSystemStatus().getBizDate();

			context.setProcessDate(processDate);
			context.getLoanInfo().setProcessDate(processDate);
		} catch (Exception e) {
			logger.error("加载业务日期失败", e);
			throw new ProcessException(RespCode.E_002.name(), "加载业务日期失败");
		}
		return ExecuteStatus.CONTINUE;
	}
}
