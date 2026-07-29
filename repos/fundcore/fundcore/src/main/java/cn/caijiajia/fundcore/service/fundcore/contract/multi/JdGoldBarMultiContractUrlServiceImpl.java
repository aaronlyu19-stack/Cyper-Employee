package cn.caijiajia.fundcore.service.fundcore.contract.multi;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlReq;
import cn.caijiajia.fundcore.bo.contract.ListContractUrlResp;
import cn.caijiajia.fundcore.bo.credit.AgreementInfoResp;
import cn.caijiajia.fundcore.bo.credit.JtAgreementVo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfoWithBLOBs;
import cn.caijiajia.fundcore.domain.CreditPreInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.access.CreditAccessService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@SupportBank(BankEnum.JDGOLDBAR)
public class JdGoldBarMultiContractUrlServiceImpl implements MultiContractUrlService {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditAccessService creditAccessService;

    @Autowired
    private Configs configs;

    private static final String STATIC_AGREEMENT_URL = "staticAgreementUrl";
    private static final String STATIC_AGREEMENT_NAME = "staticAgreementName";

    @Override
    public ListContractUrlResp buildMultiProtocolTemp(ListContractUrlReq contractReq) {
        if (contractReq == null || StringUtils.isEmpty(contractReq.getUid())) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        if ("CREDIT_PROTOCOL".equals(contractReq.getContractType())){
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(contractReq.getUid(),
                    contractReq.getBankEnum(), TransType.CREDIT_ADMISSION.name());
            if (creditPreInfo == null) {
                return null;
            }
            dataJson.put(GwParamKeyConstant.UID, contractReq.getUid());
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
            dataJson.put(GwParamKeyConstant.SCENE, "CREDIT_PROTOCOL");
        }else if("LOAN_PROTOCOL".equals(contractReq.getContractType())){
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(contractReq.getUid(),
                    contractReq.getBankEnum(), TransType.LEND_ADMISSION.name());
            dataJson.put(GwParamKeyConstant.UID, contractReq.getUid());
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
            dataJson.put("loanTrailNo",creditPreInfo.getLoanTrailNo());
            dataJson.put(GwParamKeyConstant.SCENE, "LOAN_PROTOCOL");
        }
        return getResp(contractReq.getBankEnum(), dataJson, TransCodeEnum.QUERY_AGREEMENT);
    }

    @Override
    public ListContractUrlResp buildMultiContractUrl(ListContractUrlReq contractReq) {
        if (contractReq == null) {
            return null;
        }
        JSONObject dataJson = new JSONObject();
        if (StringUtils.isBlank(contractReq.getContractType()) || "LOAN_PROTOCOL".equals(contractReq.getContractType())){
            if (contractReq.getOrderNo() == null){
                return null;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractReq.getOrderNo());
            if (stageOrder == null) {
                return null;
            }
            if (StringUtils.isBlank(stageOrder.getLoanReceiptNo())){
                return null;
            }
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(stageOrder.getUid(),
                    contractReq.getBankEnum(), TransType.LEND_ADMISSION.name());
            if (creditPreInfo == null) {
                return null;
            }
            dataJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
            dataJson.put(GwParamKeyConstant.LOAN_NO,stageOrder.getLoanReceiptNo());
            dataJson.put(GwParamKeyConstant.SCENE, "LOAN_PROTOCOL");
        } else {
            CreditInfoWithBLOBs creditInfo = creditInfoService.queryCreditInfoWithBLOBs(CreditInfoCondition.builder()
                    .uid(contractReq.getUid())
                    .bank(contractReq.getBankEnum())
                    .assetId(contractReq.getBankEnum())
                    .build());
            if (creditInfo == null) {
                return null;
            }
            CreditPreInfo creditPreInfo = creditAccessService.selectLatestRecord(contractReq.getUid(),
                    contractReq.getBankEnum());
            if (creditPreInfo == null) {
                return null;
            }
            dataJson.put(GwParamKeyConstant.UID, contractReq.getUid());
            dataJson.put(GwParamKeyConstant.APPLY_NO, creditPreInfo.getApplyNo());
            dataJson.put(GwParamKeyConstant.SCENE, "CREDIT_PROTOCOL");
        }
        return getResp(contractReq.getBankEnum(),dataJson,TransCodeEnum.CONTRACT_URL);
    }


    private ListContractUrlResp getResp(String bank, JSONObject data, TransCodeEnum transCodeEnum) {
        ListContractUrlResp contractUrlResp = new ListContractUrlResp();
        AgreementInfoResp agreementInfoResp = fundGatewayAdaptor.sendMsg(bank, transCodeEnum,
                JSONObject.toJSONString(data), AgreementInfoResp.class);
        if (agreementInfoResp == null && TransCodeEnum.QUERY_AGREEMENT == transCodeEnum){
            Map<String, Object> properties = configs.getBankProperties().get(bank);
            if (properties!=null && properties.get(STATIC_AGREEMENT_URL) != null){
                String url = (String) properties.get(STATIC_AGREEMENT_URL);
                String name = (String) properties.get(STATIC_AGREEMENT_NAME);
                contractUrlResp.setStatus(StatusEnum.SUCCESS);
                ListContractUrlResp.Contract contract = new ListContractUrlResp.Contract();
                contract.setContractName(name);
                contract.setUrl(url);
                List<ListContractUrlResp.Contract> list = new ArrayList<>();
                list.add(contract);
                contractUrlResp.setContractList(list);
                return contractUrlResp;
            }
        }
        if(!StatusEnum.SUCCESS.equals(agreementInfoResp.getStatus())){
            contractUrlResp.setStatus(agreementInfoResp.getStatus());
            contractUrlResp.setRetCode(agreementInfoResp.getRetCode());
            contractUrlResp.setRetMsg(agreementInfoResp.getRetMsg());
            return contractUrlResp;
        }
        contractUrlResp = packageContractUrlResp(agreementInfoResp);
        return contractUrlResp;
    }

    private ListContractUrlResp packageContractUrlResp(AgreementInfoResp agreementInfoResp) {
        ListContractUrlResp resp = new ListContractUrlResp();
        if (CollectionUtils.isEmpty(agreementInfoResp.getAgreementList())){
            return null;
        }
        resp.setRetCode(agreementInfoResp.getRetCode());
        resp.setRetMsg(agreementInfoResp.getRetMsg());
        resp.setStatus(agreementInfoResp.getStatus());
        List<ListContractUrlResp.Contract> contractList = new ArrayList<>();
        for (int i = 0; i < agreementInfoResp.getAgreementList().size(); i++){
            ListContractUrlResp.Contract contract = new ListContractUrlResp.Contract();
            JtAgreementVo vo = agreementInfoResp.getAgreementList().get(i);
            contract.setContractName(vo.getName());
            contract.setUrl(vo.getUrl());
            contractList.add(contract);
        }
        resp.setContractList(contractList);
        return resp;
    }
}
