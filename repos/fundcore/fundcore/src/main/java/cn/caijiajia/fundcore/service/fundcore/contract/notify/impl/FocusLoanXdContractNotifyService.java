package cn.caijiajia.fundcore.service.fundcore.contract.notify.impl;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ContractNotifyResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.trans.IFileNotifyTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.notify.IContractNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * 合同通知通用Service
 *
 * @Author huangshimin
 * @Date 2024-10-28 14:52
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanXdContractNotifyService implements IContractNotifyService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 合同上传完成通知
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, String contractName) {
        return null;
    }

    /**
     * 小贷用这个通知的方法
     *
     * @param lendTransBo
     * @param contractNames
     * @return
     */
    @Override
    public ContractNotifyResult notify(LendTransBo lendTransBo, List<String> contractNames) {
        // 授信业务类型或无申请号 无需通知
        String applyNo = lendTransBo.getApplyNo();
        if (BizSupportEnum.CREDIT.equals(lendTransBo.getBizSupport()) || StringUtils.isBlank(applyNo)) {
            return ContractNotifyResult.builder().status(StatusEnum.SUCCESS).build();
        }

        Date entrustDt = lendTransBo.getLendProcess().getEntrustDt();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendTransBo.getStageOrderNo());

        JSONObject dataJson = new JSONObject();
        dataJson.put("assetId", lendTransBo.getAssetId());
        dataJson.put("entrustDt", entrustDt);
        dataJson.put("applyNo", applyNo);
        dataJson.put(GwParamKeyConstant.STAGE_ORDER, order);
        dataJson.put("contractNames", contractNames);
        dataJson.put("dstPath", lendTransBo.getDstPath());
        dataJson.put("notifyType", TransCodeEnum.CONTRACT_NOTIFY.name());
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
        return null;
    }

    /**
     * 合同上传完成通知
     *
     * @param fileNotifyTransBo
     * @return
     */
    @Override
    public ContractNotifyResult notify(IFileNotifyTransBo fileNotifyTransBo) {
        return null;
    }
}
