package cn.caijiajia.fundcore.service.fundcore.contract.thridurl;

import cn.caijiajia.bankgateway.common.req.ContractReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ContractUrlResp;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 资方分期乐的查询用户已签署资金协议url
 *
 * @author wangyue
 */
@Slf4j
@Service(value = "fenQiLeContractUrlService")
@SupportBank(value = BankEnum.FENQILEFUND, supportBanks = {BankEnum.PPDAIFUND, BankEnum.WXQZC, BankEnum.HBXJBANK})
public class FenQiLeContractUrlServiceImpl implements IContractUrlService {

    @Resource
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource
    private CreditInfoService creditInfoService;

    @Resource
    private StageOrderService stageOrderService;

    @Override
    public String buildContractUrl(ContractReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getKey())) {
            return null;
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractReq.getKey());
        if (stageOrder == null || StringUtils.isBlank(stageOrder.getLoanReceiptNo())) {
            log.warn("入参缺失资方订单号loanReceiptNo");
            return null;
        }

        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        if (creditInfo == null) {
            log.warn("入参缺失bankAccountNo");
            return null;
        }

        JSONObject dataJson = new JSONObject();
        dataJson.put("openId", creditInfo.getBankAccountNo());
        dataJson.put("orderId", stageOrder.getLoanReceiptNo());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put("protocolType", contractReq.getContractType());

        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(contractReq.getBankEnum(), TransCodeEnum.QUERY_POST_LEND_CONTRACT_URL,
                JSON.toJSONString(dataJson), ContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }
        return contractUrlResp.getContractUrl();
    }
}
