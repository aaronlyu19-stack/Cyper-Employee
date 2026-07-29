package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.request.UnBindCardCheckReq;
import cn.caijiajia.paymentengine.common.request.UnBindCardReq;
import cn.caijiajia.paymentengine.common.response.UnBindCardCheckResp;
import cn.caijiajia.paymentengine.common.response.UnBindCardResp;

/**
 * 解绑卡服务
 * @author: wuqingwu
 * @create: 2024/12/12 15:04
 */
public interface IUnBindCardService {
    /**
     * 解绑卡流程
     * @param unBindCardReq 解绑卡请求对象
     * @return 解绑卡结果
     */
    UnBindCardResp unBindCard(UnBindCardReq unBindCardReq);

    /**
     * 解绑卡校验流程（不进行数据库操作）
     * 与 unBindCard 方法的区别：
     * 1. 不检查数据库中是否存在重复申请
     * 2. 不记录失败信息到数据库
     * 3. 仅执行业务规则校验，不涉及数据持久化操作
     *
     * 适用场景：前置校验、预校验等不需要实际落库的场景
     *
     * @param unBindCardCheckReq 解绑卡校验请求对象
     * @return 解绑卡校验结果
     */
    UnBindCardCheckResp unBindCardCheck(UnBindCardCheckReq unBindCardCheckReq);
}
