package cn.caijiajia.payment.service.dao;

import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author LiLinZhi
 * @date 2018-04-10 上午10:34
 */
@Slf4j
@Service
public class SignContractNoService {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    /**
     * 根据卡号获取用户的协议支付号列表
     */
    public List<PaymentContractNoResp> getContractNoListByCardNoV2(String cardNo) {
        Preconditions.checkNotNull(cardNo, "cardNo不能为空");
        List<PaymentContractNoResp> contractNoRespList = Lists.newArrayList();

        Map<String, PaymentTransInfo> contractNoMap = getContractNosV2(cardNo);
        if (MapUtils.isEmpty(contractNoMap)) {
            return contractNoRespList;
        }

        for (Map.Entry<String, PaymentTransInfo> contractNoEntry : contractNoMap.entrySet()) {
            PaymentContractNoResp resp = new PaymentContractNoResp();
            PaymentTransInfo paymentTransInfo = contractNoEntry.getValue();
            resp.setCardNo(paymentTransInfo.getCardNo());
            resp.setUid(paymentTransInfo.getUid());
            resp.setMerchId(paymentTransInfo.getThirdPartyMerchId());
            resp.setCertificateNo(paymentTransInfo.getCertificateNo());
            resp.setChannel(contractNoEntry.getKey());
            resp.setCreatedAt(paymentTransInfo.getCreatedAt());

            PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
            PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
            resp.setContractNo(signContractNoLog.getContractNo());
            resp.setSilentSignFlag(signContractNoLog.getSilentSignFlag());

            contractNoRespList.add(resp);
        }
        return contractNoRespList;
    }

    private Map<String, PaymentTransInfo> getContractNosV2(String cardNo) {

        List<PaymentTransInfo> signContractNoLogs = paymentTransRepository.getCardSignSuccessChannelList(Lists.newArrayList(cardNo));

        if (CollectionUtils.isEmpty(signContractNoLogs)) {
            return null;
        }

        // 只返回用户和hb的签约记录
        signContractNoLogs = signContractNoLogs.stream()
                .filter(sign -> {
                    PaymentTransInfo.Extend extend = sign.fetchExtend();
                    PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
                    return StringUtils.isBlank(signContractNoLog.getShareFund());
                })
                .collect(Collectors.toList());

        // 每个渠道每个卡号只只有最新一条成功的记录是有效的
        Map<String, PaymentTransInfo> chanelContractNoMap = Maps.newHashMap();
        for (PaymentTransInfo contractNoLog : signContractNoLogs) {
            String channel = contractNoLog.getThirdPartyChannel();
            if (!chanelContractNoMap.containsKey(channel)) {
                chanelContractNoMap.put(channel, contractNoLog);
            }
        }

        return chanelContractNoMap;
    }

}
