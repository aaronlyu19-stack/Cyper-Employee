package cn.caijiajia.fundcore.service.fundcore.credit.sync;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.filter.IChannelFilter;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.sync.ICreditContractSyncExecutor;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.feignclient.PaymentFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.toMap;

/**
 * 协议号同步服务
 *
 * @Author wangjingyuan
 * @Date 2020/11/25 6:09 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractNoSyncService implements IContractNoSyncService {

    @Autowired
    private PaymentFeignClient paymentFeignClient;
    @Autowired
    private IChannelFilter channelFilter;
    @Autowired
    private FundCoreCustomerCardService fundCoreCustomerCardService;
    @Autowired
    private ICreditContractSyncExecutor syncExecutor;

    /**
     * 同步签约号
     *
     * @param bank
     * @param cardNo
     */
    @Override
    public void syncContractNo(String bank, String cardNo, String uid, LendTransBo lendTransBo) {
        // 获取签约信息
        Map<String, CreditContractInfo> creditContractInfos = getContractNo(cardNo);
        // 过滤签约信息
        List<CreditContractInfo> filteredChannels = channelFilter.getFilteredChannel(bank, creditContractInfos);
        if (CollectionUtils.isEmpty(filteredChannels)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, cardNo + "不存在可同步的签约协议");
        }
        // 执行签约信息同步
        for (CreditContractInfo creditContractInfo : filteredChannels) {
            syncExecutor.sync(bank, creditContractInfo, uid, lendTransBo);
        }
    }

    /**
     * 获取卡号的签约信息
     *
     * @param cardNo
     * @return
     */
    public Map<String, CreditContractInfo> getContractNo(String cardNo) {
        // 获取卡的预留手机号
        CustomerCardInfoBo card = fundCoreCustomerCardService.getCardByCardNo(null, cardNo, null, true);
        String phoneNo = Optional.ofNullable(card)
                .map(CustomerCardInfoBo::getMobile)
                .orElseThrow(() -> new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, cardNo + "缺少手机号"));

        // 获取卡的签约信息
        List<PaymentContractNoResp> contractNosByCardNo = paymentFeignClient.getContractNosByCardNo(cardNo);
        Map<String, CreditContractInfo> channelAndContractNos = contractNosByCardNo.stream()
                .collect(toMap(PaymentContractNoResp::getChannel,
                        resp -> CreditContractInfo.builder()
                                .channel(resp.getChannel())
                                .cardNo(resp.getCardNo())
                                .contractNo(resp.getContractNo())
                                .idNo(resp.getCertificateNo())
                                // 接口未提供手机号
                                .phoneNo(phoneNo)
                                .signDate(resp.getCreatedAt())
                                .cardVo(card)
                                // 商户号
                                .merchId(resp.getMerchId())
                                .build())
                );
        return channelAndContractNos;
    }

    public CustomerCardInfoBo getCardByCardNoV2(String cardNo) {
        // 获取卡的预留手机号
        return fundCoreCustomerCardService.getCardByCardNo(null, cardNo, null, true);
    }

    /**
     * 获取签约信息
     *
     * @param bank
     * @param cardNo
     * @return
     */
    @Override
    public List<CreditContractInfo> queryCreditContractInfos(String bank, String cardNo) {
        // 获取签约信息
        Map<String, CreditContractInfo> creditContractInfos = getContractNo(cardNo);
        // 过滤签约信息
        List<CreditContractInfo> filteredChannels = channelFilter.getFilteredChannel(bank, creditContractInfos);
        if (CollectionUtils.isEmpty(filteredChannels)) {
            throw new CjjClientException(ErrorResponse.REQ_PARAM_ERROR_CODE, cardNo + "不存在可同步的签约协议");
        }
        return filteredChannels;
    }
}
