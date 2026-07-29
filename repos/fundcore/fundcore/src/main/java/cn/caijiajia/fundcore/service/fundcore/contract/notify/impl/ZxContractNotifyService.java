package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.IoUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Auhtor wuhongwei
 * @Date 2022/4/17
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK,supportBanks = {BankEnum.ZXXWDBANK})
public class ZxContractNotifyService implements IContractNotifyService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        if (BizSupportEnum.CREDIT == lendTransBo.getBizSupport()){
            return ContractNotifyResult.builder().status(StatusEnum.SUCCESS).build();
        }
        String creditApplyNo = lendTransBo.getLendProcess().getCreditApplyNo();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        JSONObject dataJson = new JSONObject();
        dataJson.put("creditApplyNo", creditApplyNo);
        dataJson.put("applyNo", applyNo);
        dataJson.put("contractNames", contractNames);
        dataJson.put("dstPath", lendTransBo.getDstPath());
        dataJson.put(GwParamKeyConstant.LEND_PROCESS_PARAM, lendTransBo.getLendProcess());
        Optional.ofNullable(lendTransBo.getDataJson()).ifPresent(data -> dataJson.put("data", data));
        ContractNotifyResult notifyResult = fundGatewayAdaptor.sendMsg(lendTransBo.getBank(), TransCodeEnum.UPLOAD_FILE,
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
        return null;
    }

    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo lendTransBo) {
        return null;
    }
}
