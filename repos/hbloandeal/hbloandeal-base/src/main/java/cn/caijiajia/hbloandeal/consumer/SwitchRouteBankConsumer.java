package cn.caijiajia.hbloandeal.consumer;

import cn.caijiajia.hbloandeal.bo.IpAssetBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.ConfirmLendV2Service;
import cn.caijiajia.hbloandeal.service.lendv4.ProxyLendService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * LE轮询资方消息
 *
 * @author gyk
 * @date 2023/07/28
 */
@Slf4j
@Service
public class SwitchRouteBankConsumer {

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private ConfirmLendV2Service confirmLendV2Service;

    @Autowired
    private ProxyLendService proxyLendService;

    /**
     * @param message
     */
    public void receiveSwitchBankMsg(@Payload String message) {
        if (null == message) {
            log.error(ErrorResponseConstants.RECEIVE_NULL_MSG + "method :SwitchRouteBankConsumer.receiveSwitchBankMsg");
            return;
        }
        try {
            JSONObject jsonObject = JSONObject.parseObject(message);
            String assetBank = String.valueOf(jsonObject.get("assetBank"));
            String uid = String.valueOf(jsonObject.get("uid"));
            String bizSerial = String.valueOf(jsonObject.get("bizSerial"));
            List<IpAssetBo> proxyRandomBankList = lendUpgradeConfigs.getProxyRandomBankEndList();
            IpAssetBo ipAssetBo = proxyRandomBankList.stream().filter(x -> x.getAssetBank().equals(assetBank)).findFirst().orElse(null);
            if (null != ipAssetBo){
                log.info("LE轮询资方后网络代理随机域名:{}",message);
                ConfirmLendV2Req req = new ConfirmLendV2Req();
                req.setUid(uid);
                req.setAssetBank(assetBank);
                req.setLoanLifeToken(bizSerial);
                confirmLendV2Service.lendIpProxyInsert(req, ipAssetBo.getProxyCode(), proxyLendService.queryRandomIp(assetBank));
            }
        } catch (Exception e) {
            if (!(e instanceof CjjClientException)) {
                log.error("SwitchRouteBankConsumer.receiveSwitchBankMsg error:" + JSONObject.toJSONString(message), e);
                throw e;
            }
        }
    }

}
