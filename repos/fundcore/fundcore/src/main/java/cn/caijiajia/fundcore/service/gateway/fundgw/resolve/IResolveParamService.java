package cn.caijiajia.fundcore.service.gateway.fundgw.resolve;

import cn.caijiajia.fundcore.bo.callback.CallBackBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;

/**
 * 解析决策流及参数
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 14:39
 * @Version 1.0
 **/
public interface IResolveParamService {


    /**
     * 解析原始类及参数
     *
     * @param bank
     * @param transCode
     * @param resp
     * @return
     */
    CallBackBo resolve(String bank, TransCodeEnum transCode, GateWayMessageRequest resp);

}
