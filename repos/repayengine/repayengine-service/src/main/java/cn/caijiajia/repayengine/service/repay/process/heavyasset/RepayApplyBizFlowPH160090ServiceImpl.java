package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.config.XdUnsecuredPayChannelResolver;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

/**
 * @description: 保存扣款单
 * @author: wuqingwu
 * @create: 2023/09/06 19:39
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090)
public class RepayApplyBizFlowPH160090ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private GrayApiConfigs grayApiConfigs;
    @Autowired
    private XdUnsecuredPayChannelResolver xdUnsecuredPayChannelResolver;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {
    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160090;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
            //添加还款视图埋点
            repayFlowTraceProxy.applyDeductBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        } catch (Exception e) {
            RE_LOG.warn(e, "保存扣款单「PH160090」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<DeductBill> currentDeductBillList = repayContext.getBo().getCurrentDeductBillList();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        //查询是否已保存，异常重试时可能会触发，极小概率
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo());
        if(CollectionUtils.isNotEmpty(deductBillList)){
            return;
        }
        checkDeductBillAmount(currentDeductBillList, repaymentBill);
        try {
            //决策异常时不进行兜底渠道扣款置为DEDUCT_FAILED，兼容后续流程。
            currentDeductBillList.forEach(item ->{

                //策略输出异常时且没有使用兜底 paychannl为SYSTEM
                if(PayChannel.SYSTEM.equals(item.getPayChannel())){
                    //非回灌场景直接置为失败
                    if(!PayType.isSuccessRecharge(item.getPayType())){
                        item.setDeductStatus(DeductStatus.DEDUCT_FAILED);
                        item.setDeductDesc(DeductStatus.DEDUCT_FAILED.getCaption());
                        item.fetchExtInfo().setMessage(ErrorCode.REPAY_YIDUN_CONF_ERROR.getMsg());
                        item.fetchExtInfo().setStandardCode(CommonConst.DEFAULT_STANDART_CODE);
                    } else {
                        //回灌场景更新paychannel为DOCKING
                        item.setPayChannel(PayChannel.DOCKING);
                    }
                }

                // 小贷无担保线上还款在落表前按 bizCode 固化 payChannel，后续链路直接读取落库值。
                String assetId = item.fetchExtInfo().getAssetId();
                if (CollectionUtils.isNotEmpty(grayApiConfigs.getXdUnsecuredAssetList())
                        && grayApiConfigs.getXdUnsecuredAssetList().contains(assetId)
                        && !PayType.isAoOfflinePay(item.getPayType())) {
                    String bizCode = item.fetchExtInfo().getBizCode();
                    PayChannel payChannel = xdUnsecuredPayChannelResolver.resolvePayChannel(bizCode);
                    if (PayChannel.DOCKING != payChannel && PayChannel.PAYMENT != payChannel) {
                        throw REExceptionUtils.innerError(
                                "小贷无担保bizCode支付渠道未配置或配置非法,bizCode:" + bizCode);
                    }
                    item.setPayChannel(payChannel);
                }

            });
            deductBillService.batchSaveDeductBill(currentDeductBillList, CommonConst.REPAY_ENGINE);
        } catch (DuplicateKeyException e) {
            RE_LOG.warn(e, LogPayLoad.of("扣款单DeductBill持久化发生异常，插入重复，已忽略", currentDeductBillList));
        }
        repaymentBill.setSplitDeduct(Boolean.TRUE);
    }


    private void checkDeductBillAmount(List<DeductBill> deductBillList, BaseRepaymentBill repaymentBill) {
        int deductBillListAmount = deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        if (deductBillListAmount != repaymentBill.getRepayAmount()) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR, "deductBillListAmount:" + deductBillListAmount + ", repayAmount:" + repaymentBill.getRepayAmount());
        }
    }
}
