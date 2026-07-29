package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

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
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 合同通知通用Service
 *
 * @Author wangjingyuan
 * @Date 2019-06-10 14:52
 * @Version 1.0
 **/
@Slf4j
@Service
@Primary
public class CommonContractNotifyService implements IContractNotifyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private Configs configs;

    /**
     * 合同上传完成通知
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {

        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getLendProcess().getLendResult().getApplyNo();

        JSONObject dataJson = new JSONObject();
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractName", contractName);
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg("合同通知接口返回报文为空").build();
        }
        return notifyResult;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getApplyNo();

        JSONObject dataJson = new JSONObject();
        dataJson.put("assetId", lendTransBo.getAssetId());
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractNames", contractNames);
        dataJson.put("dstPath", lendTransBo.getDstPath());
        dataJson.put("certTypeEnum", lendTransBo.getCertTypeEnum());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.put("data", data));
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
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
        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        String applyNo = lendTransBo.getApplyNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put("dataJson", lendTransBo.getDataJson());
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY_QUERY,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("合同通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg("合同通知接口返回报文为空").build();
        }
        return notifyResult;
    }

    /**
     * 合同上传完成通知
     *
     * @param fileNotifyTransBo
     * @return
     */
    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo fileNotifyTransBo) {
        JSONObject dataJson = new JSONObject();
        String bank = fileNotifyTransBo.getBank();
        String idCardNo = fileNotifyTransBo.getUserIdCardNo();
        dataJson.put(GwParamKeyConstant.REQUEST_NO, fileNotifyTransBo.getTransferSeq());
        dataJson.put(GwParamKeyConstant.ENTRUST_DT, new Date());
        dataJson.put(GwParamKeyConstant.APPLY_NO, fileNotifyTransBo.getTransferSeq());
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, idCardNo);
        dataJson.put(GwParamKeyConstant.FILE_TYPE, fileNotifyTransBo.getContractType());
        dataJson.put(GwParamKeyConstant.FILE_PATHS, fileNotifyTransBo.getContractNames());
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(fileNotifyTransBo.getBank(), TransCodeEnum.CONTRACT_NOTIFY,
                JSONObject.toJSONString(dataJson), ContractNotifyResult.class);
        if (notifyResult == null) {
            log.warn("文件通知返回为空");
            // 合同通知类接口应该为可重试接口，故设置为fail
            notifyResult = ContractNotifyResult.builder().status(StatusEnum.FAIL).retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg("文件通知接口返回报文为空").build();
        }
        return notifyResult;
    }
}
