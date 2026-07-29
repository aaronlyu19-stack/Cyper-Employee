package cn.sunline.cls.own.service.tnq.contract;

import static cn.sunline.cls.base.service.tnq.contract.TNQContractConstants.*;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.service.api.tnq.proto.TNQContractReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQContractResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 合同详情接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午8:07:13
 */
public class TNQContractLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNQContractReq, TNQContractResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQContractReq, TNQContractResp> context) {
		logger.debug("开始执行合同详情接口TNQContract");

		TNQContractReq req = context.getReqInfo();

		if (QUERY_LOAN_COUNT.equals(req.getExtendField())) {
			if (StringUtils.isBlank(req.getUid())) {
				throw new ProcessException(RespCode.E_999.name(),"extendField为"+QUERY_LOAN_COUNT+"时uid不能为空");
			}
		}
		
		String range = req.getRange();
		if(!vaildQueryRange.contains(range)) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"非法的数据维度:RANGE");
		}

		String uid = req.getUid();
		List<String> billNos = req.getBillNos();
		List<String> cusOrderNos = req.getCusOrderNos();

		if(StringUtils.isBlank(uid) && CollectionUtils.isEmpty(billNos) && CollectionUtils.isEmpty(cusOrderNos) && StringUtils.isBlank(req.getExBizOrderId())) {
			throw new ProcessException(RespCode.E_001.name(), "uid/借据编号/对客订单编号/ 外部业务流水号  至少填写一项");
		}

		if (QUERY_RANGE_C.equals(range)) {
			if(StringUtils.isBlank(uid)){
				throw new ProcessException(RespCode.E_999.name(),"range为"+QUERY_RANGE_C+"时uid不能为空");
			}
		}

		return ExecuteStatus.CONTINUE;
	}

}
