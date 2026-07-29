package cn.sunline.cls.own.service.tnq.bill;

import cn.sunline.cls.base.service.api.tnq.proto.TNQBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.util.List;

import static cn.sunline.cls.base.service.tnq.contract.TNQContractConstants.vaildQueryRangeNew;

/**
 * 借据查询接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午8:07:13
 */
public class TNQBillLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNQBillReq, TNQBillResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQBillReq, TNQBillResp> context) {
		logger.debug("开始执行借据查询接口TNQBill");

		TNQBillReq req = context.getReqInfo();
		
		String range = req.getRange();
		if(!vaildQueryRangeNew.contains(range)) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"非法的数据维度:RANGE");
		}
		
		String uid = req.getUid();
		List<String> billNos = req.getBillNos();
		List<String> cusOrderNos = req.getCusOrderNos();

		if(StringUtils.isBlank(uid) && CollectionUtils.isEmpty(billNos) && CollectionUtils.isEmpty(cusOrderNos) && StringUtils.isBlank(req.getExBizOrderId())) {
			throw new ProcessException(RespCode.E_001.name(), "uid/借据编号/对客订单编号/ 外部业务流水号  至少填写一项");
		}

		return ExecuteStatus.CONTINUE;
	}

}
