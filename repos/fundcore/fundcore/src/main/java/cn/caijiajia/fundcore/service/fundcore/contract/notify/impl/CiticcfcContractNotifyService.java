package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.fundcore.enums.TransCodeEnum.*;


@Slf4j
@Service
@SupportBank(value = BankEnum.CITICCFC)
public class CiticcfcContractNotifyService implements IContractNotifyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ContractTransitService contractTransitService;

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        TransCodeEnum transCodeEnum = CONTRACT_NOTIFY_NEW;
        LendProcessParam lendProcessParam = Optional.ofNullable(lendTransBo.getLendProcess()).orElse(new LendProcessParam());
        if (lendProcessParam.getCreditResult() != null) {
            transCodeEnum = CONTRACT_NOTIFY;
        }
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo) && Objects.equals(lendTransBo.getBizSupport(),BizSupportEnum.LEND)){
            //中信放款阶段协议通知资方transCodeEnum = CONTRACT_NOTIFY
            transCodeEnum = CONTRACT_NOTIFY;
        }
        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        if(StringUtil.isBlank(applyNo)){
            applyNo = lendTransBo.getApplyNo();
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put("assetId", lendTransBo.getAssetId());
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractNames", contractNames);
        dataJson.put("dstPath", lendTransBo.getDstPath());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.put("data", data));
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), transCodeEnum,
                JSON.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg("合同通知接口返回报文为空").build();
        }
        return notifyResult;
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        TransCodeEnum transCodeEnum = CONTRACT_NOTIFY_QUERY_NEW;
        LendProcessParam lendProcessParam = Optional.ofNullable(lendTransBo.getLendProcess()).orElse(new LendProcessParam());
        if (lendProcessParam.getCreditResult() != null) {
            transCodeEnum = CONTRACT_NOTIFY_QUERY;
        }
        if(contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank(),lendTransBo) && Objects.equals(lendTransBo.getBizSupport(),BizSupportEnum.LEND)){
            //中信放款阶段协议通知资方查询transCodeEnum = CONTRACT_NOTIFY_QUERY
            transCodeEnum = CONTRACT_NOTIFY_QUERY;
        }
        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        if(StringUtil.isBlank(applyNo)){
            applyNo = lendTransBo.getApplyNo();
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), transCodeEnum,
                JSON.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg("合同通知接口返回报文为空").build();
        }
        return notifyResult;
    }


    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }
}
