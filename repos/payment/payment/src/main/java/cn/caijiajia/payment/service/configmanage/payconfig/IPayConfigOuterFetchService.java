package cn.caijiajia.payment.service.configmanage.payconfig;

import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoOverviewReq;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoReq;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoOverviewResp;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoResp;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public interface IPayConfigOuterFetchService {

    MerchantIdInfoOverviewResp fetchMerchantIdInfoOverview(MerchantIdInfoOverviewReq req);

    MerchantIdInfoResp fetchMerchantIdInfo(MerchantIdInfoReq req);
}
