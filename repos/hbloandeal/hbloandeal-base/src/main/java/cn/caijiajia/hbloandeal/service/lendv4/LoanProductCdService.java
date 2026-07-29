package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 借款productCd管理
 *
 * @author gyk
 * @date 2022/10/31 2:35 PM
 */
@Slf4j
@Service
public class LoanProductCdService {

    @Autowired
    private LendV2CacheService lendV2CacheService;

    private static final String DS_ZIRU_HUGE_LOAN = "DS_ZIRU_HUGE_LOAN";

    private static final String DS_CHANNEL = "hb_ds";


    /**
     * 构建产品Cd
     *
     * @param loanLifeToken 借款生命周期
     * @return 产品Cd
     */
    public String buildProductCd(String loanLifeToken) {
        try {
            //树桑梓如需求
            if (DS_CHANNEL.equals(ParameterThreadLocal.getRequestChannel())) {
                String productCd = lendV2CacheService.queryProductCd(loanLifeToken);
                if (DS_ZIRU_HUGE_LOAN.equals(productCd)) {
                    return DS_ZIRU_HUGE_LOAN;
                }
            }
            //灵活还款需求后-优先判断le路由返回
            String productCd = lendV2CacheService.queryFreeRepayProductCd(loanLifeToken);
            if (StringUtil.isNullOrEmpty(productCd)) {
                productCd = lendV2CacheService.queryProductCd(loanLifeToken);
                if (StringUtil.isNullOrEmpty(productCd)) {
                    TryLendV2Req tryLendV2Req = lendV2CacheService.obtainCacheDataNullable(loanLifeToken).getTryLendV2Req();
                    if (null != tryLendV2Req){
                        productCd = tryLendV2Req.getProduct();
                    }
                }
            }
            return productCd;
        } catch (Exception e) {
            log.info("构建借款productCd异常:{}", JSON.toJSONString(e));
        }
        return null;
    }
}
