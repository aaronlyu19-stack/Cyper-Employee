package cn.caijiajia.fundcore.job.esign.changyincfc;

import cn.caijiajia.contract.common.resp.ContractNeedRechargeQueryResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechargeToEsignService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author 黄士民
 * @date 2026/1/19 19:55
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CHANGYINCFC)
public class ChangyinCfcEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        List<ContractSignLog> contractSignLogList = contractSignLogService.queryContractSignLogByStatus(orderNo, ESignStateEnum.INIT.name());
        CustomerMainDto customerMainDto = fundCoreCustomerInfoService.queryCustomerMainInfo(order.getUid());
        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(order.getUid());
        JSONObject param = new JSONObject();
        param.put(GwParamKeyConstant.USER_APPLY_INFO_RESP, customerMainDto);
        param.put(GwParamKeyConstant.STAGE_ORDER, order);
        param.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);
        contractSignLogList.forEach(contract -> {
            param.put("contractCode", contract.getContractType());
            ObtainContractIdResp downloadResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_DOWN, param.toJSONString(), ObtainContractIdResp.class);
            if (!Objects.equals(downloadResp.getStatus(), StatusEnum.SUCCESS)) {
                log.warn("{}裕民执行协议回灌传输失败,订单号为:{}", order.getFund(), order.getStageOrderNo());
            }
        });


    }

}