package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentPayItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;

/**
 * 校验并保存还款单支付工具表
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040030S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040030S3;
    }

    @Autowired
    private IGrayRouteService grayRouteService;

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = context.getBo();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        if(payToolItemList.stream().anyMatch(item -> item.getPayType() == PayType.ALIPAY_SDK)){
            processContext.getFacts().put(Constant.PAY_TYPE,PayType.ALIPAY_SDK.name());
        }
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            saveRepaymentPayItemList(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "校验并保存还款单支付工具表「P040030S3」发生异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 此处仅考虑了单支付工具的场景
     */
    private void saveRepaymentPayItemList(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        if (CollectionUtils.size(payToolItemList) != 1) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_PAY_TOOL_ERROR, repayContext.getReq().getBizSerial());
        }

        PayToolItem payToolItem = payToolItemList.get(0);
        Map<String, RepaymentPayItem> repaymentPayItemMap = Maps.newHashMap();
        repaymentBillList.forEach(baseRepaymentBill -> {
            RepaymentPayItem repaymentPayItem = RepaymentPayItem.builder()
                    .payType(payToolItem.getPayType())
                    .payInstrumentNo(payToolItem.getPayInstrumentNo())
                    .payAmount(baseRepaymentBill.getRepayAmount())
                    .build();
            if (payToolItem.getPayType() == PayType.DEBIT_CARD) {
                repaymentPayItem.extendPut(Constant.PAY_ITEM_EXINFO_BSNK_NAME, payToolItem.getBankName());
            }
            repaymentPayItemMap.put(baseRepaymentBill.getRepaymentBillNo(), repaymentPayItem);
        });
        repaymentBillService.batchSaveRepaymentPayItem(repaymentPayItemMap);
    }
}
