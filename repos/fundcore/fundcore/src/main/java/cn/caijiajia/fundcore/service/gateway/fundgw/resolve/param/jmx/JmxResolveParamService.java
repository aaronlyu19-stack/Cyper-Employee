package cn.caijiajia.fundcore.service.gateway.fundgw.resolve.param.jmx;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.resolve.param.AbstractResolveParamService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 金美信回调解析
 *
 * @Author wangjingyuan
 * @Date 2019-08-15 14:54
 * @Version 1.0
 **/
@Slf4j
@Service
public class JmxResolveParamService extends AbstractResolveParamService {

    @Autowired
    private Configs configs;

    /**
     * 获取bsKey
     *
     * @param transCode
     * @return
     */
    @Override
    public String getBsKey(String bank, TransCodeEnum transCode) {
        switch (transCode) {
            case CREDIT_APPLY:
            case CREDIT_QUERY:
            case LEND_QUERY:
            case QUOTA_HANDLE:
                return configs.getLendBsKey().get(bank);
            default:
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的回调类型，待开发");
        }
    }

    /**
     * 获取业务流的bizSerial
     *
     * @param bank
     * @param transCode
     * @param req
     * @return
     */
    @Override
    public String getBizSerial(String bank, TransCodeEnum transCode, GateWayMessageRequest req) {

        String msgBody = req.getMessageBody();

        switch (transCode) {
            case CREDIT_APPLY:
            case CREDIT_QUERY:
                CreditApplyResult result = JSONObject.parseObject(msgBody, CreditApplyResult.class);
                result.getApplyNo();
                return null;
            case LEND_QUERY:
            case QUOTA_HANDLE:
                return configs.getLendBsKey().get(bank);
            default:
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的回调类型，待开发");
        }
    }

    /**
     * 获取业务流的参数类型，即T的类
     *
     * @param transCode
     * @return
     */
    @Override
    public String getRequestParamType(TransCodeEnum transCode) {
        switch (transCode) {
            case CREDIT_APPLY:
            case CREDIT_QUERY:
            case LEND_QUERY:
            case QUOTA_HANDLE:
                return LendTransBo.class.getName();
            default:
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的回调类型，待开发");
        }
    }

    /**
     * 获取业务流的参数
     *
     * @param bank
     * @param transCode
     * @param req
     * @return
     */
    @Override
    public Object getRequestParam(String bank, TransCodeEnum transCode, GateWayMessageRequest req) {
        String msgBody = req.getMessageBody();
        switch (transCode) {
            case CREDIT_APPLY:
            case CREDIT_QUERY:
                return JSONObject.parseObject(msgBody, CreditApplyResult.class);
            case LEND_QUERY:
            case QUOTA_HANDLE:
                return JSONObject.parseObject(msgBody, QuotaHandleResult.class);
            default:
                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未支持的回调类型，待开发");
        }
    }
}
