package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * @description: 支付宝支付拆扣款单
 * @author: wuqingwu
 * @create: 2023/05/31 11:15
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060070)
public class RepayApplyBizFlowPH060070ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH060070;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        PayToolItem payToolItem = repayApplyBo.getPayToolItemList().get(0);
        BaseRepaymentBill repaymentBill = repayApplyBo.getRepaymentBillList().get(0);

        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
        deductBillExtInfo.setRepayChannel(PayChannel.PAYMENT.name());
        deductBillExtInfo.setBizCode(reFreshBizCode(repaymentBill.getAssetBank(),repaymentBill.getAssetId()));
        deductBillExtInfo.setMultiShare(false);
        deductBillExtInfo.setPaymentDeductForFailed(false);
        deductBillExtInfo.setCanSplit(false);
        deductBillExtInfo.setBottomCanSplit(false);
        deductBillExtInfo.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.AMOUNT));
        deductBillExtInfo.setNeedFundCheckDeduct(false);


        DeductBill deductBill = DeductBill.builder()
                .uid(repaymentBill.getUid())
                .deductBillNo(IDUtils.genUUID())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .deductStatus(DeductStatus.INIT)
                .deductBillType(DeductBillType.NORMAL)
                .assetBank(repaymentBill.getAssetBank())
                .payChannel(PayChannel.PAYMENT)
                .realDeductAmount(0)
                .deductAmount(repaymentBill.getRepayAmount())
                .payType(payToolItem.getPayType())
                .payInstrumentNo(payToolItem.getPayNo())
                .deductSeqNo(0)
                .extInfo(deductBillExtInfo)
                .build();

        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
        repayApplyBo.setCurrentDeductBillList(Lists.newArrayList(deductBill));
        return createSuccessProcessResult();
    }


    private String reFreshBizCode(BankEnum assetBank,String assetId){
        if(BankEnum.SELF == assetBank){
            return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        String compensator = fundConfig.getCompensator(assetBank.name() + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId);
        if(StringUtils.isNotBlank(compensator)){
            return compensator + CommonConst.BIZ_CODE_END_BAR_BK;
        }
        return CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK;
    }
}
