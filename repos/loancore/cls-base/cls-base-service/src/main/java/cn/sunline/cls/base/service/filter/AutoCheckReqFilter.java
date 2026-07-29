package cn.sunline.cls.base.service.filter;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 公共逻辑处理器[报文自动校验]
 *
 * @author fengliming
 */
public class AutoCheckReqFilter extends AbstractProcessFilter<ClsTxnContext<?, ?>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Override
	public ExecuteStatus process(ClsTxnContext<?, ?> context) {
		// 自动检查req报文
		String msg = KC.validate.validateToMsgString(context.getReqInfo());
		if (StringUtils.isNotBlank(msg)) {
			RespCode.E_001.exception(msg);
		}
		logger.debug("报文自动检查通过");
		return ExecuteStatus.CONTINUE;
	}
}
