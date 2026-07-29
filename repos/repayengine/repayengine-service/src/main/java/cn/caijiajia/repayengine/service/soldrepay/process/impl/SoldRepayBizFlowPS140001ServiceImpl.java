package cn.caijiajia.repayengine.service.soldrepay.process.impl;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.UserPayFormReq;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.PaymentClient;
import cn.caijiajia.repayengine.client.feign.PersonasClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.req.SoldRepaySubmitReq;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.context.SoldRepayFlowContext;
import cn.caijiajia.repayengine.repository.SoldRepayApplyRepository;
import cn.caijiajia.repayengine.repository.dto.TSoldRepayApply;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PS140001: 出让订单还款组装Payment请求并提交扣款节点
 * 已合并原 PS130001 的逻辑(组装Payment请求)
 *
 * @author Claude Code
 * @date 2026-03-13
 */
@Slf4j
@Service(BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS140001)
public class SoldRepayBizFlowPS140001ServiceImpl extends BaseBizFlowProcess<SoldRepayFlowContext> {

    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private SoldRepayApplyRepository soldRepayApplyRepository;

    @Autowired
    private CardClient cardClient;

    @Autowired
    private PersonasClient personasClient;


    @Override
    public ProcessResult doProcess(ProcessContext<SoldRepayFlowContext> processContext, SoldRepayFlowContext soldRepayFlowContext) {
        SoldRepaySubmitReq req = soldRepayFlowContext.getReq();

        try {
            // 查询最新还款记录
            List<TSoldRepayApply> recordList = soldRepayApplyRepository.findByUidAndBizSerial(
                    req.getUid(), req.getBizSerial());

            if (CollectionUtils.isEmpty(recordList)) {
                return createErrorProcessResult("未查询到还款记录");
            }

            TSoldRepayApply record = recordList.get(0);

            // 获取银行卡号：优先使用请求中的卡号，否则根据卡ID查询
            String bankCardNo = req.getBankCardNo();
            if (StringUtils.isBlank(bankCardNo) && StringUtils.isNotBlank(record.getBankCardId())) {
                bankCardNo = fetchBankCardNo(req.getUid(), record.getBankCardId());
            }

            if (StringUtils.isBlank(bankCardNo)) {
                String errorMsg = "银行卡号为空且无法根据卡ID查询到卡号";
                soldRepayApplyRepository.updateRecordStatus(req.getUid(), req.getBizSerial(),
                        "INIT_ABORT", errorMsg);
                return createErrorProcessResult(errorMsg);
            }

            // 获取用户实名信息
            UserRealInfo userRealInfo = fetchUserInfo(req.getUid());

            // 构建 UserPayFormReq (V2接口,不需要加密)
            UserPayFormReq userPayFormReq = new UserPayFormReq();
            userPayFormReq.setUid(req.getUid());
            userPayFormReq.setAmount(req.getRepayAmount());
            userPayFormReq.setBizCode(req.getBizCode()); // 使用受让方 code
            userPayFormReq.setBizSerial(record.getRepayApplyNo()); // 使用还款申请编号作为支付流水号
            userPayFormReq.setCardNo(bankCardNo); // 使用查询到的卡号
            userPayFormReq.setCardType(CardTypeEnum.DEBIT);
            userPayFormReq.setCertificateType(CertificateType.ID_CARD);
            userPayFormReq.setName(userRealInfo.getName());
            userPayFormReq.setCertificateNo(userRealInfo.getIdNo());

            // 调用 Payment V2 扣款接口
            UserPayResultResp paymentResp = paymentClient.userPayV2(userPayFormReq);

            // 检查 Payment 返回结果
            if (paymentResp == null || StringUtils.isBlank(paymentResp.getTransResultStatus())) {
                // 更新记录状态为 INIT_ABORT
                soldRepayApplyRepository.updateRecordStatus(req.getUid(), req.getBizSerial(),
                        "INIT_ABORT", "Payment扣款提交失败");
                return createErrorProcessResult("Payment扣款提交失败");
            }

            // 保存 Payment 流水号
            boolean updated = soldRepayApplyRepository.updatePaymentSerial(
                    req.getUid(),
                    req.getBizSerial(),
                    record.getRepayApplyNo()
            );

            if (!updated) {
                return createErrorProcessResult("更新Payment流水号失败");
            }

            return createSuccessProcessResult();

        } catch (Exception e) {
            log.error("[PS140001] Payment扣款提交异常, bizSerial={}", req.getBizSerial(), e);

            // 更新记录状态为 INIT_ABORT
            soldRepayApplyRepository.updateRecordStatus(req.getUid(), req.getBizSerial(),
                    "INIT_ABORT", "Payment扣款提交异常: " + e.getMessage());

            return createErrorProcessResult(e.getMessage());
        }
    }

    /**
     * 根据系统已有的记录，获取用户身份证号、真实姓名
     */
    private UserRealInfo fetchUserInfo(String uid) {
        UserRealInfo info = new UserRealInfo();
        info.setUid(uid);

        // 优先从 CardClient 获取用户实名信息
        cn.caijiajia.card.common.resp.UserRealInfo userRealInfo = cardClient.getUserRealInfo(uid);
        if (userRealInfo != null
                && userRealInfo.getCertificateNo() != null
                && userRealInfo.getUname() != null) {
            info.setIdNo(userRealInfo.getCertificateNo());
            info.setName(userRealInfo.getUname());
            return info;
        }

        // CardClient 未获取到，尝试从 PersonasClient 获取
        UserApplyInfoResp userApplyInfoResp = personasClient.getUserApplyInfoByUid(uid);
        if (userApplyInfoResp == null) {
            throw new IllegalStateException("未查询到用户实名信息: uid=" + uid);
        }

        if (userApplyInfoResp.getIdentificationNo() == null || userApplyInfoResp.getName() == null) {
            throw new IllegalStateException("用户实名信息不完整: uid=" + uid);
        }

        info.setIdNo(userApplyInfoResp.getIdentificationNo());
        info.setName(userApplyInfoResp.getName());
        return info;
    }

    /**
     * 根据卡ID查询银行卡号
     *
     * @param uid     用户ID
     * @param cardId  卡ID
     * @return 银行卡号
     */
    private String fetchBankCardNo(String uid, String cardId) {
        try {
            CardWrapper cardWrapper = cardClient.getCardByCardId(uid, cardId);
            if (cardWrapper != null
                    && cardWrapper.getCard() != null
                    && StringUtils.isNotBlank(cardWrapper.getCard().getCardNo())) {
                return cardWrapper.getCard().getCardNo();
            }
            log.warn("[PS140001] 未查询到卡信息或卡号为空, uid={}, cardId={}", uid, cardId);
            return null;
        } catch (Exception e) {
            log.error("[PS140001] 查询卡信息异常, uid={}, cardId={}", uid, cardId, e);
            return null;
        }
    }

    @Override
    public String getName() {
        return BizFlowConstants.SOLD_REPAY_APPLY_PROCESS_NODE_PS140001;
    }
}