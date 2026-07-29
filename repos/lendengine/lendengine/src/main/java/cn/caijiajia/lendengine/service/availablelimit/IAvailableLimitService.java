package cn.caijiajia.lendengine.service.availablelimit;

import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.lendengine.common.req.LimitDetailReq;

/**
 * @Auther: houjun
 * @Date: 2018/6/3 15:22
 * @Description:
 */
public interface IAvailableLimitService {

    /**
     * 对于轻资产需传入assetBank与assetProductId
     *
     * @param input
     * @return
     * @see IAvailableLimitServiceV2#calcAvailableLimit(AvailableLimitInputV2)
     * 接口替换前需做评估和测试回归
     */
    @Deprecated
    AvailableLimitOutput calcAvailableLimit(AvailableLimitInput input);

    /**
     * 计算额度细节信息
     *
     * @param limitDetailReq
     * @return
     */
    LimitDetailOutput calcLimitDetail(LimitDetailReq limitDetailReq);

    /**
     * 获取轻资产额度
     *
     * @param input
     * @return
     */
    AvailableLimitOutput getAvailableLimitLight(AvailableLimitInput input);

    /**
     * 获取轻资产额度
     *
     * @param input
     * @return
     */
    AvailableLimitOutput getAvailableLimitLightByAccount(AvailableLimitInput input);

    /**
     * 判断轻资产是否开户
     *
     * @param uid uid
     * @return
     */
    Boolean hasLightAccount(String uid);

    /**
     * 同步轻资产
     */
    void syncLightAssertBanks(String uid, String accountType, String assetBank, String assetId, CreditAccountResp creditAccountResp, String bizSerial);
}
