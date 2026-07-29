package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.hbloandeal.common.bo.LendInfoBo;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author: 黄昊
 * @date: 2025/2/17 4:36 PM
 * 借款信息获取处理类
 */
@Service
@Slf4j
public class LendInfoService {


    @Autowired
    private LendV2CacheService cacheService;


    /**
     * 根据loanLifeToken获取借款信息
     *
     * @param loanLifeToken 借款唯一流水号
     * @return 借款信息
     */
    public LendInfoBo getLendInfo(String loanLifeToken) {
        LendInfoBo lendInfo = new LendInfoBo();
        if (StringUtils.isBlank(loanLifeToken)) {
            return lendInfo;
        }
        try {
            // 获取assetBank
            String assetBank = cacheService.getAssetBank(loanLifeToken);
            String assetId = cacheService.getAssetProductId(loanLifeToken);
            lendInfo.setAssetBank(assetBank);
            lendInfo.setAssetId(assetId);
        } catch (Exception e) {
            log.warn("根据loanLifeToken获取借款信息异常，{}", loanLifeToken, e);
        }
        return lendInfo;
    }

}
