package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.IncomeNotifyResp;
import cn.caijiajia.bankgateway.common.constant.RepayBalanceType;
import cn.caijiajia.bankgateway.common.dto.EntryNotifyDto;
import cn.caijiajia.bankgateway.common.req.*;
import cn.caijiajia.bankgateway.common.resp.*;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lizhenjie
 * @desc bankgateway feign 调用
 * @date 2019-10-15 16:17
 */
@Slf4j
@Service
public class BankGateWayClient {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    /**
     * bankgateway preRepay 接口
     *
     * @param req req
     * @return PreRepayResp preRepayResp
     */
    public PreRepayResp preRepay(PreRepayReq req) {
        try {
            PreRepayResp preRepayResp = bankGatewayProxyService.preRepay(req);
            if (grayApiConfigs.isPreRepayEarlyFeeCompatibleSwitch() && grayApiConfigs.getPreRepayEarlyFeeCompatibleBankList().contains(req.getBank())) {
                RE_LOG.info(LogPayLoad.of("兼容preRepay参数原始值", preRepayResp));
                //获取提前结清手续费
                List<PreRepayResp.AmountDetail> earlyFeeDetail = preRepayResp.getAmountDetailList().stream()
                        .filter(amountDetail -> RepayBalanceType.EARLY_SETTLE_FEE.name().equals(amountDetail.getRepayBalanceType()))
                        .collect(Collectors.toList());
                int totalEarlyFee = earlyFeeDetail.stream().mapToInt(PreRepayResp.AmountDetail::getAmount).sum();
                preRepayResp.setRepayAmount(IntegerUtil.add(preRepayResp.getRepayAmount(), totalEarlyFee));
                RE_LOG.info(LogPayLoad.of("兼容preRepay参数封装值", preRepayResp));
            }
            return preRepayResp;
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("preRepay接口调用异常", req));
            throw e;
        }
    }

    /**
     * 获取轻资产额度接口
     */
    public CreditAccountResp getCreditAccountInfo(CreditAccountReq creditAccountReq) {
        try {
            return bankGatewayProxyService.getCreditAccountInfo(creditAccountReq);
        } catch (Exception e) {
            log.warn("获取轻资产额度异常:uid = " + creditAccountReq.getUid() + ", assetId" + creditAccountReq.getAssetId(), e);
            throw e;
        }

    }

    /**
     * bankgateway 还款 接口
     */
    public RepayResp repay(CipherRequest cipherRequest) {
        try {
            return bankGatewayProxyService.repay(cipherRequest);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("bg-repay接口调用异常", cipherRequest));
        }
        return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
    }

    /**
     * bankgateway 多订单扣款 接口
     */
    public RepayResp doMultiRepay(RepayListsReq repayListsReq) {
        try {
            return bankGatewayProxyService.repayLists(repayListsReq);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("bg-repayLists接口调用异常", repayListsReq));
        }
        return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
    }

    /**
     * bankgateway 查询还款状态 接口
     */
    public RepayResp queryRepayStatus(QueryTradeReq req) {
        try {
            return bankGatewayProxyService.queryRepayStatus(req);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("queryRepayStatus接口调用异常", req));
        }
        return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
    }

    /**
     * 获取资方订单信息
     *
     */
    public BankStageOrderBo getStageOrder(GetStageOrderReq req) {
        try {

            BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(req);
            //TODO 20200514 兼容部分资方 businessType 返回值不对的问题，如BOC,ZYCFC 返回的 businessType 是 BOC-DL,ZYCFC_WF 等
            if (bankStageOrderBo != null && bankStageOrderBo.getBusinessType() != null) {
                if (grayApiConfigs.getDockingBusinessTypeCompatibleErrorList().contains(bankStageOrderBo.getBusinessType())) {
                    bankStageOrderBo.setBusinessType(StringUtils.EMPTY);
                }
            }
            //TODO 20200601 兼容部分轻资产 businessType 返回值不对的问题，如轻资产返回 CASH (应该是TT_CASH)
            return bankStageOrderBo;
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("getStageOrder接口调用异常", req));
            throw e;
        }
    }

    /**
     * 获取资方订单信息
     *
     */
    public List<BankStageOrderBo> getStageOrderList(GetStageOrderReq req) {
        try {

            List<BankStageOrderBo>  bankStageOrderBoList = bankGatewayProxyService.getStageOrderLists(req);
            return bankStageOrderBoList;
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("getStageOrderLists接口调用异常", req));
            throw e;
        }
    }

    public Integer repayTrial(StageOrderWrapper stageOrderWrapper) {
        try {
            return bankGatewayProxyService.getRepayTrial(stageOrderWrapper.getOrderNo(), stageOrderWrapper.getBank());
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("bg-getRepayTrial接口调用异常", stageOrderWrapper.getOrderNo()));
            throw e;
        }
    }

    /**
     * 资方还款试算，通用试算接口，会返回完整的试算结果「不再依赖于feeCalculator的试算数据」
     * 注：以上仅用于大地保险
     *
     * 2021年04月25日14:28:33  start
     * 在req的扩展字段内新增参数CommonConst.REPAY_BIZ_SERIAL，用于查询此次还款个分期成分金额
     * 扣款流水号，中原分润需要在还款、入账试算时需要资方入账成分金额，目前只用于中原分润
     * 主动还款即deductBillNo，批扣回灌由资金组传传递过来，支付工具号。
     * 用于中原分润
     * 2021年04月16日15:50:14  end
     */
    public CommonRepayTrialResp commonTrial(CommonRepayTrialReq req) {
        try {
            CommonRepayTrialResp resp = bankGatewayProxyService.commonRepayTrial(req);
            if (resp == null) {
                throw REExceptionUtils.newClientException(ErrorCode.COMMON_RPC_RESPONSE_ERROR, JSON.toJSONString(req));
            }
            return resp;
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("bg-commonTrial接口调用异常", req));
            throw e;
        }
    }

    /**
     * 将入账结果推送到BG
     */
    public void incomeNotifyList(String assetBank, List<IncomeNotify> incomeNotifyList) {
        try {
            IncomeNotifyResp resp = bankGatewayProxyService.incomeNotifyList(assetBank, incomeNotifyList);
            if (resp == null || !StringUtils.equals("SUCCESS", resp.getRespCode())) {
                throw REExceptionUtils.newClientException(ErrorCode.INCOME_NOTIFY_REQUEST_ERROR);
            }
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("bg-incomeNotifyList接口调用发生异常: " + assetBank, incomeNotifyList.get(0)));
            throw e;
        }
    }


    /**
     * 查询资方入账明细
     * @param bank
     * @param bizSerial
     * @return
     */
    public List<IncomeNotifyDetailResp> incomeNotifyDetail(String bank, String bizSerial) {
        try {
            List<IncomeNotifyDetailResp> incomeNotifyDetailRespList = bankGatewayProxyService.incomeNotifyDetail(bank, bizSerial);
            if (CollectionUtils.isEmpty(incomeNotifyDetailRespList)) {
                throw REExceptionUtils.newClientException(ErrorCode.QUERY_INCOME_NOTIFY_DETAIL_ERROR);
            }
            return incomeNotifyDetailRespList;
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("bg-incomeNotifyDetail接口调用发生异常:{}", bizSerial));
            throw e;
        }
    }

    /**
     * 校验当前交易是否存在资方已签约卡
     * @param bank
     * @param uid
     * @param protocolPaymentConfig
     * @param payToolItemList
     * @return
     */
    public Boolean isFundSigned(String bank,String uid,Boolean protocolPaymentConfig,List<PayToolItem> payToolItemList){
        if(BooleanUtils.isNotTrue(protocolPaymentConfig)){
            return Boolean.FALSE;
        }
        List<PayToolItem> cardPayTool = payToolItemList.stream().filter(item -> PayType.isCard(item.getPayType())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(cardPayTool)){
            return Boolean.FALSE;
        }
        return isFundSigned(bank,uid,cardPayTool.get(0).getPayNo());

    }
    /**
     * 校验卡是否资方已签约
     * @param bank
     * @param uid
     * @param cardNo
     * @return
     */
    public Boolean isFundSigned(String bank,String uid,String cardNo){
        return  bankGatewayProxyService.isFundSigned(CardIsSignedReq.builder().bank(bank).uid(uid).cardNo(cardNo).build());
    }


    /**
     * 将入账结果推送到BG（BankGateway）
     * 【BS-6488】小贷无担保迁移-使用entryNotify接口替代原syncTransData接口
     * 该接口用于无担保场景下，将数禾侧扣款成功后的入账信息推送给资方
     *
     * @param entryNotifyDto 入账通知DTO，包含扣款单、分期计划、入账明��等信息
     * @throws RuntimeException 当BG接口调用失败时抛出
     */
    public void entryNotify(EntryNotifyDto entryNotifyDto) {
        try {
            RE_LOG.info("调用BG entryNotify接口开始: bizSerial={}, uid={}",
                    entryNotifyDto != null ? entryNotifyDto.getBizSerial() : null,
                    entryNotifyDto != null ? entryNotifyDto.getUid() : null);

            bankGatewayProxyService.entryNotify(entryNotifyDto);
        } catch (Exception e) {
            // 记录详细的错误信息，包括业务流水号和用户ID
            RE_LOG.error(e, "BG entryNotify接口调用异常, bizSerial={}, uid={}",
                    entryNotifyDto != null ? entryNotifyDto.getBizSerial() : null,
                    entryNotifyDto != null ? entryNotifyDto.getUid() : null);
            throw e;
        }
    }

    /**
     * 轻资产同步还款验码接口
     * 调用 bankGatewayProxyService.verifySmsCode
     */
    public VerifyCodeResp verifySmsCode(VerifyCodeReq req) {
        try {
            RE_LOG.info(LogPayLoad.of("verifySmsCode接口调用", req));
            return bankGatewayProxyService.verifySmsCode(req);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("verifySmsCode接口调用异常", req));
            throw e;
        }
    }

    /**
     * 轻资产同步还款取消接口
     * 调用 bankGatewayProxyService.cancelRepay
     */
    public RepayCancelResp cancelRepay(RepayCancelReq req) {
        try {
            RE_LOG.info(LogPayLoad.of("cancelRepay接口调用", req));
            return bankGatewayProxyService.cancelRepay(req);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("cancelRepay接口调用异常", req));
            throw e;
        }
    }
}
