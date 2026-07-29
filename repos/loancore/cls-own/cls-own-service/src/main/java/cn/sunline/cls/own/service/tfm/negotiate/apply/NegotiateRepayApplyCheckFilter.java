package cn.sunline.cls.own.service.tfm.negotiate.apply;

import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.negotiate.ClsNegotiateRepayContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanTag;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentResp;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.cls.param.enums.TagType;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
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
public class NegotiateRepayApplyCheckFilter extends AbstractProcessFilter<ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;

    @Autowired
    private LoadService loadService;

    @Autowired
    private UnifiedParameterFacility unifiedParameterFacility;

    @Autowired
    private OrderManager orderManager;

    @Override
    public ExecuteStatus process(ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp> context) {
        NegotiateRepaymentApplyReq applyReq = (NegotiateRepaymentApplyReq) context.getReqInfo();
        NegotiateRepaymentResp resp = new NegotiateRepaymentResp();
        try {

            // 参数校验
            this.paramCheck(applyReq,context);

            // 幂等校验
            List<ClsOrder> clsOrderList = loadService.loadOrderByOrigOrderIdList(applyReq.getBizSerial());
            if(CollectionUtils.isNotEmpty(clsOrderList)){
                logger.info("流水号:{},协商还款锁单幂等,锁单流水号已存在库中,不做重复锁单", applyReq.getBizSerial());
                resp.setCode(RespCode.S_000.name());
                resp.setMsg(RespCode.S_000.getDesc() + "[幂等交易]");
                context.setRespInfo(resp);
                return ExecuteStatus.STOP;
            }

            // 在途校验
            List<String> stringList = orderManager.journeyOrder(Lists.newArrayList(applyReq.getOrderNo()));
            if (CollectionUtils.isNotEmpty(stringList)) {
                RespCode.E_001.exception(String.format("流水号:%s,存在在途订单:%s", applyReq.getBizSerial(), applyReq.getOrderNo()));
            }

            return ExecuteStatus.CONTINUE;
        } catch (ProcessException e) {
            logger.warn("NegotiateRepayApplyCheckFilter occur ProcessException", e);
            resp.setCode(e.getErrorCode());
            resp.setMsg(e.getMessage());
            context.setRespInfo(resp);
            return ExecuteStatus.STOP;
        }

    }

    /**
     * 参数校验
     *
     * @param req
     */
    private void paramCheck(NegotiateRepaymentApplyReq req,ClsNegotiateRepayContext<NegotiateRepaymentApplyReq, NegotiateRepaymentResp> context) {
        ClsLoan clsLoan = loanInquirer.findLoanByBillNo(req.getOrderNo());
        context.setClsLoan(clsLoan);

        if(Objects.isNull(clsLoan)){
            RespCode.E_001.exception(String.format("订单号:%s,订单不存在", req.getOrderNo()));
        }else{
            ProductGroup productGroup = unifiedParameterFacility.retrieveParameterObject(clsLoan.getProductGroupCd(), ProductGroup.class);
            if(!ProductGroupType.D.equals(productGroup.getProductGroupType())){
                RespCode.E_001.exception(String.format("订单号:%s,协商还款目前仅支持订单制", req.getOrderNo()));
            }

            if(!LoanStatus.canRepayStatus().contains(clsLoan.getLoanStatus())){
                RespCode.E_001.exception(String.format("订单号:%s,订单状态不正确", req.getOrderNo()));
            }
            final List<ClsLoanTag> clsLoanTags = loanInquirer.findClsLoanTag(clsLoan.getBillNo());
            final boolean anyMatch = clsLoanTags.stream().map(ClsLoanTag::getProcessTagType).anyMatch(tagType -> TagType.PRE_SOLD.toString().equals(tagType) || TagType.LITIGATION.toString().equals(tagType));
            if (anyMatch) {
                RespCode.E_001.exception(String.format("订单号:%s,订单标签不正确", req.getOrderNo()));
            }
        }

    }

}
