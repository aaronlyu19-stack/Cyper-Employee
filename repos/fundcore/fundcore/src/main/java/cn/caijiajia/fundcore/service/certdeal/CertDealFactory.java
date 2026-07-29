package cn.caijiajia.fundcore.service.certdeal;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.fundcore.job.compensationCert.certdeal
 * @BelongsProject: fundcore
 * @Description：
 * @date 3/23/23 9:01 AM
 * @Version 1.0
 */
@Slf4j
@Component
public class CertDealFactory {


    @Autowired
    private List<CertDealService> supports;

    @Autowired
    private CommonCertDealImpl commonCertDeal;

    /**
     * 获取 handler
     *
     * @param bank
     * @return
     */
    public CertDealService getHandlerService(String bank) {
        List<CertDealService> handlerList =
                supports.stream().filter(supports -> supports.supportBanks().contains(bank)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(handlerList)) {
            return commonCertDeal;
        }
        log.info("获取执行器,{},{}", handlerList.size(), JSON.toJSONString(handlerList));
        return handlerList.get(0);
    }

}
