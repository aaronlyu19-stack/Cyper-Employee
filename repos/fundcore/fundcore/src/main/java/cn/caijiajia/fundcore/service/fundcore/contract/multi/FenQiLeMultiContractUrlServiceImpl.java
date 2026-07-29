package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.FenQiLeContractUrlServiceImpl;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 分期乐协议查询
 * <p>
 * 注：由{@link FenQiLeContractUrlServiceImpl} 迁移而来
 * </p>
 *
 * @author liuchenglong
 * @date 2024/03/27/17:36
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FENQILEFUND, supportBanks = {BankEnum.PPDAIFUND, BankEnum.WXQZC, BankEnum.HBXJBANK})
@RequiredArgsConstructor
public class FenQiLeMultiContractUrlServiceImpl implements MultiContractUrlService {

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
        if (StringUtils.isEmpty(contractReq.getOrderNo())) {
            return null;
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (stageOrder == null || StringUtils.isBlank(stageOrder.getLoanReceiptNo())) {
            log.warn("入参缺失资方订单号loanReceiptNo, bank:{}, stageOrderNo:{}", bank, stageOrderNo);
            return null;
        }

        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(stageOrder.getUid(), bank);
        if (creditInfo == null) {
            log.warn("入参缺失bankAccountNo, bank:{}, stageOrderNo:{}", bank, stageOrderNo);
            return null;
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put("openId", creditInfo.getBankAccountNo());
        dataJson.put("orderId", stageOrder.getLoanReceiptNo());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put("protocolType", contractReq.getContractType());

        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(
                bank,
                TransCodeEnum.QUERY_POST_LEND_CONTRACT_URL,
                JSON.toJSONString(dataJson),
                ContractUrlResp.class);

        return assembleListContractUrlResp(contractUrlResp);
    }
}
