package cn.caijiajia.fundcore.aspect;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Order(1)
@Aspect
@Component
public class DebtTransferAspect {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    /**
     * 债转切面处理类
     * @param joinPoint 方法
     * @return object
     */
    @Around("checkDebtTransfer()")
    public Object aroundCheckDebtTransfer(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        String inputBank = null;
        String orderNo = null;

        // 根据不同的方法提取bank和orderNo
        String methodName = joinPoint.getSignature().getName();
        if ("getStageOrder".equals(methodName) && args[0] instanceof GetStageOrderReq) {
            GetStageOrderReq req = (GetStageOrderReq) args[0];
            inputBank = req.getBank();
            orderNo = req.getOrderNo();
        }
//        else if ("applySettleCert".equals(methodName) && args[0] instanceof OrderSettleCertApplyReq) {
//            OrderSettleCertApplyReq req = (OrderSettleCertApplyReq) args[0];
//            inputBank = req.getBank();
//            orderNo = req.getOrderNo();
//        }
        else if ("repay".equals(methodName) && args[0] instanceof RepayReq) {
            RepayReq req = (RepayReq) args[0];
            inputBank = req.getBank();
            orderNo = req.getStagePlans().get(0).getStageOrderNo();
        } else if ("incomeNotify".equals(methodName) && args[0] instanceof IncomeNotify) {
            // incomeNotify 方法的处理逻辑，参数为IncomeNotify
            IncomeNotify incomeNotify = (IncomeNotify) args[0];
            inputBank = incomeNotify.getBank();
            orderNo = incomeNotify.getStageOrderNo();
        } else if ("queryRepayStatus".equals(methodName) && args[0] instanceof QueryTradeReq) {
            QueryTradeReq req = (QueryTradeReq) args[0];
            inputBank = req.getBank();
        }
//        else if ("applyFundCert".equals(methodName) && args[0] instanceof ApplyFundCertReq) {
//            ApplyFundCertReq req = (ApplyFundCertReq) args[0];
//            inputBank = req.getBank();
//            orderNo = req.getStageOrderNo();
//        }

        try {
            Map<String, Object> bankConfigMap = configs.getBankProperties() != null ? configs.getBankProperties().get(inputBank) : null;
//            log.info("债转切换资方配置{} {}", bankConfigMap, methodName);
            if (bankConfigMap != null && bankConfigMap.containsKey("debtConfig")) {
                DbKeyThreadlocalStore.setBankThreadLocal(inputBank);
                Map<String, Object> debeConfigMap = JSON.parseObject(bankConfigMap.get("debtConfig").toString(), Map.class);
                String debtTransferInBank = (String) debeConfigMap.get("debtTransferInBank");
                if (orderNo == null && "queryRepayStatus".equals(methodName)) {
                    TransLog transLog = transLogService.findTransLogByBizSerial(((QueryTradeReq) args[0]).getBizSerial());
                    orderNo = Optional.ofNullable(transLog).map(TransLog::getStageOrderNo).orElse(null);
                    if (orderNo == null) {
                        DbKeyThreadlocalStore.setBankThreadLocal(debtTransferInBank);
                        transLog = transLogService.findTransLogByBizSerial(((QueryTradeReq) args[0]).getBizSerial());
                        orderNo = Optional.ofNullable(transLog).map(TransLog::getStageOrderNo).orElse(null);
                    }
                }

                StageOrder originStageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);

                if (originStageOrder != null && (DebtTransferLabelEnum.TRANSFER_OUT.name().equals(originStageOrder.getDebtTransferLabel())
                        || DebtTransferLabelEnum.TRANSFER_IN.name().equals(originStageOrder.getDebtTransferLabel()))) {
                    // 替换bank为ZCTRUST
                    if ("getStageOrder".equals(methodName)) {
                        ((GetStageOrderReq) args[0]).setBank(debtTransferInBank);
                    } else if ("applySettleCert".equals(methodName)) {
                        ((OrderSettleCertApplyReq) args[0]).setBank(debtTransferInBank);
                    } else if ("repay".equals(methodName)) {
                        RepayReq repayReq = ((RepayReq) args[0]);
                        repayReq.setBank(debtTransferInBank);
                        if (repayReq.getExt() != null && repayReq.getExt().containsKey("channel") && inputBank.equals(repayReq.getExt().getString("channel"))) {
                            repayReq.getExt().put("channel", debtTransferInBank);
                        }
                    } else if ("incomeNotify".equals(methodName)) {
                        ((IncomeNotify) args[0]).setBank(debtTransferInBank);
                    } else if ("queryRepayStatus".equals(methodName)) {
                        ((QueryTradeReq) args[0]).setBank(debtTransferInBank);
                    } else if ("applyFundCert".equals(methodName)) {
                        ((ApplyFundCertReq) args[0]).setBank(debtTransferInBank);
                    }
                    DbKeyThreadlocalStore.setBankThreadLocal(debtTransferInBank);

                    Object responseData = joinPoint.proceed(args);
                    if (responseData != null) {
                        if ("getStageOrder".equals(methodName)) {
                            BankStageOrderBo bankStageOrderBo = (BankStageOrderBo) responseData;
                            bankStageOrderBo.setBank(originStageOrder.getFund());
                            bankStageOrderBo.setAssetId(originStageOrder.getAssetId());
                        } else if ("queryRepayStatus".equals(methodName)) {
                            RepayResp repayResp = (RepayResp) responseData;
                            repayResp.setChannel(inputBank);
                        }
                    }
                    return responseData;
                }
            }

            return joinPoint.proceed(args);
        } catch (Exception e) {
            log.error("aroundCheckDebtTransfer 异常", e);
            throw e;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


    // 定义切入点：匹配BankAppController中的getStageOrder、applySettleCert、incomeNotify、queryRepayStatus方法
    // 以及CertIssueController中的applyFundCert方法
    @Pointcut("execution(* cn.caijiajia.fundcore.controller.BankAppController.getStageOrder(..)) || " +
            "execution(* cn.caijiajia.fundcore.controller.BankAppController.applySettleCert(..)) || " +
            "execution(* cn.caijiajia.fundcore.controller.BankAppController.incomeNotify(..)) || " +
            "execution(* cn.caijiajia.fundcore.controller.BankAppController.queryRepayStatus(..)) || " +
            "execution(* cn.caijiajia.fundcore.controller.CertIssueController.applyFundCert(..)) || " +
            "execution(* cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.CommonRepayService.repay(..))")
    public void checkDebtTransfer() {
    }


}
