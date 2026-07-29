package cn.caijiajia.repayfront.client;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import cn.sunline.cls.base.service.api.comm.loan.proto.FocusLoanInfoNewItem;
import cn.sunline.cls.base.service.api.comm.loan.proto.FocusLoanTermNewItem;
import cn.sunline.cls.base.service.api.tnq.proto.TNQFocusBillReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQFocusBillResp;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.focusloan.TnqFocusBillClient;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.gateway.common.constant.BnpTypeEnum;
import cn.sunline.gateway.common.convert.EnumConverter;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/8/5
 */
@Slf4j
@Component
public class BgProxyClient {

    private static final Logger LOGGER = Logger.of(log);
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private TnqFocusBillClient tnqFocusBillClient;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    public List<BankStagePlanBo> safetyGetBgStagePlanList(GetStageOrderReq req) {
        BankStageOrderBo bo = getStageOrder(req);
        if (bo == null || CollectionUtils.isEmpty(bo.getStagePlans())) {
            return Lists.newArrayList();
        }
        return bo.getStagePlans();
    }


    public BankStageOrderBo getStageOrder(GetStageOrderReq req) {
        try {
            BankStageOrderBo stageOrder = bankGatewayProxyService.getStageOrder(req);
            if (stageOrder == null || CollectionUtils.isEmpty(stageOrder.getStagePlans())) {
                if (BankEnum.FOCUS_LOAN.name().equals(req.getBank())) {
                    String bankAssetKey = req.getBank();
                    if (StringUtils.isNotBlank(req.getAssetId())) {
                        bankAssetKey = String.join("-", bankAssetKey, req.getAssetId());
                    }
                    if (BooleanUtils.isTrue(configs.getGetStageOrderByfocusLoanCore().get(bankAssetKey))) {
                        stageOrder = getStageOrderFromFocusLoanCore(req);
                    }
                    if (BooleanUtils.isTrue(configs.getGetStageOrderByLoanCore().get(bankAssetKey))) {
                        stageOrder = getStageOrderFromLoanCore(req);
                    }
                }
            }
            return stageOrder;
        } catch (Exception e) {
            LOGGER.warn(e, LogPayLoad.of("getStageOrder接口调用异常", req));
            throw e;
        }
    }

    public BankStageOrderBo getStageOrderFromFocusLoanCore(GetStageOrderReq req) {
        BankStageOrderBo bankStageOrderBo = new BankStageOrderBo();
        if (StringUtils.isBlank(req.getOrderNo())) {
            log.warn("orderNo can not null");
            return bankStageOrderBo;
        }
        TNQFocusBillReq billReqFeign = new TNQFocusBillReq();
        billReqFeign.setUid(req.getUid());
        billReqFeign.setBillNos(Lists.newArrayList(req.getOrderNo()));
        billReqFeign.setRange("T");
        if (StringUtils.isNotBlank(req.getBank())) {
            billReqFeign.setBanks(Lists.newArrayList(req.getBank()));
        }

        billReqFeign.setStatuses(EnumConverter.hbStatus2LoanStatus(req.getStatus()));
        TNQFocusBillResp tnqBillRespFeign = tnqFocusBillClient.tnqFocusBill(billReqFeign);
        if (tnqBillRespFeign != null && CollectionUtils.isNotEmpty(tnqBillRespFeign.getLoanList())) {
            FocusLoanInfoNewItem loanInfoNewItemFeign = tnqBillRespFeign.getLoanList().stream().filter((it) -> {
                return StringUtils.isBlank(req.getAssetId()) || it.getAssetId().equals(req.getAssetId());
            }).findFirst().orElse(null);
            bankStageOrderBo = convertTNQFocusBillResp(loanInfoNewItemFeign);
        }

        return bankStageOrderBo;
    }


    public BankStageOrderBo getStageOrderFromLoanCore(GetStageOrderReq req) {
        BankStageOrderBo bankStageOrderBo = new BankStageOrderBo();
        if (StringUtils.isBlank(req.getOrderNo())) {
            log.warn("orderNo can not null");
            return bankStageOrderBo;
        }
        TNQBillReqFeign billRequest = new TNQBillReqFeign();
        billRequest.setUid(req.getUid());
        billRequest.setBillNos(Lists.newArrayList(req.getOrderNo()));
        billRequest.setRange("T");
        if (StringUtils.isNotBlank(req.getBank())) {
            billRequest.setBanks(Lists.newArrayList(req.getBank()));
        }

        billRequest.setStatuses(EnumConverter.hbStatus2LoanStatus(req.getStatus()));
        TnqBillRespFeignV2 billResponse = tnqBillClientV2.tnqBillV2(billRequest);
        if (billResponse != null && CollectionUtils.isNotEmpty(billResponse.getLoanList())) {
            LoanInfoNewItemFeignV2 loanInfoItem = billResponse.getLoanList().stream()
                    .filter((it) -> {
                        return StringUtils.isBlank(req.getAssetId()) || it.getAssetId().equals(req.getAssetId());
                    })
                    .findFirst().orElse(null);
            FocusLoanInfoNewItem focusLoanInfoItem = new FocusLoanInfoNewItem();
            BeanUtils.copyProperties(loanInfoItem, focusLoanInfoItem);
            List<FocusLoanTermNewItem> focusLoanTermItemList = ConvertUtils.convertByMapper(loanInfoItem.getTermList(), FocusLoanTermNewItem.class, modelMapper);
            focusLoanInfoItem.setTermList(focusLoanTermItemList);
            bankStageOrderBo = convertTNQFocusBillResp(focusLoanInfoItem);
        }

        return bankStageOrderBo;
    }

    private BankStageOrderBo convertTNQFocusBillResp(FocusLoanInfoNewItem loanInfoNewItemFeign) {
        cn.sunline.gateway.common.bo.BankStageOrderBo bankStageOrderBo = new cn.sunline.gateway.common.bo.BankStageOrderBo();
        if (loanInfoNewItemFeign != null) {
            bankStageOrderBo.setLendCardNo(loanInfoNewItemFeign.getBankCardId());
            bankStageOrderBo.setOrderNo(loanInfoNewItemFeign.getBillNo());
            bankStageOrderBo.setUid(loanInfoNewItemFeign.getUid());
            bankStageOrderBo.setBusinessType(loanInfoNewItemFeign.getBusinessType());
            bankStageOrderBo.setBank(loanInfoNewItemFeign.getBank());
            bankStageOrderBo.setEarlySettleFee(EnumConverter.getLoanSchdAmt(loanInfoNewItemFeign, BnpTypeEnum.ADV_SETTLE_FEE));
            bankStageOrderBo.setRealRepayAmount(EnumConverter.getLoanPaidAmt(loanInfoNewItemFeign));
            bankStageOrderBo.setPrincipal(Optional.ofNullable(loanInfoNewItemFeign.getLoanPrin()).map(BigDecimal::intValue).orElse(0));
            bankStageOrderBo.setInterest(EnumConverter.getLoanSchdAmt(loanInfoNewItemFeign, BnpTypeEnum.INTEREST));
            bankStageOrderBo.setHbStatus(EnumConverter.loanStatus2HbStatus(loanInfoNewItemFeign.getLoanStatus()));
            bankStageOrderBo.setTotalStage(loanInfoNewItemFeign.getLoanTerm());
            bankStageOrderBo.setCreatedAt(loanInfoNewItemFeign.getCreatedAt());
            bankStageOrderBo.setAssetId(loanInfoNewItemFeign.getAssetId());
            List<FocusLoanTermNewItem> termList = loanInfoNewItemFeign.getTermList();


            List<cn.sunline.gateway.common.bo.BankStagePlanBo> stagePlans = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(termList)) {
                termList.forEach((term) -> {
                    cn.sunline.gateway.common.bo.BankStagePlanBo bankStagePlanBo = new cn.sunline.gateway.common.bo.BankStagePlanBo();
                    bankStagePlanBo.setStageOrderNo(loanInfoNewItemFeign.getBillNo());
                    bankStagePlanBo.setStagePlanNo(term.getTermId());
                    bankStagePlanBo.setStageNo(Optional.ofNullable(term.getTermNo()).map(Integer::parseInt).orElse(null));
                    bankStagePlanBo.setTotalStage(loanInfoNewItemFeign.getLoanTerm());
                    bankStagePlanBo.setRepayDate(term.getPmtDueDate());
                    bankStagePlanBo.setPrincipal(EnumConverter.getTermSchdAmt(term, BnpTypeEnum.PRINCIPAL));
                    bankStagePlanBo.setInterest(EnumConverter.getTermSchdAmt(term, BnpTypeEnum.INTEREST));
                    bankStagePlanBo.setTotalAmount(EnumConverter.getTermSchdAmt(term));
                    bankStagePlanBo.setHbStatus(EnumConverter.termStatus2HbStatus(term.getTermStatus().name(), term.getPayFlag()));
                    bankStagePlanBo.setRealRepayAmount(EnumConverter.getTermPaidAmt(term));
                    bankStagePlanBo.setDamageFee(EnumConverter.getTermSchdAmt(term, BnpTypeEnum.LATE_FEE));
                    bankStagePlanBo.setRealRepayDate(term.getPaidOutTime());
                    bankStagePlanBo.setCreatedAt(term.getCreatedAt());
                    List<cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem> components = Lists.newArrayList();
                    List<cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem> oweComponents = Lists.newArrayList();
                    List<cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem> realComponents = Lists.newArrayList();
                    if (CollectionUtils.isNotEmpty(term.getBnpList())) {
                        term.getBnpList().forEach((bnp) -> {
                            components.add(cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem.builder().type(bnp.getBnpType()).amount(Optional.ofNullable(bnp.getSchdTotAmt()).map(BigDecimal::intValue).orElse(0)).build());
                            oweComponents.add(cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem.builder().type(bnp.getBnpType()).amount(Optional.ofNullable(bnp.getUnpaidAmt()).map(BigDecimal::intValue).orElse(0)).build());
                            realComponents.add(cn.sunline.gateway.common.bo.BankStagePlanBo.BalanceItem.builder().type(bnp.getBnpType()).amount(Optional.ofNullable(bnp.getPaidAmt()).map(BigDecimal::intValue).orElse(0)).build());
                        });
                    }

                    bankStagePlanBo.setComponents(components);
                    bankStagePlanBo.setOweComponents(oweComponents);
                    bankStagePlanBo.setRealComponents(realComponents);
                    bankStagePlanBo.setFundPreStatus(this.convertCompenFlag(term.getCompenFlag()));
                    bankStagePlanBo.setFundStatus(this.convertFundStatus(term.getTermStatus()));
                    stagePlans.add(bankStagePlanBo);
                });
            }

            bankStageOrderBo.setStagePlans(stagePlans);
        }
        return JSON.parseObject(JSON.toJSONString(bankStageOrderBo), BankStageOrderBo.class);

    }

    private String convertCompenFlag(String conpenFlag) {
        return !StringUtils.isBlank(conpenFlag) && !"N".equals(conpenFlag) ? "1" : "0";
    }

    private String convertFundStatus(TermStatus termStatus) {
        return termStatus.isEnd() ? "PAY_OFF" : "LENDING";
    }
}
