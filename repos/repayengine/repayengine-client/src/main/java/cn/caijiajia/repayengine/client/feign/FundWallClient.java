package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.fundwall.common.req.GetAmcCompanyInfoReq;
import cn.caijiajia.fundwall.common.resp.GetAmcCompanyInfoResp;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.repayengine.client.convert.RepayClientMapping;
import cn.caijiajia.repayengine.client.wrapper.AmcCompanyWrapper;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Fundwall调用代理
 *
 * @author: wuqingwu
 * @create: 2025/07/10 15:10
 */
@Service
public class FundWallClient {


    @Autowired
    private FundWallFeignClient fundWallFeignClient;

    /**
     * 获取AMC机构信息
     * @param amcCode AMC code码
     * @return AMC机构信息
     */
    public AmcCompanyWrapper getAmcCompanyInfo(String amcCode){
        GetAmcCompanyInfoReq amcCompanyInfoReq = new GetAmcCompanyInfoReq();
        amcCompanyInfoReq.setAmcCode(amcCode);
        GetAmcCompanyInfoResp amcCompanyInfo = fundWallFeignClient.getAmcCompanyInfo(amcCompanyInfoReq);
        if(amcCompanyInfo == null){
            throw REExceptionUtils.newClientException(ErrorCode.RPC_RESPONSE_ERROR, "返回信息缺失");
        }
        return RepayClientMapping.INSTANCE.convertAmcCompanyWrapper(amcCompanyInfo);
    }
}
