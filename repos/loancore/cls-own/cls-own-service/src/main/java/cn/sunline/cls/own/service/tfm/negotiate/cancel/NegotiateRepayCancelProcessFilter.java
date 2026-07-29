package cn.sunline.cls.own.service.tfm.negotiate.cancel;

import cn.sunline.cls.base.facility.manager.NegotiateManager;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentCancelReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 协商还款数据校验
 *
 * @author wuxiaoxing
 * @date 2023/11/24 10:13
 */
public class NegotiateRepayCancelProcessFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentCancelReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateManager negotiateManager;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentCancelReq, NegotiateRepaymentResp> context) {
        ClsNegotiateFlow clsNegotiateFlow = context.getClsNegotiateFlow();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
        try {
            negotiateManager.negotiateRepayCancel(clsNegotiateFlow,context.getClsOrder());
            resp.setCode(RespCode.S_000.name());
            resp.setMsg(RespCode.S_000.getDesc());
        }catch (Exception e){
            logger.warn("NegotiateRepayCancelProcessFilter occur Exception", e);
            resp.setCode(RespCode.E_998.name());
            resp.setMsg(e.getMessage());
        }
        context.setRespInfo(resp);
        return ExecuteStatus.STOP;
    }

}
