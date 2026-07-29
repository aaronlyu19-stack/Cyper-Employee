package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.SmyFundContractUrlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 萨摩耶协议查询
 * <p>
 * 注：由{@link SmyFundContractUrlService} 迁移而来
 * </p>
 *
 * @author liuchenglong
 * @date 2024/03/28/15:00
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SMYFUND)
@RequiredArgsConstructor
public class SmyFundMultiContractUrlServiceImpl implements MultiContractUrlService {


    private final FundGatewayAdaptor fundGatewayAdaptor;
    private final CreditInfoService creditInfoService;
    private final StageOrderService stageOrderService;
    private final CommonMultiContractUrlService commonMultiContractUrlService;

    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        return commonMultiContractUrlService.buildMultiProtocolTemp(contractReq);
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        String stageOrderNo = contractReq.getOrderNo();
        String bank = contractReq.getBankEnum();

        if (StringUtils.isEmpty(stageOrderNo)) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(stageOrderNo);
        if (stageOrder == null) {
            return null;
        }
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(stageOrder.getUid(), bank);
        if (creditInfo == null) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("tranNo", stageOrder.getTransSerial());
        dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
        dataJson.put("uid", stageOrder.getUid());
        JSONObject jsonObject = JSON.parseObject(stageOrder.getRespInfo());
        JSONArray contractLists = Optional.ofNullable(jsonObject)
                .map(v -> v.getJSONObject("lendResult"))
                .map(lendResult -> lendResult.getJSONObject("lendExtParam"))
                .map(lendExtParam -> lendExtParam.getJSONArray("contract"))
                .filter(CollectionUtils::isNotEmpty)
                .orElse(null);
        Optional.ofNullable(contractLists)
                .map(v -> v.getJSONObject(0))
                .map(v -> v.getString("contractId"))
                .ifPresent(contractId -> dataJson.put("contractId", contractId));

        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(bank,
                TransCodeEnum.SUPPLE_AUTH_QUERY,
                JSON.toJSONString(dataJson),
                ContractUrlResp.class);

        return assembleListContractUrlResp(contractUrlResp);
    }
}
