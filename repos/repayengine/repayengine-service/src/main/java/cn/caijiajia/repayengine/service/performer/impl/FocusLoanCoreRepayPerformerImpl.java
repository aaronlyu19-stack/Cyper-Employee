package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.repayengine.client.feign.FocusLoanCoreClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.clearing.impl.ClearingServiceImpl;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.performer.util.PaymentPerformerUtils;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.sunline.gateway.common.bo.BankMulShareInfo;
import cn.sunline.gateway.common.req.BankUserPayReq;
import cn.sunline.gateway.common.req.BankUserPayResultReq;
import cn.sunline.gateway.common.resp.BankUserPayResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * focusLoanCore 专属扣款处理器
 * 小贷+担保暂不支持ABS打标、不支持随借随还业务
 */
@Slf4j
@Service("focusLoanCoreRepayPerformer")
public class FocusLoanCoreRepayPerformerImpl implements IRepayPerformer {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayEngineFunctions functions;

    @Autowired
    private ClearingServiceImpl clearingService;

    @Autowired
    private FocusLoanCoreClient focusLoanCoreClient;

    @Override
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        String bizCode = Objects.requireNonNull(deductBill.getDeductBillExtInfo().getBizCode());

        BankUserPayReq userPayReq = BankUserPayReq.builder()
                .uid(deductBill.getUid())
                .amount(deductBill.getDeductAmount())
                .bizCode(bizCode)
                .bizSerial(deductBill.getIncomeSerialNo())
                .transactionChannelSource(deductBill.fetchExtInfo().getRequestSource())
                .payInstrumentNo(deductBill.getPayToolItem().getPayInstrumentNo())
                .repayWay(deductBill.fetchExtInfo().getRepayWay().name())
                .build();

        if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getMultiShare())) {
            List<ClearingBill> clearingBillList = clearingService.selectByRepaymentBill(deductBill.getRepaymentBillNo());
            if (CollectionUtils.isEmpty(clearingBillList)) {
                throw REExceptionUtils.newServerException(ErrorCode.MULTI_SHARE_ERROR, deductBill.getRepaymentBillNo());
            }
            userPayReq.setMulShareInfos(PaymentPerformerUtils.buildMulShareInfoList(clearingBillList).stream()
                    .map(mulShareInfo -> BankMulShareInfo.builder()
                            .shareCode(mulShareInfo.getShareCode())
                            .shareAmount(mulShareInfo.getShareAmount())
                            .build())
                    .collect(Collectors.toList()));
        }

        BankUserPayResp bankUserPayResp = focusLoanCoreClient.repay(userPayReq);
        return PaymentPerformerUtils.buildRepayQueryResult(deductBill, JSON.parseObject(JSON.toJSONString(bankUserPayResp), PaymentResultResp.class));
    }

    @Override
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        BankUserPayResultReq req = BankUserPayResultReq.builder()
                .bizSerial(deductBill.getIncomeSerialNo())
                .build();
        BankUserPayResp bankUserPayResp = focusLoanCoreClient.queryRepayStatus(req);
        return PaymentPerformerUtils.buildRepayQueryResult(deductBill, JSON.parseObject(JSON.toJSONString(bankUserPayResp), PaymentResultResp.class));
    }
}
