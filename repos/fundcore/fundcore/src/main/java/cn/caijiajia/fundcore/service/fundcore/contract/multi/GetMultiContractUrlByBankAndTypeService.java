package cn.caijiajia.fundcore.service.fundcore.contract.multi;


import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.configuration.ESignConfigs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author liuhai
 * @Date : 2024/7/26
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.HLFUND, supportBanks = {BankEnum.BRQXL, BankEnum.BRFUND, BankEnum.GOMEFUND, BankEnum.XIAOHUIFU, BankEnum.XYFUNDV2, BankEnum.LXJFUND, BankEnum.SMYFUNDV2})
public class GetMultiContractUrlByBankAndTypeService implements MultiContractUrlService {
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignConfigs eSignConfigs;


    @Autowired
    private CommonMultiContractUrlService commonMultiContractUrlService;

    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        if (StringUtils.isNotEmpty(contractReq.getUid())) {
            return commonMultiContractUrlService.buildMultiProtocolTemp(contractReq);
        }
        //针对授信相关协议返回,无uid
        //如果是配置的url,无需请求资方,则读取配置
        if (eSignConfigs.getEsignTemplate() != null && eSignConfigs.getEsignTemplate().containsKey(contractReq.getBankEnum())) {
            Map<String, String> esignMap = eSignConfigs.getEsignTemplate().get(contractReq.getBankEnum());
            ListContractUrlResp listContractUrlResp = new ListContractUrlResp();
            List<ListContractUrlResp.Contract> contractList = new ArrayList<>();
            esignMap.forEach((key, value) -> {
                ListContractUrlResp.Contract contract = new ListContractUrlResp.Contract();
                contract.setContractName(key);
                contract.setUrl(value);
                contractList.add(contract);
            });
            listContractUrlResp.setStatus(StatusEnum.SUCCESS);
            listContractUrlResp.setContractList(contractList);
            return listContractUrlResp;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("protocolType", contractReq.getContractType());
        dataJson.put("contractReq", contractReq);
        return getResp(contractReq.getBankEnum(), dataJson, TransCodeEnum.PROTOCOL_TEMP);
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getOrderNo())) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractReq.getOrderNo());
        if (stageOrder == null) {
            return null;
        }
        CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId())
                .build());
        if (creditInfo == null) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        dataJson.put("transSerial", stageOrder.getTransSerial());
        dataJson.put("bizSerial", stageOrder.getBizSerial());
        dataJson.put("stageOrderNo", stageOrder.getStageOrderNo());
        dataJson.put(GwParamKeyConstant.APPLY_NO, creditInfo.getRsv1());
        dataJson.put("creditNo", creditInfo.getCreditNo());
        dataJson.put("protocolType", contractReq.getContractType());
        dataJson.put("loanNo", stageOrder.getLoanReceiptNo());
        dataJson.put("certNo", creditInfo.getCertNo());
        dataJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
        return getResp(contractReq.getBankEnum(), dataJson, TransCodeEnum.CONTRACT_URL);
    }


    private ListContractUrlResp getResp(String bank, JSONObject data, TransCodeEnum transCodeEnum) {
        ListContractUrlResp contractUrlResp = fundGatewayAdaptor.sendMsg(bank, transCodeEnum,
                JSONObject.toJSONString(data), ListContractUrlResp.class);
        if (contractUrlResp == null || !StatusEnum.SUCCESS.equals(contractUrlResp.getStatus())) {
            return null;
        }
        return contractUrlResp;
    }
}
