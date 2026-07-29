package cn.caijiajia.fundcore.service.fundcore.repay.payment;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.payment.req.PaymentRequest;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepaySplitAccountService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.RepaySplitAccountFactory;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 通过payment执行扣款
 *
 * @Author wangjingyuan
 * @Date 2020/6/11 8:05 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayByPaymentService {

    private static final String PAY_FINISH_TIME = "transChannelFinalTime";

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private PaymentAdapter paymentAdapter;
    @Autowired
    private RepaySplitAccountFactory repaySplitAccountFactory;

    /**
     * 核心扣款
     *
     * @param repayReq
     * @return
     */
    public RepayResult paymentRepay(RepayReq repayReq, List<Integer> splitAmounts) {
        UserApplyInfoResp user = this.obtainUserInfoService.getUserInfo(repayReq.getUid());
        String bank = repayReq.getBank();
        try {
            PaymentRequest req = PaymentRequest.builder()
                    .uid(user.getUid())
                    .amount(repayReq.getRepayTotal())
                    .cardNo(repayReq.getCardNo())
                    .certificateNo(user.getIdentificationNo())
                    .name(user.getName())
                    .certificateType("ID_CARD")
                    .cardType("DEBIT")
                    .bizCode(bank)
                    .bizSerial(repayReq.getBizSerial())
                    .build();

            // payment需要assetId时
            BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig() != null ?
                    bankInfoConfigs.getBankInfoConfig().get(bank) : null;
            //临时先写死
            if ((bankInfoConfig != null && bankInfoConfig.getPaymentUseAssetId())) {
                String orderNo = StringUtils.isNotBlank(repayReq.getOrderNo()) ?
                        repayReq.getOrderNo() : repayReq.getStagePlans().get(0).getStageOrderNo();
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                req.setBizCode(order.getAssetId());
            }
            req.setShareAmounts(splitAmounts);
            log.info("调用payment请求：{}", JSONObject.toJSONString(req));
            PaymentResultResp paymentResultBo = paymentAdapter.payment(req, req.getBizCode(), repayReq.getWaitResult());
            return convert(repayReq, paymentResultBo);
        } catch (Exception ex) {
            log.warn("repay接口出现异常，请求参数：{}, 异常信息", JSONObject.toJSONString(repayReq), ex);
            return convert(repayReq,
                    PaymentResultResp.builder().result(TransResultStatus.UNKNOWN).code(1001).message("异常").build());
        }
    }

    /**
     * 计算账户拆分金额
     *
     * @param repayReq
     * @return
     */
    public List<Integer> getSplitAccountAmount(RepayReq repayReq) {
        // payment需要assetId时
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig() != null ?
                bankInfoConfigs.getBankInfoConfig().get(repayReq.getBank()) : null;
        List<Integer> integerList = Lists.newArrayList();
        // 资方信息为分账
        if (bankInfoConfig != null && bankInfoConfig.getSplitAccounts()) {
            IRepaySplitAccountService concreteService = repaySplitAccountFactory.findConcreteService(repayReq.getBank());
            if (concreteService != null) {
                return concreteService.repaySplitAmount(repayReq);
            }
            integerList.add(repayReq.getRepayTotal());
        }
        return integerList;
    }

    /**
     * 查询扣款结果
     *
     * @param req
     * @return
     */
    public RepayResult paymentRepayQuery(RepayReq req) {
        try {
            return convert(req, paymentAdapter.paymentQuery(req.getBizSerial()));
        } catch (Exception e) {
            log.warn("查询payment扣款结果异常", e);
            return convert(req, PaymentResultResp.builder().result(TransResultStatus.UNKNOWN).code(1001).message("异常").build());
        }
    }

    /**
     * 转化还款结果
     *
     * @param repayReq
     * @param repayResp
     * @return
     */
    public RepayResult convert(RepayReq repayReq, PaymentResultResp repayResp) {
        String orderNo = repayReq.getOrderNo();
        StageOrder stageOrderNo = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        return RepayResult.builder()
                .status(repayResp.getResult() == TransResultStatus.SUCCESS ? StatusEnum.SUCCESS :
                        (repayResp.getResult() == TransResultStatus.FAILED ? StatusEnum.FAIL : StatusEnum.PROCESS))
                .bank(repayReq.getBank())
                .loanNo(stageOrderNo.getLoanReceiptNo())
                .repayAmount(repayResp.getAmount() != null ? Long.valueOf(repayResp.getAmount()) : repayReq.getRepayTotal())
                .retCode(String.valueOf(repayResp.getCode()))
                .retMsg(Optional.ofNullable(repayResp).map(PaymentResultResp::getMessage).orElse("成功"))
                .orderNo(orderNo)
                .repayChannel(CollectionUtils.isEmpty(repayResp.getChannels()) ? "" : repayResp.getChannels().get(0))
                .repaymentNo(repayResp.getMerchSerial())
                // 转换还款成功时间
                .repayTime(Optional.ofNullable(repayResp.getExtend()).map(json -> json.getDate(PAY_FINISH_TIME)).orElse(new Date()))
                .build();
    }
}
