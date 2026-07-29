package cn.caijiajia.hbloandeal.service.limit;

import cn.caijiajia.hbloandeal.common.CommonReqParams;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.riskaccountengine.common.req.NotifySyncLightAssetsLimitsReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.service.limit
 * @date:2020/9/2
 **/
@Slf4j
@Service
public class LightLimitSyncService {

    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    /**
     * 同步轻资产额度;
     */
    public void notifySyncLightAssetsLimits(String uid) {
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        executorService.submit(() -> {
            commonReqParams.applyToCurrentThread();
            try {
                List<GetLimitResp> getLimitResps = creditAccountFeignClient.listLimits(uid, null, null);
                List<GetLimitResp> lightLimts = getLimitResps.stream().filter(getLimitResp -> getLimitResp.getBusinessType().contains("$")).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(lightLimts)) {
                    lightLimts.forEach(getLimitResp -> {
                        String[] bizType = getLimitResp.getBusinessType().split("\\$");
                        if (bizType.length > 1) {
                            String bank = assetBankConfigService.getBank(bizType[1]);
                            if (StringUtils.isNotEmpty(bank) && assetBankConfigService.assetOnLine(bank, bizType[1])) {
                                creditAccountFeignClient.notifySyncLightAssetsLimits(NotifySyncLightAssetsLimitsReq.builder()
                                        .uid(uid)
                                        .bank(bank)
                                        .assetId(bizType[1])
                                        .isSync(false)
                                        .build());


                            }
                        }
                    });
                }
            } catch (Exception e) {
                log.warn("异步同步额度失败,uid:{}", uid);
            }
        });
    }

}
