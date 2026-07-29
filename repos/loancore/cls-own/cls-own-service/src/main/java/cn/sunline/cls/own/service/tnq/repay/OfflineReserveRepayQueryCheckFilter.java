package cn.sunline.cls.own.service.tnq.repay;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveRepayQueryResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <pre>
 * 线下还款预约信息参数检查
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveRepayQueryCheckFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveRepayQueryReq, OfflineReserveRepayQueryResp>> {
    public Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveRepayQueryReq, OfflineReserveRepayQueryResp> context) {

        OfflineReserveRepayQueryReq req = context.getReqInfo();

        if (StringUtils.isAllBlank(req.getUid(), req.getMobile(), req.getName(), req.getReserveChannel(), req.getOperator(), req.getReserveNo())
                && req.getReserveStartDate() == null && req.getReserveEndDate() == null && req.getReserveStatus() == null) {
            RespCode.E_001.exception("线下还款预约信息查询参数不能为空");
        }

        return ExecuteStatus.CONTINUE;
    }

}
