package cn.caijiajia.accountingoperation.service.accountadjust;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * date 2019/12/4
 * time 下午2:04
 *
 * @author lilongsheng
 */
@Service
@Slf4j
public class ManualAccountAdjustService {

    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private Configs configs;

    public void manualAdjust(String externalData) {
        externalData = StringUtils.isBlank(externalData) ? configs.getBatchAdjustParam() : externalData;
        if (StringUtils.isBlank(externalData)) {
            return;
        }
        try {
            List<AccountAdjustOrderReq> accountAdjustOrderReqs = JSON.parseObject(externalData, new TypeReference<List<AccountAdjustOrderReq>>() {
            });
            accountAdjustOrderReqs.forEach(v -> loanFeignClientProxy.accountAdjust(v));

        } catch (Exception e) {
            log.warn("手动调账失败", externalData);
        }
    }
}