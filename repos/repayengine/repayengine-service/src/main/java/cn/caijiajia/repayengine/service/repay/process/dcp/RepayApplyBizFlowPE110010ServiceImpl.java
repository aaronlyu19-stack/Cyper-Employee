package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.common.vo.OffLineRepayInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 幂等处理
 * @author: wuqingwu
 * @create: 2024/03/29 18:26
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110010)
public class RepayApplyBizFlowPE110010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE110010;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyReq repayApplyReq = repayContext.getReq();
        try {
            RepayApply repayApply = repayApplyService.getByBizSerial(repayApplyReq.getBizSerial(), false);
            if (repayApply != null) {
                repayContext.setBo(RepayApplyBo
                        .builder()
                        .repayApplyDate(LocalDateTime.now())
                        .repayStatus(repayApply.getRepayStatus())
                        .build());
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_REDUNDANCY);
            }
            List<RepayApplyReq.PayTool> payToolList = repayApplyReq.getPayToolList().stream().filter(item -> PayType.isSuccessRecharge(item.getPayType())).collect(Collectors.toList());
            if(CollectionUtils.isNotEmpty(payToolList)){
                DeductBill deductBill = deductBillService.getByDeductBillNo(payToolList.get(0).getPayInstrumentNo());
                if(deductBill != null){
                    repayContext.setCode(String.valueOf(ErrorCode.REPAY_APPLY_DEDUCT_BILL_REPEAT.getCode()));
                    throw REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_DEDUCT_BILL_REPEAT);
                }
            }

            //线下还款场景，扣款单流水号重复验证。
            if(CollectionUtils.isNotEmpty(repayApplyReq.getOffLineRepayList())){
                List<String> deductSerialList = repayApplyReq.getOffLineRepayList().stream().filter(item -> CollectionUtils.isNotEmpty(item.getDeductDetailInfoList()))
                        .map(OffLineRepayInfo::getDeductDetailInfoList)
                        .flatMap(Collection::stream)
                        .map(DeductDetailInfo::getDeductSerial).distinct()
                        .collect(Collectors.toList());

                List<DeductBill> deductBillList = deductBillService.getByDeductBillNoList(deductSerialList);
                if(CollectionUtils.isNotEmpty(deductBillList)){
                    repayContext.setCode(String.valueOf(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT.getCode()));
                    throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT);
                }
            }

            //初始化还款处理对象
            initRepayApplyBo(repayContext);
        } catch (CjjClientException | CjjServerException cce) {
            RE_LOG.warn(cce, LogPayLoad.of(ErrorCode.REPAY_APPLY_REDUNDANCY.getMsg(), repayApplyReq.getBizSerial()));
            repayContext.setMessage(cce.getMessage());
            return createErrorProcessResult(repayContext.getMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * 初始化还款处理对象
     *
     * @param repayContext
     * @return
     */
    private void initRepayApplyBo(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = new RepayApplyBo();
        repayApplyBo.setRepayApplyNo(repayContext.getBizSerial());
        repayApplyBo.setRepayApplyDate(LocalDateTime.now());
        repayApplyBo.buildBoFromReqBase(repayContext.getReq());
        repayContext.setBo(repayApplyBo);
    }
}
