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
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.QhjtContractUrlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 奇虎金条协议查询
 * <p>
 * 注：由{@link QhjtContractUrlService} 迁移而来
 * </p>
 *
 * @author liuchenglong
 * @date 2024/03/28/14:39
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.QHJT, supportBanks = {BankEnum.BILIBAO})
@RequiredArgsConstructor
public class QhjtMultiContractUrlServiceImpl implements MultiContractUrlService {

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
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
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
        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(
                bank,
                TransCodeEnum.CONTRACT_URL,
                JSON.toJSONString(dataJson),
                ContractUrlResp.class);

        return assembleListContractUrlResp(contractUrlResp);
    }
}
