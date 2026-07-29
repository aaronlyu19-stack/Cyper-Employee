package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.loan.action.term.BuildBeanNameHolder;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.util.Calculator;
import cn.sunline.cls.base.facility.util.FundProxyUtils;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.enums.BucketRadix;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.api.pp.protocol.ScheduleReq;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;

/**
 * 支付结果同步 放款处理
 *
 * @author liruilin
 */
public class TFBPPSynProcWithdrawFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> implements IPPSynSupport {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private BuildBeanNameHolder buildBeanNameHolder;
    @Autowired
    private ActionHandler actionHandler;
    @Autowired
    private BuildHandler buildHandler;
    @Autowired
    private LoadService loadService;
    @Autowired
    private FundProxyUtils fundProxyUtils;

    @Override
    public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
        if (!isSupport(context.getLoanInfo().getOrder().getOrderType())) {
            return ExecuteStatus.CONTINUE;
        }

        PushReq req = context.getReqInfo();
        ClsLoanReg loanReg = context.getLoanInfo().getLoanReg();
        ClsLoanDef loanDef = context.getLoanInfo().getLoanDef();
        context.getLoanInfo().setAttachInfo(KC.json.reSerializerNoNull(loanReg.getAttachInfo(), WithdrawItem.class));
        context.getLoanInfo().setBillNo(loanReg.getBillNo());
        context.getLoanInfo().setDealTime(req.getDealTime());
         // ~ 设置回灌信息
        context.getLoanInfo().setSubLoanList(req.getSubLoanList());


        WithdrawItem loanRegAttach = (WithdrawItem) context.getLoanInfo().getAttachInfo();
        if (StringUtils.isNotBlank(req.getBank())) {
            loanRegAttach.setBank(req.getBank());
        }
        if (StringUtils.isNotBlank(req.getAssetId())) {
            loanRegAttach.setAssetId(req.getAssetId());
        }
        if (StringUtils.isNotBlank(req.getLendFundCode())) {
            loanRegAttach.setLendFundCode(req.getLendFundCode());
        }
        loanRegAttach.setInterestRate(req.getInterestRate());
        loanRegAttach.setRiskIntRate(req.getRiskIntRate());
        loanRegAttach.setFundCostIntRate(req.getFundCostIntRate());
        loanRegAttach.setFundDepIntRate(req.getFundDepIntRate());
        loanRegAttach.setChannel(req.getChannel());
        loanRegAttach.setCouponInfo(KC.json.serializerNoNull(req.getCoupon()));
        loanRegAttach.setBankCardId(req.getBankCardId());

        // 资金方还款计划回灌数据
        if (CollectionUtils.isNotEmpty(req.getScheduleList())) {
            context.getLoanInfo().setRechargeInd(true);
            if (req.getScheduleList().size() > 1) {
                Collections.sort(req.getScheduleList(), new Comparator<ScheduleReq>() {
                    @Override
                    public int compare(ScheduleReq req1, ScheduleReq req2) {
                        // 进行升序排列
                        return req1.getTermNo().compareTo(req2.getTermNo());
                    }

                });
            }
            context.getLoanInfo().setScheduleList(req.getScheduleList());
        }

        // 加载定价
//		loadService.loadLoanDefByLoanRegId(context, loanReg.getLoanRegId());
        loadService.loadLoanFeeDefByLoanRegId(context, loanReg.getLoanRegId());

        //保存借据配置信息
        LoanConfigs loanConfigs = req.getLoanConfigs();
        loadService.saveClsLoanExt(loanReg.getUid(), loanReg.getBillNo(), req);
        if (!Objects.isNull(loanConfigs)) {
            PenaltyConfigs penaltyConfigs = loanConfigs.getPenaltyConfigs();
            if (!Objects.isNull(penaltyConfigs)) {
                logger.info("支付回调借据号：{}获取penaltyConfigs配置" + penaltyConfigs.toString(), loanReg.getBillNo());
                //获取日利率
                BigDecimal penaltyRate = penaltyConfigs.getPenaltyRate();
                String penaltyComponents = penaltyConfigs.getPenaltyComponents();
                //通过罚息利率单位，计算对应的罚息利率值
                RatePeriod penRatePeriod = loanDef.getPenRatePeriod();
                if (!Objects.isNull(penaltyRate)) {
                    BigDecimal penaltyRateLoan = BigDecimal.ZERO;
                    switch (penRatePeriod) {
                        case D:
                            penaltyRateLoan = penaltyRate;
                            break;
                        case M:
                            penaltyRateLoan = Calculator.calcMonthIntRt(penaltyRate, RatePeriod.D);
                            break;
                        case Y:
                            penaltyRateLoan = Calculator.calcYearIntRt(penaltyRate, RatePeriod.D);
                            break;
                        default:
                            RespCode.E_001.exception("支付回调借据号[" + loanReg.getBillNo() + "]的loanDef的pen_rate_period异常，值为" + penRatePeriod);
                    }
                    loanDef.setPenRate(penaltyRateLoan);
                } else {
                    logger.info("支付回调借据号:{}配置penaltyConfigs配置penaltyRate为空，从资金配置中心去取,放款接口bank[{}],assetId[{}];支付回调接口bank[{}],assetId[{}]",
                            loanReg.getBillNo(), loanReg.getBank(), loanReg.getAssetId(), req.getBank(), req.getAssetId());
                    this.loadFinesRate(loanReg, loanDef, context, req.getBank(), req.getAssetId(), req.getRespCode());
                }
                if (!StringUtils.isBlank(penaltyComponents)) {
                    loanDef.setPenRadix(BucketRadix.valueOf(penaltyComponents));
                }
                context.getLoanInfo().setLoanDef(loanDef);
            } else {
                logger.info("支付回调借据号:{}配置penaltyConfigs为空，从资金配置中心去取,放款接口bank[{}],assetId[{}];支付回调接口bank[{}],assetId[{}]",
                        loanReg.getBillNo(), loanReg.getBank(), loanReg.getAssetId(), req.getBank(), req.getAssetId());
                this.loadFinesRate(loanReg, loanDef, context, req.getBank(), req.getAssetId(), req.getRespCode());
            }
        } else {
            logger.info("支付回调借据号:{}配置loanConfigs为空，从资金配置中心去取,放款接口bank[{}],assetId[{}];支付回调接口bank[{}],assetId[{}]",
                    loanReg.getBillNo(), loanReg.getBank(), loanReg.getAssetId(), req.getBank(), req.getAssetId());
            //支付回调没传就从资金配置中心取
            this.loadFinesRate(loanReg, loanDef, context, req.getBank(), req.getAssetId(), req.getRespCode());
        }

        //外部风险机构
        context.getLoanInfo().setOuterRiskCode(req.getOuterRiskCode());
        // 合作主体、反担保机构
        LoanInfo loanInfo = context.getLoanInfo();
        loanInfo.setCollaborativeEntity(req.getCollaborativeEntity());
        loanInfo.setReverseGuaranteeEntity(req.getReverseGuaranteeEntity());
        loanInfo.setUnionMasterReverseGuaranteeEntity(req.getUnionMasterReverseGuaranteeEntity());
        loanInfo.setUnionUnionReverseGuaranteeEntity(req.getUnionUnionReverseGuaranteeEntity());
        // amc
        loanInfo.setWhetherAmc(req.getWhetherAmc());
        loanInfo.setAmcCompany(req.getAmcCompany());

        if (RespCode.isSuccess(req.getRespCode())) {
            logger.debug("借据:{}支付回调状态为成功，开始执行actionHandler方法创建loan等信息", context.getLoanInfo().getBillNo());
            // 获取特殊builderBeanName
            String builderBeanName = buildBeanNameHolder.getBeanNameByActualDaysInt(loanReg.getRepayMethod(), context.getLoanInfo().getProduct());
            actionHandler.excute(context.getLoanInfo(), buildHandler.getTermBuilder(loanReg.getRepayMethod(), loanReg.getLoanAction(), builderBeanName));
        }

        return ExecuteStatus.CONTINUE;
    }

    @Override
    public boolean isSupport(OrderType orderType) {
        if (orderType == OrderType.WITHDRAW) {
            return true;
        }
        return false;
    }

    /**
     * 通过bank-assetId获取资金配置中心的罚息利率
     * 获取资金配置中心取到的罚息利率为 日利率
     *
     * @param clsLoanReg
     * @return
     */
    private void loadFinesRate(ClsLoanReg clsLoanReg, ClsLoanDef clsLoanDef, ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context, String bank, String assetId, String respCode) {
        Map<String, AccountingProcess> map = fundProxyUtils.getAccountingProcess();
        BigDecimal dailyRate = BigDecimal.ZERO;
        if (!Objects.isNull(map) && map.size() > 0) {
            if (StringUtils.isBlank(bank)) {
                bank = clsLoanReg.getBank();
            }
            if (StringUtils.isBlank(assetId)) {
                assetId = clsLoanReg.getAssetId();
            }
            AccountingProcess process = map.get(bank + Constants.FUND_SPLIT + assetId);
            logger.debug("借据号{},资金方[{}],资产[{}]从资金配置中心获取到的账务配置数据为:{}",
                    clsLoanReg.getBillNo(), bank, assetId, KC.json.serializerNoNull(process));
            if (process != null && process.getFinesRule() != null) {
                AccountingProcess.FinesRule finesRule = process.getFinesRule();
                if (finesRule.getFinesRate() != null) {
                    dailyRate = finesRule.getFinesRate();
                    // 由于送过来的dailyRate是乘以100的，此处需要再除以100
                    dailyRate = dailyRate.divide(BigDecimal.valueOf(100));

                    if (clsLoanDef.getPenRatePeriod() != null) {
                        clsLoanDef.setPenRate(dailyRate.multiply(BigDecimal.valueOf(clsLoanDef.getPenRatePeriod().getSmall())));
                    } else {
                        RespCode.E_001.exception("支付回调借据号[" + clsLoanDef.getBillNo() + "]的loanDef的pen_rate_period值为null");
                    }
                    logger.info("借据号{},资金方[{}],资产[{}]从资金配置中心获取到的罚息日利率为[{}],年化罚息利率[{}]",
                            clsLoanReg.getBillNo(), bank, assetId, dailyRate, clsLoanDef.getPenRate());
                } else {
                    if (RespCode.isSuccess(respCode)) {
                        logger.error("finesRule.finesRate为null，支付回调借据号{}，获取资金配置中心失败,默认取产品罚息配置,罚息利率单位{}，罚息利率{}", clsLoanReg.getBillNo(), clsLoanDef.getPenRatePeriod(), clsLoanDef.getPenRate());
                    }
                }
            } else {
                if (RespCode.isSuccess(respCode)) {
                    logger.error("process为null或者process.finesRule为null，支付回调借据号{}，获取资金配置中心失败，默认取产品罚息配置,罚息利率单位{}，罚息利率{}", clsLoanReg.getBillNo(), clsLoanDef.getPenRatePeriod(), clsLoanDef.getPenRate());
                }
            }
        } else {
            if (RespCode.isSuccess(respCode)) {
                logger.error("map为null或size为0，支付回调借据号{}，获取资金配置中心失败，默认取产品罚息配置;罚息利率单位{}，罚息利率{}", clsLoanReg.getBillNo(), clsLoanDef.getPenRatePeriod(), clsLoanDef.getPenRate());
            }
        }
        context.getLoanInfo().setLoanDef(clsLoanDef);
    }

}
