package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.RefundPayBo;
import cn.caijiajia.accountingoperation.common.bo.RefundConfigBo;
import cn.caijiajia.accountingoperation.common.constants.*;
import cn.caijiajia.accountingoperation.common.constants.RefundBankEnterPrisesTypeEnum;
import cn.caijiajia.accountingoperation.common.req.RefundAccountReq;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.common.req.RefundVoucherReq;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.constant.ChargeUpStatusEnum;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.constant.RefundAccountTypeEnum;
import cn.caijiajia.accountingoperation.converter.RefundConverter;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.RefundBankEnterprisesMapper;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 他人代还退款业务类
 */
@Repository
@Slf4j
public class RefundBankEnterprisesService {

    @Autowired
    private RefundBankEnterprisesMapper refundBankEnterprisesMapper;
    @Autowired
    private RefundRepository refundRepository;
    @Autowired
    private RefundConverter refundConverter;
    @Autowired
    @Lazy
    private RefundService refundService;
    @Autowired
    private Configs configs;

    //银企退款终态
    public static final List<String> FINAL_STATUS = Arrays.asList(RefundBankEnterPrisesStatusEnum.FAIL.name(), RefundBankEnterPrisesStatusEnum.SUCCESS.name(), RefundBankEnterPrisesStatusEnum.REJECTED.name());

    //判断收款方对公
    public static final List<String> PUBLIC_CONTAINS =  Arrays.asList("经营部","公司");

    public List<RefundBankEnterprises> selectInfoByRefundNo(String refundNo) {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andRefundNoEqualTo(refundNo);
        return refundBankEnterprisesMapper.selectByExample(example);
    }

    public List<RefundBankEnterprises> selectInfoByOrigRefundNo(String refundNo) {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andOrigRefundNoEqualTo(refundNo);
        return refundBankEnterprisesMapper.selectByExample(example);
    }

    public List<RefundBankEnterprises> selectInfoByExample(String refundNo, String refundPaymnetNo) {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andRefundNoEqualTo(refundNo).andRefundPaymentNoEqualTo(refundPaymnetNo);
        return refundBankEnterprisesMapper.selectByExample(example);
    }

    public List<RefundBankEnterprises> selectByExample(RefundBankEnterprisesExample example) {
        return refundBankEnterprisesMapper.selectByExample(example);
    }

    public void batchInsert(List<RefundBankEnterprises> bankList) {
        if(CollectionUtils.isNotEmpty(bankList)) {
            refundBankEnterprisesMapper.batchInsert(bankList);
        }
    }

    private void startPay(Refund refund, RefundPayment refundPayment) {
        if(refundPayment != null) {
            refundService.doStartPay(refundPayment, refund, ChargeSubTypeEnum.OVERPAY_REFUND_WORK);
        }
    }

    public void bankEnterprisesRefund(String refundNo, List<RefundBankEnterprises> refundBanks, Map<String, OverFlowPayment> overFlowMap) {
        //获取退款记录
        Refund refund = refundRepository.getRefund(refundNo);
        for (RefundBankEnterprises refundBank : refundBanks) {
            try {
                if(RefundBankEnterPrisesOriginEnum.CHARGE_REFUND.name().equals(refundBank.getOriginType())
                        && RefundBankEnterPrisesTypeEnum.ORIGIN.name().equals(refundBank.getType())) {
                    if(refund != null) {
                        //校验退款数据有效性
                        RefundPayBo bo = validateRefund(refundBank, overFlowMap.get(refundBank.getBankSerial()));
                        if(Constants.FAIL.equals(bo.getStatus())) {
                            this.updateRefundFail(refundBank, bo.getErrorCode(), bo.getErrorMsg());
                            continue;
                        }
                        refundBank.setStatus(RefundBankEnterPrisesStatusEnum.PROCESSING.name());
                        refundBankEnterprisesMapper.updateStatus(refundBank);
                        RefundPayment refundPayment = refundRepository.getRefundPaymentByNo(refundBank.getRefundPaymentNo());
                        startPay(refund, refundPayment);
                    }
                } else {
                    bankEnterprisesRefund(refundBank, overFlowMap.get(refundBank.getBankSerial()));
                }
            } catch (Exception e) {
                updateRefundFail(refundBank, String.valueOf(ErrorRspCode.OTHER_PAY_REFUND_SUBMIT_ERROR.getCode()), StringUtils.left(e.getMessage(), 200));
                log.error("refund提交异常", e);
            }
        }
    }

    public void bankEnterprisesRefund(RefundBankEnterprises refundBank, OverFlowPayment refundOverFlow) {
        //校验退款数据有效性
        RefundPayBo bo = validateRefund(refundBank, refundOverFlow);
        if(Constants.FAIL.equals(bo.getStatus())) {
            this.updateRefundFail(refundBank, bo.getErrorCode(), bo.getErrorMsg());
            return;
        }
        //配置控制是否走BPM
        boolean bpmFlag = isBpmFlag(refundBank.getType());
        //退款提交
        RefundChargeUpSubmitReq submitReq = bulidSubmitReq(refundBank, refundOverFlow);
        Refund refundOther = refundConverter.convert(submitReq);
        if(!bpmFlag) {
            refundOther.setStatus(WorkOrderStatusEnum.SUCCESS.name());
        }
        //退款提交
        refundRepository.storeSubmit(refundOther, submitReq, null);
        //获取退款账户信息
        List<RefundPayment> refundPayments = refundRepository.getRefundPayment(refundOther.getRefundNo());
        RefundPayment refundPayment = refundPayments.get(0);
        //更新处理中状态,防止重复执行
        refundBank.setRefundNo(refundOther.getRefundNo());
        refundBank.setRefundPaymentNo(refundPayment.getRefundPaymentNo());
        refundBank.setStatus(RefundBankEnterPrisesStatusEnum.PROCESSING.name());
        refundBankEnterprisesMapper.updateStatus(refundBank);

        if(bpmFlag) {
            try {
                refundService.submitBpmBySystem(refundOther, Constants.SYSTEM, submitReq, null);
            } catch (Exception e) {
                this.updateRefundFail(refundBank, String.valueOf(ErrorRspCode.OTHER_PAY_SUBMIT_BPM_ERROR.getCode()), StringUtils.left(e.getMessage(), 200));
                log.error("bpm提交异常:", e);
            }
        } else {
            startPay(refundOther, refundPayment);
        }
    }

    /**
     * 是否走bpm判断
     * @param refundType
     * @return
     */
    private boolean isBpmFlag(String refundType) {
        RefundConfigBo config = configs.getRefundConfig();
        if(RefundBankEnterPrisesTypeEnum.ORIGIN.name().equals(refundType)) {
            return config.isOrigRefundBpm();
        } else if(RefundBankEnterPrisesTypeEnum.BACK_CHANNEL.name().equals(refundType)) {
            return config.isBackRefundBpm();
        }
        return true;
    }

    private RefundChargeUpSubmitReq bulidSubmitReq(RefundBankEnterprises refundBank, OverFlowPayment flow) {
        RefundChargeUpSubmitReq req = new RefundChargeUpSubmitReq();
        req.setRefundType(RefundType.SINGLE_REFUND);
        req.setSubmitBy(Constants.SYSTEM);
        req.setRefundFirstReason(RefundChargeUpFirstReasonType.REFUND_NORMAL);
        RefundChargeUpSecondReasonType secondReasonType = RefundChargeUpSecondReasonType.valueOf(refundBank.getRefundReason());
        req.setRefundSecondReason(secondReasonType);
        req.setRefundReasonDetail(secondReasonType.getDesc());
        //收款信息
        RefundAccountReq accountReq = new RefundAccountReq();
        //备用通道从上一次退款明细获取信息
        if(RefundBankEnterPrisesTypeEnum.BACK_CHANNEL.name().equals(refundBank.getType())) {
            List<RefundBankEnterprises> origRefunds = selectInfoByRefundNo(refundBank.getOrigRefundNo());
            //origRefundNo+bankSerial筛选指定原路退回记录,获取退款账户信息
            RefundBankEnterprises orig = origRefunds.stream().filter(o->o.getBankSerial().equals(refundBank.getBankSerial())).findFirst().orElse(null);
            if(orig != null) {
                RefundPayment refundPayment = refundRepository.getRefundPaymentByNo(orig.getRefundPaymentNo());
                accountReq.setAmount(refundPayment.getAmount());
                accountReq.setPayeeName(refundPayment.getPayeeName());
                accountReq.setPayeeAccount(refundPayment.getPayeeAccount());
                accountReq.setPayeeAccountType(refundPayment.getPayeeAccountType());
                accountReq.setBank(refundPayment.getBank());
                accountReq.setBankSerial(refundPayment.getBankSerial());
            }
        } else {
            accountReq.setAmount(refundBank.getAmount());
            accountReq.setPayeeName(flow.getPaymentName());
            accountReq.setPayeeAccount(flow.getPaymentAccount());
            if(StringUtils.isNotEmpty(flow.getPaymentName()) && PUBLIC_CONTAINS.stream().anyMatch(a->flow.getPaymentName().contains(a))) {
                accountReq.setPayeeAccountType(RefundAccountTypeEnum.PUBLIC.name());
            } else {
                accountReq.setPayeeAccountType(RefundAccountTypeEnum.PRIVATE.name());
            }
            accountReq.setBank(StringUtils.isNotEmpty(flow.getAccountBank())?flow.getAccountBank():"");
            accountReq.setBankSerial(flow.getBankSerial());
        }
        req.setAccountReqs(Arrays.asList(accountReq));
        //挂帐订单号银行流水
        RefundVoucherReq voucherReq = new RefundVoucherReq();
        voucherReq.setSeq(1);
        voucherReq.setBankSerial(flow.getBankSerial());
        voucherReq.setOverFlowAmount(flow.getOverFlowAmount());
        voucherReq.setEnterAmount(flow.getEnterAmount());
        voucherReq.setRefundAmount(flow.getRefundAmount());
        voucherReq.setChannel(refundBank.getChannel());
        req.setVoucherReqs(Arrays.asList(voucherReq));
        return req;
    }

    /**
     * 更新退款状态为失败
     * @param refundBank
     * @param errCode
     * @param errMsg
     */
    public void updateRefundFail(RefundBankEnterprises refundBank, String errCode, String errMsg) {
        refundBank.setStatus(RefundBankEnterPrisesStatusEnum.FAIL.name());
        refundBank.setErrorCode(errCode);
        refundBank.setErrorMsg(errMsg);
        refundBankEnterprisesMapper.updateStatus(refundBank);
    }

    /**
     * 数据有效性校验
     * @param refundBank
     * @param overFlowPayment
     * @return
     */
    private RefundPayBo validateRefund(RefundBankEnterprises refundBank, OverFlowPayment overFlowPayment) {
        if(overFlowPayment == null) {
            return RefundPayBo.builder().status(Constants.FAIL).errorCode(String.valueOf(ErrorRspCode.OTHER_PAY_FOLW_NULL.getCode())).errorMsg(ErrorRspCode.OTHER_PAY_FOLW_NULL.getMsg()).build();
        }
        //流水需挂账状态
        if(RefundBankEnterPrisesOriginEnum.AUTO_REFUND.name().equals(refundBank.getOriginType())) {
            if(!ChargeUpStatusEnum.CHARGING_UP.name().equals(overFlowPayment.getStatus())) {
                return RefundPayBo.builder().status(Constants.FAIL).errorCode(String.valueOf(ErrorRspCode.OTHER_PAY_FOLW_NOT_CHARGE_UP.getCode())).errorMsg(ErrorRspCode.OTHER_PAY_FOLW_NOT_CHARGE_UP.getMsg()).build();
            }
        }
        //流水非管控状态
        List<String> controlTypes = configs.getControlTypeEnumsConfig();
        if(controlTypes.contains(overFlowPayment.getFlowStatus())) {
            return RefundPayBo.builder().status(Constants.FAIL).errorCode(String.valueOf(ErrorRspCode.OTHER_PAY_FOLW_STATUS_CONTROL.getCode())).errorMsg(ErrorRspCode.OTHER_PAY_FOLW_STATUS_CONTROL.getMsg()).build();
        }
        //退款金额要一致
        if(refundBank.getAmount().compareTo(getRefundAmt(overFlowPayment)) != 0) {
            return RefundPayBo.builder().status(Constants.FAIL).errorCode(String.valueOf(ErrorRspCode.OTHER_PAY_REFUND_AMT_NOT_MATCH.getCode())).errorMsg(ErrorRspCode.OTHER_PAY_REFUND_AMT_NOT_MATCH.getMsg()).build();
        }
        //存在多笔原路退回的数据(挂账退款不限制)
        if(RefundBankEnterPrisesTypeEnum.ORIGIN.name().equals(refundBank.getType()) && RefundBankEnterPrisesOriginEnum.AUTO_REFUND.name().equals(refundBank.getOriginType())) {
            if(countByExample(refundBank) > 0) {
                return RefundPayBo.builder().status(Constants.FAIL).errorCode(String.valueOf(ErrorRspCode.OTHER_PAY_REFUND_MULIT_TYPE_EXIST_ERROR.getCode())).errorMsg(ErrorRspCode.OTHER_PAY_REFUND_MULIT_TYPE_EXIST_ERROR.getMsg()).build();
            }
        }

        return RefundPayBo.builder().status(Constants.SUCCESS).build();
    }

    /**
     * 获取终态的数据条数
     * @param refundBank
     * @return
     */
    private long countByExample(RefundBankEnterprises refundBank) {
        RefundBankEnterprisesExample example = new RefundBankEnterprisesExample();
        example.createCriteria().andBankSerialEqualTo(refundBank.getBankSerial()).andTypeEqualTo(refundBank.getType())
                .andOriginTypeEqualTo(refundBank.getOriginType()).andStatusIn(FINAL_STATUS);
        return refundBankEnterprisesMapper.countByExample(example);
    }

    public Integer getRefundAmt(OverFlowPayment flow) {
        return IntegerUtil.nullToZeroInt(flow.getOverFlowAmount()) - IntegerUtil.nullToZeroInt(flow.getFrozenAmount());
    }
}
