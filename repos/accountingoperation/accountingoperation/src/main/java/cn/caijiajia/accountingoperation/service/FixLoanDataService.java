package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.FixAdjustOrderReq;
import cn.caijiajia.accountingoperation.constant.FixDataEnum;
import cn.caijiajia.accountingoperation.constant.FixDataStatusEnum;
import cn.caijiajia.accountingoperation.constant.TxnCodeEnum;
import cn.caijiajia.accountingoperation.domain.BatchFixData;
import cn.caijiajia.accountingoperation.domain.BatchFixDataExample;
import cn.caijiajia.accountsettlement.common.util.JsonUtil;
import cn.caijiajia.feignclient.LoanOperationFeignClient;
import cn.caijiajia.loan.common.constants.AccountAdjustBizEnum;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.loan.common.req.AddAccountTradeReq;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq.AdjustDetail;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq.AdjustPlan;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.loan.common.resp.repayreverse.ReverseRepayResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.param.enums.AuditResult;
import cn.sunline.feignclient.TfbTxnAdjRegClient;
import cn.sunline.feignclient.model.tfb.TFBTxnAdjRegReqFeign;
import cn.sunline.feignclient.model.tfb.TxnAdjFeign;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author yinjiaqi
 * @Date 2019/12/22 14:09
 */
@Component
@Slf4j
public class FixLoanDataService {

    @Autowired
    private BatchFixDataService batchFixDataService;
    @Autowired
    private LoanOperationFeignClient loanOperationFeignClient;
    @Autowired
    private TfbTxnAdjRegClient tfbTxnAdjRegClient;
    @Autowired
    private RepayReverseService repayReverseService;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;

    public void run(String fixType) {
        BatchFixDataExample example = new BatchFixDataExample();
        BatchFixDataExample.Criteria criteria = example.createCriteria();
        criteria.andStatusEqualTo(FixDataStatusEnum.INIT.name());
        if (Objects.nonNull(fixType)) {
            criteria.andFixTypeEqualTo(fixType);
        }
        List<BatchFixData> batchFixDataList = batchFixDataService.selectByExample(example);

        batchFixDataList.forEach(batchFixData -> {
            BatchFixData update = new BatchFixData();
            update.setId(batchFixData.getId());
            try {
                fixData(batchFixData);
                update.setStatus(FixDataStatusEnum.SUCCESS.name());
            } catch (Exception e) {
                update.setStatus(FixDataStatusEnum.FAIL.name());
                log.error("数据处理失败，{}", JSONObject.toJSONString(batchFixData), e);
            }
            batchFixDataService.updateByPrimaryKeySelective(update);
        });
    }

    private void fixData(BatchFixData batchFixData) throws Exception {
        FixDataEnum fixDataEnum = FixDataEnum.valueOf(batchFixData.getFixType());
        switch (fixDataEnum) {
            case REPAY_REVERSE:
                ReverseRepayReq reverseRepayReq = JSONObject.parseObject(batchFixData.getFixData(), ReverseRepayReq.class);
                reverseRepayReq.setIgnoreLimit(true);
                ReverseRepayResp reverseRepayResp = loanFeignClientProxy.reverseRepay(reverseRepayReq);
                if (reverseRepayResp == null || !"SUCCESS".equals(reverseRepayResp.getResult())
                        || CollectionUtils.isEmpty(reverseRepayResp.getRepaymentAmountInfos())) {
                    log.error("还款冲销失败！！请求参数：{}", JsonUtil.toJSONString(reverseRepayReq));
                    throw new Exception("还款冲销异常！！");
                }
                //额度恢复
                repayReverseService.recoveryLimit(reverseRepayResp);
                break;
            case ACCOUNT_ADJUST:
                AccountAdjustOrderReq accountAdjustOrderReq = JSONObject.parseObject(batchFixData.getFixData(), AccountAdjustOrderReq.class);
                loanFeignClientProxy.accountAdjust(accountAdjustOrderReq);
                break;
            case ACCOUNT_ADJUST_V2: // 直接调账，跳过防腐层
                // TODO 双保费场景
                TFBTxnAdjRegReqFeign regReqFeign = transferLoanAdjReq(batchFixData.getFixData());
                tfbTxnAdjRegClient.tfbTxnAdjReg(regReqFeign);
                break;
            case ADD_ACCOUNT_TRADE_HISTORY:
                AddAccountTradeReq addAccountTradeReq = JSONObject.parseObject(batchFixData.getFixData(), AddAccountTradeReq.class);
                loanOperationFeignClient.fixAccountTradeWithoutMidlayer(addAccountTradeReq);
                break;
            default:
                throw new CjjClientException(9111, "错误的请求类型");
        }
    }
    public static TFBTxnAdjRegReqFeign transferLoanAdjReq(String fixData) {
        FixAdjustOrderReq loanAdjustReq = JSONObject.parseObject(fixData, FixAdjustOrderReq.class);
        TFBTxnAdjRegReqFeign regReqFeign = new TFBTxnAdjRegReqFeign();
        regReqFeign.setBillNo(loanAdjustReq.getOrderNo());
        regReqFeign.setLockSerial(loanAdjustReq.getAdjustSerial());
        regReqFeign.setExTxnSeq(loanAdjustReq.getAdjustSerial());
        List<TxnAdjFeign> txnAdjList = loanAdjustReq.getPlanList().stream()
                .map(FixLoanDataService::transferTxnAdjFeign).flatMap(Collection::stream).collect(Collectors.toList());
        regReqFeign.setTxnAdjList(txnAdjList);
        return regReqFeign;
    }

    private static List<TxnAdjFeign> transferTxnAdjFeign(AccountAdjustOrderReq.AdjustPlan plan) {
        List<AccountAdjustOrderReq.AdjustDetail> adjustDetails = plan.getAdjustDetails();
        // 成分调整
        List<TxnAdjFeign> txnAdjList = adjustDetails.stream()
                .map((adjustDetail) -> transferTxnAdjFeign(plan, adjustDetail)).collect(Collectors.toList());
        // 返现追回
        List<TxnAdjFeign> txnRebateAdjList = adjustDetails.stream()
                .filter((adjustDetail) -> adjustDetail.getRebateAmt() != null)
                .map((adjustDetail) -> transferTxnAdjRebateFeign(plan, adjustDetail)).collect(Collectors.toList());
        txnAdjList.addAll(txnRebateAdjList);
        return txnAdjList;
    }
    private static TxnAdjFeign transferTxnAdjRebateFeign(AdjustPlan plan, AdjustDetail adjustDetail) {
        TxnAdjFeign txnAdjDetail = new TxnAdjFeign();
        txnAdjDetail.setTermId(plan.getStagePlanNo());
        txnAdjDetail.setTxnAmt(adjustDetail.getRebateAmt());
        if (AccountAdjustOrderDirectionEnum.DOWN.equals(adjustDetail.getDirection())) {
            txnAdjDetail.setTxnAmt(BigDecimal.valueOf((long)adjustDetail.getRebateAmt()).negate().intValue());
        }
        TxnCodeEnum txnCodeEnum = TxnCodeEnum.getTxnCode(adjustDetail.getComponents(), adjustDetail.getDirection(), AccountAdjustBizEnum.REBATE);
        Optional.ofNullable(txnCodeEnum).ifPresent((txnCodeEnum1) -> {
            txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
            txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
        });
        txnAdjDetail.setAuditResult(AuditResult.S);
        txnAdjDetail.setAuditMemo("返现" + adjustDetail.getComponents().getDesc() + adjustDetail.getDirection().getDesc());
        return txnAdjDetail;
    }

    private static TxnAdjFeign transferTxnAdjFeign(AdjustPlan plan, AdjustDetail adjustDetail) {
        TxnAdjFeign txnAdjDetail = new TxnAdjFeign();
        txnAdjDetail.setTermId(plan.getStagePlanNo());
        txnAdjDetail.setTxnAmt(adjustDetail.getAmount());
        if (AccountAdjustOrderDirectionEnum.DOWN.equals(adjustDetail.getDirection())) {
            txnAdjDetail.setTxnAmt(BigDecimal.valueOf((long) adjustDetail.getAmount()).negate().intValue());
        }
        TxnCodeEnum txnCodeEnum = TxnCodeEnum.getTxnCode(adjustDetail.getComponents(), adjustDetail.getDirection(), AccountAdjustBizEnum.NORMAL);
        Optional.ofNullable(txnCodeEnum).ifPresent((txnCodeEnum1) -> {
            txnAdjDetail.setBnpType(txnCodeEnum1.getBnpType());
            txnAdjDetail.setTxnCode(txnCodeEnum1.getTxnCode());
        });
        txnAdjDetail.setAuditResult(AuditResult.S);
        txnAdjDetail.setAuditMemo(adjustDetail.getComponents().getDesc() + adjustDetail.getDirection().getDesc());
        return txnAdjDetail;
    }
}
