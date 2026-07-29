package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.common.response.ContractChannelResp;
import cn.caijiajia.paymentengine.common.vo.ContractChannelVo;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.ICardManageService;
import cn.caijiajia.paymentengine.util.RespUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 卡管理
 * @description: 卡管理
 * @author: wuqingwu
 * @create: 2024/10/12 10:46
 */
@Service
@Slf4j
public class CardManageServiceImpl implements ICardManageService {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private FundConfigCenter fundConfigCenter;

    /**
     * 卡签约渠道查询
     * @param contractChannelReq 请求信息
     * @return 签约渠道
     */
    @Override
    public ContractChannelResp queryContractChannel(ContractChannelReq contractChannelReq) {
        ContractChannelResp contractChannelResp = ContractChannelResp.builder().build();

        ChannelContractInfoResp channelContractInfoResp = paymentValidationClient.querySignContractInfo(contractChannelReq.getUid(), contractChannelReq.getCardNo());
        if(channelContractInfoResp != null && CollectionUtils.isNotEmpty(channelContractInfoResp.getContractInfoList())){
            //签约确定信息
            List<ContractChannelVo> contractChannelVoList = Lists.newArrayList();
            channelContractInfoResp.getContractInfoList().forEach(contractInfo -> {
                contractChannelVoList.add(ContractChannelVo.builder()
                        .cardNo(contractInfo.getCardNo())
                        .contractNo(contractInfo.getContractNo())
                        .signAt(contractInfo.getSignAt())
                        .thirdPartyChannel(contractInfo.getThirdPartyChannel())
                        .thirdPartyContractChannel(contractInfo.getThirdPartyContractChannel())
                        .build());
            });
            contractChannelResp.setContractChannelVoList(contractChannelVoList);
        }

        //资方信息任一为空直接返回
        if(contractChannelReq.getAssetBank() == null || StringUtils.isBlank(contractChannelReq.getAssetId())){
            return RespUtil.createSuccessResp(contractChannelResp);
        }
        //资方信息不为空，查询资金配置中心配置的资方签约渠道列表
        List<String> signChannelList = fundConfigCenter.querySignChannel(contractChannelReq.getAssetBank().name(), contractChannelReq.getAssetId());
        contractChannelResp.setFundSignChannelList(signChannelList);

        return RespUtil.createSuccessResp(contractChannelResp);
    }
}
