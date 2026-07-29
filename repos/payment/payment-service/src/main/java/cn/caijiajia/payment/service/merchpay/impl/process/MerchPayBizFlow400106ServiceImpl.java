package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.ApprovalProcessKeyEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.ApprovalProcessInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.util.AmountUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 审批流前置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400106)
public class MerchPayBizFlow400106ServiceImpl extends AbstractMerchPayBizFlowService {

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();

        ApprovalProcessInfoBo approvalProcessInfoBo = new ApprovalProcessInfoBo();
        merchPayApplyContext.setApprovalProcessInfoBoFullParam(approvalProcessInfoBo);
        String approvalProcessKey = payRouterResultBoFullParam.getApprovalProcessKey();
        // 是否需要审批
        if (StringUtils.isBlank(approvalProcessKey)) {
            // 不需要审批
            approvalProcessInfoBo.setNeedApproval(Boolean.FALSE);
            return createSuccessProcessResult();
        }
        approvalProcessInfoBo.setNeedApproval(Boolean.TRUE);

        // 审批流key
        ApprovalProcessKeyEnum approvalProcessKeyEnum = ApprovalProcessKeyEnum.valueOf(approvalProcessKey);
        approvalProcessInfoBo.setApprovalProcessKeyEnum(approvalProcessKeyEnum);

        // 审批流标题
        approvalProcessInfoBo.setApprovalProcessTitle(payRouterResultBoFullParam.getApprovalProcessTitle());

        // 审批工单中参数构建
        switch (approvalProcessInfoBo.getApprovalProcessKeyEnum()) {
            case ORACLE_MERCH_PAY:
                // 财务打款审批流
                ApprovalProcessInfoBo.ApprovalProcessBizData approvalProcessBizData = buildOracleMerchPayBpmTransBizData(merchPayApplyContext);
                approvalProcessInfoBo.setApprovalProcessBizData(approvalProcessBizData);
                break;
            default:
                return createPausedProcessResult("bpm流程参数不明确");
        }

        return createSuccessProcessResult();
    }

    /**
     * 财务代付审批工单中需要展示的参数
     *
     * @param merchPayApplyContext
     * @return
     */
    private ApprovalProcessInfoBo.ApprovalProcessBizData buildOracleMerchPayBpmTransBizData(MerchPayApplyContext merchPayApplyContext) {
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        ApprovalProcessInfoBo.ApprovalProcessBizData approvalProcessBizData = new ApprovalProcessInfoBo.ApprovalProcessBizData();
        approvalProcessBizData.setTransTypeEnum(TransType.MERCH_PAY);
        approvalProcessBizData.setBpmNo(merchPayTransInfo.getBizSerial());

        JSONObject reqExtend = merchPayTransInfo.getReqExtend();
        if (!Objects.isNull(reqExtend)) {
            // 申请人
            approvalProcessBizData.setApplicant(reqExtend.getString(MerchPayForm.PAY_PREPARER_EXTEND_KEY));
            // 审批主体
            approvalProcessBizData.setApprovalSubject(reqExtend.getString(MerchPayForm.PAY_MAIN_BODY_EXTEND_KEY));
            // 每刻编号
            approvalProcessBizData.setOracleBillNo(reqExtend.getString(MerchPayForm.ORACLE_ORDER_NO_EXTEND_KEY));
        }

        PayRouterResultBo payRouterResultBo = merchPayApplyContext.getPayRouterResultBoFullParam();
        MerchPayPayInfo merchPayPayInfo = merchPayApplyContext.getMerchPayPayInfo();
        if (payRouterResultBo != null && merchPayPayInfo != null) {
            approvalProcessBizData.setCfyy(payRouterResultBo.getApprovalProcessReason());
            String fkzh = getFkzh(payRouterResultBo.getAvailableChannelList(), merchPayTransInfo.getBizCode(), merchPayPayInfo.getPayAccountNo());
            if (!StringUtils.isBlank(fkzh)) {
                approvalProcessBizData.setFkzh(fkzh);
            }
            approvalProcessBizData.setSjsqr(merchPayTransInfo.getApplicantName());
            approvalProcessBizData.setSjsqbm(merchPayTransInfo.getApplicantDepartmentName());
        }

        approvalProcessBizData.setApplicantDate(new Date());

        // 收款人信息
        MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyContext.getMerchPayPayeeInfo();
        approvalProcessBizData.setPayeeName(merchPayPayeeInfo.getPayeeName());
        approvalProcessBizData.setPayeeCardNo(merchPayPayeeInfo.getPayeeCardNo());
        approvalProcessBizData.setRemark(merchPayTransInfo.getRemark());
        Long amount = merchPayTransInfo.getAmount();
        BigDecimal amountBigDecimal = AmountUtil.fenStr2Yuan(String.valueOf(amount));
        approvalProcessBizData.setPayeeAmount(amountBigDecimal);

        return approvalProcessBizData;
    }

    private String getFkzh(List<ThirdPartyChannel> availableChannelList, String bizCode, String payAccountNo) {
        // 代付可用渠道
        if (CollectionUtils.isEmpty(availableChannelList)) {
            return null;
        }
        ThirdPartyChannel thirdPartyChannel = availableChannelList.get(0);

        if (ThirdPartyChannel.CMBCPAY.equals(thirdPartyChannel)
                || ThirdPartyChannel.CMBCYZLPAY.equals(thirdPartyChannel)
                || ThirdPartyChannel.CBSPAY.equals(thirdPartyChannel)) {
            // 如果是银企付款，取付款方账户号
            return payAccountNo;
        }

        // 如果是三方支付，取bizcode
        return bizCode;
    }
}
