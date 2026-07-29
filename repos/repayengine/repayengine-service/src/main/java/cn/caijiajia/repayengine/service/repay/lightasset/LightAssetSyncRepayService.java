package cn.caijiajia.repayengine.service.repay.lightasset;

import cn.caijiajia.repayengine.common.req.LightAssetSyncExpireReq;
import cn.caijiajia.repayengine.common.req.LightAssetSyncVerifyReq;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncExpireResp;
import cn.caijiajia.repayengine.common.resp.LightAssetSyncVerifyResp;

/**
 * 轻资产同步还款服务接口
 * Vl3.2.0 先提交再验码模式
 *
 * @author RepayEngine
 */
public interface LightAssetSyncRepayService {

    /**
     * 验证短信验证码
     * 验证成功后，设置 verifyCompleted 标记，触发业务流继续执行
     *
     * @param req 验码请求
     * @return 验码响应
     */
    LightAssetSyncVerifyResp verify(LightAssetSyncVerifyReq req);

    /**
     * 失效还款申请
     * 用户取消或超时时调用，通知百融取消本次扣款
     *
     * @param req 失效请求
     * @return 失效响应
     */
    LightAssetSyncExpireResp expire(LightAssetSyncExpireReq req);
}