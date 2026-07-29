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
import cn.caijiajia.fundcore.service.fundcore.contract.thridurl.CreditFlyContractUrlService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.APPLY_NO;

/**
 * 信用飞协议查询
 * <p>
 * 注：由{@link CreditFlyContractUrlService} 迁移而来
 * </p>
 *
 * @author liuchenglong
 * @date 2024/03/27/17:36
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CREDITFLY)
@RequiredArgsConstructor
public class CreditFlyMultiContactUrlServiceImpl implements MultiContractUrlService {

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
        dataJson.put(APPLY_NO, creditInfo.getRsv1());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put("tranNo", stageOrder.getTransSerial());
        dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
        ContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(
                bank,
                TransCodeEnum.SUPPLE_AUTH_QUERY,
                JSON.toJSONString(dataJson),
                ContractUrlResp.class);

        return assembleListContractUrlResp(contractUrlResp);
    }
}
