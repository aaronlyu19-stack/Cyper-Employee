package cn.sunline.cls.own.service.tfc.compen;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenReq;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 回购幂等
 * @author mengfs
 *
 */
public class TFCRedeemIdeFilter extends AbstractProcessFilter<ClsTxnContext<CompenReq, CompenResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private OrderInquirer orderInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<CompenReq, CompenResp> context) {
        CompenReq req = context.getReqInfo();
        List<ClsFundCompenOrder> compenOrderByExCompenOrderId = orderInquirer.findCompenOrderByExCompenOrderId(req.getExCompenOrderId());

        CompenResp resp = context.getRespInfo();
        resp.putResp(RespCode.S_000.name(),"回购["+req.getExCompenOrderId()+"]已受理");
		resp.setBillNo(req.getBillNo());

		if(compenOrderByExCompenOrderId != null && compenOrderByExCompenOrderId.size()>0){
			logger.warn("回购幂等，外部回购订单[{}]的已受理，订单编号为[{}]", req.getExCompenOrderId());
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}
}
