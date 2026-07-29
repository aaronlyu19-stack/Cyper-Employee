package cn.sunline.cls.own.service.tfm.negotiate.confirm;

import cn.sunline.cls.base.facility.query.NegotiateInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentConfirmReq;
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
public class NegotiateRepayConfirmCheckFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private NegotiateInquirer negotiateInquirer;
    @Autowired
    private LoadService loadService;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp> context) {
        NegotiateRepaymentConfirmReq req = (NegotiateRepaymentConfirmReq) context.getReqInfo();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
       try {
           // 参数校验
           NegotiateRepaymentResp negotiateRepaymentResp = this.paramCheck(req, context);
           if(Objects.nonNull(negotiateRepaymentResp)){
               resp.setCode(RespCode.S_000.name());
               resp.setMsg(RespCode.S_000.getDesc() + "[幂等交易]");
               context.setRespInfo(resp);
               return ExecuteStatus.STOP;
           }
       } catch (ProcessException e) {
           logger.warn("NegotiateRepayConfirmCheckFilter occur ProcessException", e);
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
    private NegotiateRepaymentResp paramCheck(NegotiateRepaymentConfirmReq  req, ClsNegotiateRepayContext<NegotiateRepaymentConfirmReq, NegotiateRepaymentResp> context) {
        ClsNegotiateFlow clsNegotiateFlow = negotiateInquirer.queryClsNegotiateFlow(req.getBizSerial());
        context.setClsNegotiateFlow(clsNegotiateFlow);

        if (Objects.isNull(clsNegotiateFlow)) {
            RespCode.E_001.exception(String.format("流水号:%s,未调用协商还款申请", req.getBizSerial()));
        }else{
            if(!NegotiateStatus.I.equals(clsNegotiateFlow.getNegotiateStatus())){
                NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
                resp.setCode(RespCode.S_000.name());
                resp.setMsg(RespCode.S_000.getDesc() + "[幂等交易]");
                return  resp;
            }
        }

        List<ClsOrder> clsOrderList = loadService.loadOrderByOrigOrderIdList(req.getBizSerial());

        if(CollectionUtils.isEmpty(clsOrderList)){
            RespCode.E_001.exception(String.format("流水号:%s,未调用协商还款申请", req.getBizSerial()));
        }else{
            context.setClsOrder(clsOrderList.get(0));
        }

        return null;
    }

}
