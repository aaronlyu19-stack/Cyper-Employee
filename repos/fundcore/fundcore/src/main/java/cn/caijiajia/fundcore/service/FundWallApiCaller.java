package cn.caijiajia.fundcore.service;

import cn.caijiajia.fundwall.common.req.GetAmcCompanyInfoReq;
import cn.caijiajia.fundwall.common.resp.GetAmcCompanyInfoResp;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用于处理调用 fundwall 的 API
 *
 * @auth ：majc
 * @date ：2025/7/22
 **/
@Slf4j
@Component
public class FundWallApiCaller {

    @Autowired
    private FundWallFeignClient fundWallFeignClient;

    /**
     * 获取amc公司信息
     *
     * @param amcCode
     * @return
     */
    public GetAmcCompanyInfoResp getAmcCompanyInfo(String amcCode) {
        try {
            GetAmcCompanyInfoResp amcCompanyInfo = fundWallFeignClient.getAmcCompanyInfo(GetAmcCompanyInfoReq.builder().amcCode(amcCode).build());
            return amcCompanyInfo;
        } catch (Exception e) {
            log.warn("FundWallAmcFeignClient.getAmcCompanyInfo,调用异常:{}", amcCode);
            return null;
        }
    }

}
