package cn.caijiajia.fundcore.service.gateway.fundgw.resolve.param;

import cn.caijiajia.fundcore.bo.callback.CallBackBo;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.resolve.IResolveParamService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;

/**
 * 抽象决策流和参数解析
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 14:50
 * @Version 1.0
 **/
public abstract class AbstractResolveParamService implements IResolveParamService {

    /**
     * 获取回调参数
     *
     * @param bank
     * @param transCode
     * @param resp
     * @return
     */
    @Override
    public CallBackBo resolve(String bank, TransCodeEnum transCode, GateWayMessageRequest resp) {
        return CallBackBo.builder()
                .bizKey(getBsKey(bank, transCode))
                .bizSerial(getBizSerial(bank, transCode, resp))
                .bizReqType(getRequestParamType(transCode))
                .callbackParam(getRequestParam(bank, transCode, resp))
                .build();
    }

    /**
     * 获取bsKey
     *
     * @param transCode
     * @return
     */
    protected abstract String getBsKey(String bank, TransCodeEnum transCode);

    /**
     * 获取业务流的bizSerial
     *
     * @param bank
     * @param transCode
     * @param req
     * @return
     */
    protected abstract String getBizSerial(String bank, TransCodeEnum transCode, GateWayMessageRequest req);

    /**
     * 获取业务流的参数类型，即T的类
     *
     * @param transCode
     * @return
     */
    protected abstract String getRequestParamType(TransCodeEnum transCode);

    /**
     * 获取业务流的参数
     *
     * @param bank
     * @param transCode
     * @param req
     * @return
     */
    protected abstract Object getRequestParam(String bank, TransCodeEnum transCode, GateWayMessageRequest req);
}
