package cn.sunline.cls.own.service.tnq.term;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import cn.sunline.cls.base.service.api.tnq.proto.TNQTermReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQTermResp;

/**
 * 分期明细查询Filter
 * @author admin
 *
 */
public class TNQTermLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNQTermReq, TNQTermResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQTermReq, TNQTermResp> context) {
		logger.info("开始执行分期明细查询接口TNQTerm");

		TNQTermReq req = context.getReqInfo();
		
		List<String> termIds = req.getTermIds();

		if(CollectionUtils.isEmpty(termIds)) {
			throw new ProcessException(RespCode.E_001.name(), "分期计划ID不能为空");
		}

		return ExecuteStatus.CONTINUE;
	}

}
