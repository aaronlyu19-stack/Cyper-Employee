package cn.sunline.cls.own.service.tfc.repay.reserve;

import cn.sunline.cls.base.facility.repay.reserve.OfflineReserveRepayManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.OfflineRepayReserveInfo;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineReserveDetailResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 线下预约还款
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/22
 */
public class OfflineReserveDetailProcBizFilter extends AbstractProcessFilter<ClsTxnContext<OfflineReserveDetailReq, OfflineReserveDetailResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());


    @Autowired
    private OfflineReserveRepayManager offlineReserveRepayManager;

    @Override
    public ExecuteStatus process(ClsTxnContext<OfflineReserveDetailReq, OfflineReserveDetailResp> context) {
        OfflineReserveDetailReq req = context.getReqInfo();

        try {
            // 更新预约信息
            OfflineRepayReserveInfo offlineRepayReserveInfo = context.getOfflineRepayReserveInfo();
            offlineReserveRepayManager.updateReverseInfo(offlineRepayReserveInfo, req);
            // 更新预约明细
            offlineReserveRepayManager.updateReserveDetail(offlineRepayReserveInfo, req);
            context.getRespInfo().setRespCode(RespCode.S_000.name());
        } catch (Exception e) {
            logger.warn("OfflineReserveDetailProcBizFilter occur Exception", e);
            throw e;
        }

        return ExecuteStatus.CONTINUE;
    }



}
