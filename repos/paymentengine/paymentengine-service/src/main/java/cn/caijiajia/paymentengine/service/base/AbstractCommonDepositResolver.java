package cn.caijiajia.paymentengine.service.base;


import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPaySubmitReq;
import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.deposit.*;
import cn.caijiajia.paymentengine.domain.bo.pay.PayInput;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositInput;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.deposit.IDepositResolver;
import cn.caijiajia.paymentengine.service.deposit.impl.DepositTradeProxy;
import cn.caijiajia.paymentengine.service.event.impl.DepositQueryHandler;
import cn.caijiajia.tradecommon.tradeevent.bo.event.Event;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @program paymentcore-parent
 * @description:
 * @author: moruihai
 * @create: 2019/04/15 11:54
 */
@Service
@Slf4j
public abstract class AbstractCommonDepositResolver implements IDepositResolver {

    @Autowired
    private DepositTradeProxy depositTradeProxy;

    @Autowired
    private IDepositTradeRepository depositTradeRepository;

    @Autowired
    private PCFunctions pcFunctions;

    @Autowired
    private IPayTradeRepository payTradeRepository;

    @Override
    public DepositOutput submit(DepositInput depositInput) {
        //1.数据落库，开启异步event
        String applyNo = saveDepositInfoAndEvent(depositInput);
        //返回处理中
        return DepositOutput.builder()
                .handleStatus(DepositHandleStatusEnum.PROCESSING.name())
                .applyNo(applyNo).build();
    }

    @Override
    public DepositProcessRespBo process(DepositTradeBo depositTradeBo) {
        DepositExtFieldBo depositExtFieldBo = JSONObject.parseObject(depositTradeBo.getExtField(), DepositExtFieldBo.class);
        //1.预打款
        if (StringUtils.isBlank(depositExtFieldBo.getSubDepositStatus())) {
            depositExtFieldBo = preDeposit(depositTradeBo);
            if (!DepositHandleSubStatusEnum.isPreDeposit(depositExtFieldBo.getSubDepositStatus())) {
                return buildDepositProcessRespBo(depositTradeBo, DepositHandleSubStatusEnum.ININT);
            }
            //处理预打款阶段数据
            updateExtField(depositTradeBo.getApplyNo(), depositTradeBo.getExtField(), DepositHandleSubStatusEnum.PRDEPOSIT.name(), depositExtFieldBo);
        }

        //2.打款
        if (DepositHandleSubStatusEnum.isPreDeposit(depositExtFieldBo.getSubDepositStatus())) {
            depositExtFieldBo = deposit(depositTradeBo);
            if (DepositHandleSubStatusEnum.paying(depositExtFieldBo.getSubDepositStatus())) {
                return buildDepositProcessRespBo(depositTradeBo, DepositHandleSubStatusEnum.PRDEPOSIT);
            }
            //处理打款后状态数据
            updateExtField(depositTradeBo.getApplyNo(), depositTradeBo.getExtField(), depositExtFieldBo.getSubDepositStatus(), depositExtFieldBo);
        }

        if (DepositHandleSubStatusEnum.payFinal(depositExtFieldBo.getSubDepositStatus())) {
            depositExtFieldBo = afterDeposit(depositTradeBo, depositExtFieldBo);
            if (!DepositHandleSubStatusEnum.isAfterDeposit(depositExtFieldBo.getSubDepositStatus())) {
                return buildDepositProcessRespBo(depositTradeBo, DepositHandleSubStatusEnum.NOTICESETTLEMENTRESULT);
            }
            //处理后打款阶段数据
            updateExtField(depositTradeBo.getApplyNo(), depositTradeBo.getExtField(), DepositHandleSubStatusEnum.AFTERDEPOSIT.name(), depositExtFieldBo);
        }
        //最终返回结束
        //更新表
        dealDepositAfterSequence(depositTradeBo);
        return buildDepositProcessRespBo(depositTradeBo, DepositHandleSubStatusEnum.FINAL);
    }

    public void dealDepositAfterSequence(DepositTradeBo depositTradeBo) {
        depositTradeProxy.dealDepositResult(depositTradeBo);
    }

    public DepositExtFieldBo deposit(DepositTradeBo depositTradeBo) {
        if (DepositHandleStatusEnum.isInit(depositTradeBo.getHandleStatus())) {
            //1.调支付逻辑
            DepositPayRespBo depositPayRespBo;
            try {
                depositPayRespBo = pay(depositTradeBo);
                if (Objects.isNull(depositPayRespBo)) {
                    depositPayRespBo = DepositPayRespBo.builder().applyNo(depositTradeBo.getApplyNo()).handleStatus(PayTradeHandleStatus.INIT).build();
                }
            } catch (Exception e) {
                log.error("请求支付异常，payTradeNo ：" + depositTradeBo.getApplyNo(), e);
                depositPayRespBo = DepositPayRespBo.builder().handleStatus(PayTradeHandleStatus.INIT)
                        .applyNo(depositTradeBo.getApplyNo()).handleDesc(e.getMessage()).build();
            }
            dealDepositPayResult(depositPayRespBo);
        }
        //2. 查询支付结果
        DepositQueryPayRespBo depositQueryPayRespBo = getDepositResult(depositTradeBo);
        return DepositExtFieldBo.builder()
                .applyNo(depositTradeBo.getApplyNo())
                .handleStatus(depositQueryPayRespBo.getHandleStatus().name())
                .subDepositStatus(convertHandleSubStatus(depositQueryPayRespBo.getHandleStatus()).name())
                .payDigest(depositQueryPayRespBo.getPayDigest())
                .build();
    }

    public abstract DepositPayRespBo pay(DepositTradeBo depositTradeBo);

    @Override
    public DepositQueryPayRespBo getDepositResult(DepositTradeBo depositTradeBo) {
        //调支付结果查询接口
        PayTradeBo payTradeBo = payTradeRepository.getByPayTradeNoOrBizSerial(depositTradeBo.getApplyNo(), "");
        if (Objects.isNull(payTradeBo)) {
            return DepositQueryPayRespBo.builder()
                    .applyNo(depositTradeBo.getApplyNo())
                    .handleStatus(DepositHandleStatusEnum.PROCESSING).build();
        }
        return convertQueryOutputToRespBo(payTradeBo);
    }

    public DepositExtFieldBo noticeSettlementDepositResult(String applyNo) {
        //todo：通知结算系统结果
        return null;
    }

    public DepositOutput dealDepositPayResult(DepositPayRespBo depositPayRespBo) {
        return pcFunctions.updateDepositStatusAndReturnOutput(depositPayRespBo);
    }

    public String dealDepositSubStatus(String applyNo, String extField, String subStatus) {
        //保存子状态
        String returnStatus = modifyExtFieldJson(extField, subStatus);
        depositTradeRepository.updateHandleStatus(applyNo, null, null, null, returnStatus);
        return returnStatus;
    }

    protected PayInput buildCorporateSettlementInput(DepositTradeBo depositTradeBo) {
        CorporateMerchPaySubmitReq payInfo = this.buildPayInfo(depositTradeBo);
        PayInput payInput = buildPayInput(depositTradeBo);
        payInput.setPayBizType(PayBizTypeCode.CORPORATE_PAY);
        payInput.setPayInfo(JSON.toJSONString(payInfo));
        return payInput;
    }

    private CorporateMerchPaySubmitReq buildPayInfo(DepositTradeBo depositTradeBo) {
        return CorporateMerchPaySubmitReq.builder().bizSerial(depositTradeBo.getApplyNo())
                .bizCode(depositTradeBo.getBizCode()).amount(depositTradeBo.getAmount()).requestSource(depositTradeBo.getRequestSource()).build();

    }

    protected DepositExtFieldBo buildPreNoticeResp(DepositTradeBo depositTradeBo, DepositHandleSubStatusEnum depositHandleSubStatusEnum) {

        return DepositExtFieldBo.builder()
                .applyNo(depositTradeBo.getApplyNo())
                .handleStatus(depositTradeBo.getHandleStatus())
                .subDepositStatus(depositHandleSubStatusEnum.name()).build();
    }

    private DepositExtFieldBo updateExtField(String applyNo, String extField, String depositHandleSubStatusEnum, DepositExtFieldBo depositExtFieldBo) {
        dealDepositSubStatus(applyNo, extField, depositHandleSubStatusEnum);
        depositExtFieldBo.setSubDepositStatus(depositHandleSubStatusEnum);
        return depositExtFieldBo;
    }

    private String modifyExtFieldJson(String extField, String subStatus) {
        JSONObject jsonObject = JSON.parseObject(extField);
        jsonObject.put("subDepositStatus", subStatus);
        return JSON.toJSONString(jsonObject);

    }

    protected PayInput buildPayInput(DepositTradeBo depositTradeBo) {
        PayInput payInput = new PayInput();
        //payInput.setPayBizType(PayBizTypeCode.MERCH_PAY);
        payInput.setBizSerial(depositTradeBo.getApplyNo());
        payInput.setUid(depositTradeBo.getUid());
        payInput.setFrontBizNo(depositTradeBo.getApplyNo());
        payInput.setRequestSource(depositTradeBo.getRequestSource());
        payInput.setAmount(depositTradeBo.getAmount());
        payInput.setExtend(depositTradeBo.getExtField());
        return payInput;

    }

    protected DepositPayRespBo convertPayOutputToRespBo(PayTradeOutput payTradeOutput, DepositTradeBo depositTradeBo) {
        return Objects.isNull(payTradeOutput) ? null : DepositPayRespBo.builder()
                .handleStatus(payTradeOutput.getHandleStatus())
                .handleDesc(payTradeOutput.getHandleDesc())
                .applyNo(depositTradeBo.getApplyNo()).build();

    }


    private String saveDepositInfoAndEvent(DepositInput depositInput) {
        DepositTradeBo depositTradeBo = new DepositTradeBo();
        BeanUtils.copyProperties(depositInput, depositTradeBo);
        if (StringUtils.isEmpty(depositInput.getExtField())) {
            JSONObject defaultJson = new JSONObject();
            defaultJson.put("uid", depositInput.getUid());
            depositTradeBo.setExtField(JSONObject.toJSONString(defaultJson));
        }
        depositTradeBo.setApplyNo(createApplyNo());
        depositTradeBo.setHandleStatus(DepositHandleStatusEnum.INIT.name());
        depositTradeBo.setSubBizCode("NORMAL");
        depositTradeBo.setAssetBank(depositInput.getPartner());
        Event event = DepositQueryHandler.buildEvent();
        return depositTradeProxy.saveDepositInfoAndEvent(depositTradeBo, event);
    }

    public String createApplyNo() {
        return IDUtils.genUUID();

    }

    private DepositProcessRespBo buildDepositProcessRespBo(DepositTradeBo depositTradeBo, DepositHandleSubStatusEnum subStatus) {
        return DepositProcessRespBo.builder()
                .handleSubStatus(subStatus.name())
                .applyNo(depositTradeBo.getApplyNo()).build();
    }

    private DepositHandleSubStatusEnum convertHandleSubStatus(DepositHandleStatusEnum result) {
        DepositHandleSubStatusEnum depositHandleSubStatus;
        switch (result) {
            case SUCCESS:
                depositHandleSubStatus = DepositHandleSubStatusEnum.PAYSUCESS;
                break;
            case FAILURE:
                depositHandleSubStatus = DepositHandleSubStatusEnum.PAYFAIL;
                break;
            default:
                depositHandleSubStatus = DepositHandleSubStatusEnum.PAYING;
                break;
        }
        return depositHandleSubStatus;

    }

    private DepositQueryPayRespBo convertQueryOutputToRespBo(PayTradeBo payTradeBo) {
        return DepositQueryPayRespBo.builder()
                .submitTradeNo(payTradeBo.getPayTradeNo())
                .applyNo(payTradeBo.getBizSerial())
                .handleStatus(pcFunctions.convertDepositHandleStatus(payTradeBo.getHandleStatus()))
                .handleDesc(payTradeBo.getHandleDesc())
                .handleTime(payTradeBo.getHandleTime())
                .payDigest(payTradeBo.getPayDigest()).build();

    }
}
