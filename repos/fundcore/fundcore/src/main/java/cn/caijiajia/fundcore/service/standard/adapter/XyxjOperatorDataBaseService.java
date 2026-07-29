package cn.caijiajia.fundcore.service.standard.adapter;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zengxiaojie
 */
@Service
@Slf4j
public class XyxjOperatorDataBaseService extends OperatorDataBaseAdapter {

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Autowired
    private FundConfigService fundConfigService;



    @Override
    public void doAfterLendSuccess(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        LendForm lendForm = lendTransBo.getLendForm();
        try {
            FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(lendTransBo.getBank(), lendTransBo.getAssetId());
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getLendForm().getStageOrderNo());
            Map<String, CreditContractInfo> contractNo = contractNoSyncService.getContractNo(order.getLendCardNo());
            List<CreditContractInfo> creditContractInfoList = fundConfigFundRepayRule.getFundDeductChannelAndProtocolModule().getFundPaymentSignChannelList().stream().filter(contractNo::containsKey).map(contractNo::get).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(creditContractInfoList)) {
                lendTransBo.setCreditContractInfo(creditContractInfoList.get(0));
                //绑卡协议支付同步
                ContractNoSyncReq req = ContractNoSyncReq.builder()
                        .bank(lendForm.getBank())
                        .creditContractInfo(lendTransBo.getCreditContractInfo())
                        .loanNo(order.getLoanReceiptNo())
                        .creditContractInfo(lendTransBo.getCreditContractInfo())
                        .dataJson(lendTransBo.getDataJson())
                        .stageOrderNo(lendForm.getStageOrderNo())
                        .applyNo(lendTransBo.getLendProcess().getApplyNo())
                        .build();
                fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CONTRACT_NO_SYNC,
                        JSONObject.toJSONString(req),
                        ContractNoSyncResponse.class);
            }
        } catch (Exception e) {
            log.info("订单号" + lendForm.getStageOrderNo() + "放款后同步协议号失败");
        }
    }


    /**
     * 查询是否有授信记录，如果有更新状态*
     * @param context
     */
    @Override
    public void doAfterLendFinish(ProcessContext context) {
        LendTransBo lendTransBo = (LendTransBo) context.getRequestParam();
        Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getLendResult).ifPresent(result -> {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(lendTransBo.getCreditInfoCondition());
            Optional.ofNullable(creditInfo).ifPresent(credit -> {
                credit.setCreditStatus(StatusEnum.SUCCESS.name().equals(result.getStatus().name()) ?
                        CreditStatusEnum.SUCCESS.name() : CreditStatusEnum.DENIED.name());
                creditInfoService.updateByPrimaryKeySelective(credit);
            });
        });
    }

    @Override
    public String getBank() {
        return BankEnum.XYXJ.name();
    }
}


