package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 国民信托合同通知 Service
 * <p>
 * 业务约束：只有 {@link #TARGET_CONTRACT} 这一个合同需要通知资方，其余影像件等文件不通知。
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.GUOMINTRUST)
public class GuomintrustContractNotifyService implements IContractNotifyService {

    /**
     * 唯一需要通知资方的合同模板编码
     */
    private static final String TARGET_CONTRACT = "jkxy";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        if (!isTargetContract(contractName)) {
            log.info("国民信托合同通知忽略非 jkht 文件: {}", contractName);
            return successResult();
        }

        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getLendProcess().getLendResult().getApplyNo();

        JSONObject dataJson = new JSONObject();
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractName", contractName);

        return doSendMsg(lendTransBo, TransCodeEnum.CONTRACT_NOTIFY, dataJson);
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        List<String> targetContracts = filterTargetContracts(contractNames);
        if (CollectionUtils.isEmpty(targetContracts)) {
            log.info("国民信托合同通知未匹配到 jkht 文件，跳过资方通知: {}", contractNames);
            return successResult();
        }

        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getApplyNo();

        JSONObject dataJson = new JSONObject();
        dataJson.put("assetId", lendTransBo.getAssetId());
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractNames", targetContracts);
        dataJson.put("dstPath", lendTransBo.getDstPath());
        dataJson.put("certTypeEnum", lendTransBo.getCertTypeEnum());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.put("data", data));

        return doSendMsg(lendTransBo, TransCodeEnum.CONTRACT_NOTIFY, dataJson);
    }

    @Override
    public ContractNotifyResult notifyQuery(LendTransBo lendTransBo) {
        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getApplyNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("dataJson", lendTransBo.getDataJson());

        return doSendMsg(lendTransBo, TransCodeEnum.CONTRACT_NOTIFY_QUERY, dataJson);
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo fileNotifyTransBo) {
        List<String> targetContracts = filterTargetContracts(fileNotifyTransBo.getContractNames());
        if (CollectionUtils.isEmpty(targetContracts)) {
            log.info("国民信托文件通知未匹配到 jkht 文件，跳过资方通知: {}", fileNotifyTransBo.getContractNames());
            return successResult();
        }

        String bank = fileNotifyTransBo.getBank();
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.REQUEST_NO, fileNotifyTransBo.getTransferSeq());
        dataJson.put(GwParamKeyConstant.ENTRUST_DT, new Date());
        dataJson.put(GwParamKeyConstant.APPLY_NO, fileNotifyTransBo.getTransferSeq());
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, fileNotifyTransBo.getUserIdCardNo());
        dataJson.put(GwParamKeyConstant.FILE_TYPE, fileNotifyTransBo.getContractType());
        dataJson.put(GwParamKeyConstant.FILE_PATHS, targetContracts);

        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NOTIFY,
                JSON.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("国民信托文件通知返回为空");
            notifyResult = blankResult("文件通知接口返回报文为空");
        }
        return notifyResult;
    }

    private ContractNotifyResult doSendMsg(LendTransBo lendTransBo, TransCodeEnum transCodeEnum, JSONObject dataJson) {
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), transCodeEnum,
                JSON.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("国民信托合同通知返回为空, transCode={}", transCodeEnum);
            notifyResult = blankResult("合同通知接口返回报文为空");
        }
        return notifyResult;
    }

    private List<String> filterTargetContracts(List<String> contractNames) {
        if (CollectionUtils.isEmpty(contractNames)) {
            return Lists.newArrayList();
        }
        return contractNames.stream()
                .filter(this::isTargetContract)
                .collect(Collectors.toList());
    }

    private boolean isTargetContract(String contractName) {
        return StringUtils.isNotBlank(contractName)
                && StringUtils.containsIgnoreCase(contractName, TARGET_CONTRACT);
    }

    private ContractNotifyResult successResult() {
        return ContractNotifyResult.builder().status(StatusEnum.SUCCESS).build();
    }

    private ContractNotifyResult blankResult(String msg) {
        return ContractNotifyResult.builder()
                .status(StatusEnum.FAIL)
                .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                .retMsg(msg)
                .build();
    }
}
