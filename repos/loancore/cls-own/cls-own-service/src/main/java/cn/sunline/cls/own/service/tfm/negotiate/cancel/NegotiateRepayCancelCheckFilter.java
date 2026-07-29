package cn.sunline.cls.own.service.tfm.negotiate.cancel;

import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentCancelReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 协商还款数据校验
 *
 * @author wuxiaoxing
 * @date 2023/11/24 10:13
 */
public class NegotiateRepayCancelCheckFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentCancelReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateInquirer negotiateInquirer;
    @Autowired
    private LoadService loadService;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentCancelReq, NegotiateRepaymentResp> context) {
        NegotiateRepaymentCancelReq req = (NegotiateRepaymentCancelReq) context.getReqInfo();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
        try {
            // 参数校验
            NegotiateRepaymentResp negotiateRepaymentResp = this.paramCheck(req, context);
            if (Objects.nonNull(negotiateRepaymentResp)) {
                resp.setCode(RespCode.S_000.name());
                resp.setMsg(RespCode.S_000.getDesc() + "[幂等交易]");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }
        } catch (ProcessException e) {
            logger.warn("NegotiateRepayCancelCheckFilter occur ProcessException", e);
            resp.setCode(e.getErrorCode());
            resp.setMsg(e.getMessage());
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 参数校验
     *
     * @param req
     */
    private NegotiateRepaymentResp paramCheck(NegotiateRepaymentCancelReq req, ClsNegotiateRepayContext<NegotiateRepaymentCancelReq, NegotiateRepaymentResp> context) {
        ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.queryClsNegotiateFlow(req.getBizSerial());
        context.setClsNegotiateFlow(clsNegotiateFlow);
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
        if (Objects.isNull(clsNegotiateFlow)) {
            resp.setCode(RespCode.S_000.name());
            resp.setMsg(RespCode.S_000.getDesc());
            return resp;
        } else {
            if (!NegotiateStatus.I.equals(clsNegotiateFlow.getNegotiateStatus())) {
                resp.setCode(RespCode.S_000.name());
                resp.setMsg(RespCode.S_000.getDesc() + "[幂等交易]");
                return resp;
            }
        }

        List<ClsOrder> clsOrderList = loadService.loadOrderByOrigOrderIdList(req.getBizSerial());

        if (CollectionUtils.isEmpty(clsOrderList)) {
            resp.setCode(RespCode.S_000.name());
            resp.setMsg(RespCode.S_000.getDesc());
            return resp;
        } else {
            context.setClsOrder(clsOrderList.get(0));
        }

        return null;
    }

}
