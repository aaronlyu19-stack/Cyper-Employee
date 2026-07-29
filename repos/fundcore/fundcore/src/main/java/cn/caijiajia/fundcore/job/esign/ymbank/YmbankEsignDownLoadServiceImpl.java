package cn.caijiajia.fundcore.job.esign.ymbank;

import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * @author 黄士民
 * @date 2026/1/19 19:55
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.YMBANK)
public class YmbankEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate, String type) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        CustomerMainDto customerMainDto = fundCoreCustomerInfoService.queryCustomerMainInfo(order.getUid());
        CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(order.getUid());
        JSONObject param = new JSONObject();
        param.put(GwParamKeyConstant.USER_APPLY_INFO_RESP, customerMainDto);
        param.put(GwParamKeyConstant.STAGE_ORDER, order);
        param.put(GwParamKeyConstant.CREDIT_INFO, creditInfo);

        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_QUERY, param.toJSONString(), ObtainContractIdResp.class);
        if (obtainContractIdResp == null || obtainContractIdResp.getRespJson() == null) {
            log.warn("{}查询裕民银行协议回灌数据失败", orderNo);
            return;
        }
        downloadContract(order, obtainContractIdResp, param);
    }

    /**
     * 裕民银行合同回灌下载
     *
     * @param order 订单号
     * @param obtainContractIdResp
     * @param param
     */
    private void downloadContract(StageOrder order, ObtainContractIdResp obtainContractIdResp, JSONObject param) {
        JSONArray fileList = obtainContractIdResp.getRespJson().getJSONArray("fileList");
        for (Object file : fileList) {
            param.put("file", file);
            ObtainContractIdResp downloadResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.CONTRACT_DOWN,
                    param.toJSONString(), ObtainContractIdResp.class);
            if (!Objects.equals(downloadResp.getStatus(), StatusEnum.SUCCESS)) {
                log.warn("{}裕民执行协议回灌传输失败,订单号为:{}", order.getFund(), order.getStageOrderNo());
            }
        }
    }
}
