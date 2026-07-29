package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.*;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import cn.caijiajia.payment.feignclient.PaymentMgrFeignClient;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/04 10:27
 */
@Component
@Slf4j
public class PaymentValidationClient {

    @Autowired
    private ValidationFeignClient validationFeignClient;

    @Autowired
    private PaymentMgrFeignClient paymentMgrFeignClient;

    @Autowired
    private PaymentFeignClient paymentFeignClient;


    /**
     * 查询绑卡支持的银行列表
     * @param req
     * @return
     */
    public BindCardSupportBankListResp getSupportBankList(BindCardSupportBankListReq req){
        return validationFeignClient.getSupportBankList(req);
    }

    /**
     * 获取绑卡申请参数
     * @param req
     * @return
     */
    public BindCardParamsResp getAppSignParams(BindCardParamsReq req){
        return validationFeignClient.getAppSignParams(req);
    }

    /**
     * 获取绑卡结果
     * @param req
     * @return
     */
    public SignLogResp getSignLog(SignLogReq req){
        return paymentMgrFeignClient.getSignLog(req);
    }


    public TransDetailResp getTransDetail(TransDetailReq req){
        return paymentFeignClient.getTransDetail(req);
    }

    /**
     * 获取绑卡渠道
     * @param needValidationCardReq
     * @return
     */
    public List<NeedValidationCardResp> needContractValidCard(String uid, NeedValidationCardReq needValidationCardReq){
        return validationFeignClient.needContractValidCard(uid, Lists.newArrayList(needValidationCardReq));
    }
    /**
     * 协议预绑卡v2
     * @param preValidationCardReq
     * @return
     */
    public ContractValidationResp preValidationCardV2(PreValidationCardReq preValidationCardReq) {
        return validationFeignClient.preValidationCardV2(preValidationCardReq);
    }

    public ContractValidationResp doValidationCard(DoValidationCardReq doValidationCardReq) {
        return validationFeignClient.doValidationCard(doValidationCardReq);
    }

    public RefreshValidationResp refreshTrans(String uid, List<String> bizSerialList) {
        return validationFeignClient.refreshValidationTrans(RefreshValidationReq.builder().orderNoList(bizSerialList).uid(uid).build());
    }

    public ValidationResultResp cardValidationNotException(ValidationReq validationReq){
        return validationFeignClient.cardValidationNotException(validationReq);
    }

    public MerchPayResultResp merchPayV2(MerchPayFormReq req){
        return paymentFeignClient.merchPayV2(req);
    }

    public TransLogResp searchLogV2(String bizSerail, TransType transType){
        SearchLogForm searchLogForm = new SearchLogForm();
        searchLogForm.setBizSerial(bizSerail);
        searchLogForm.setTransType(transType);
        return paymentFeignClient.searchLogV2(searchLogForm);
    }

    /**
     * 同步协议号信息
     * @param shareSignContractReq 协议对象
     */
    public void batchSaveShareSignContract(ShareSignContractReq shareSignContractReq){
        ShareSignContractResponse signContractResponse = validationFeignClient.batchSaveShareSignContract(shareSignContractReq);
        if(signContractResponse == null || !CommonConst.SUCCESS.equals(signContractResponse.getResult())){
            throw PEExceptionUtils.newServerException(HBCode.SHARE_CONTRACT_INFO_ERROR);
        }
    }

    /**
     * 查询签约渠道
     * @param uid 用户标识，必传
     * @param cardNo 卡号，非必传
     * @return 签约渠道列表
     */
    public ChannelContractInfoResp querySignContractInfo(String uid,String cardNo){
        return validationFeignClient.querySignContractInfo(QueryChannelContractStatusReq.builder().uid(uid).cardNo(cardNo).build());
    }

}
