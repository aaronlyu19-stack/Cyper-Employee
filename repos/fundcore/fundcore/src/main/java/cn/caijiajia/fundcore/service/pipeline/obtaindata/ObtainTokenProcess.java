package cn.caijiajia.fundcore.service.pipeline.obtaindata;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainTokenBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainTokenResp;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * 用于获取token令牌
 *
 * Created by huangshimin on 2019-09-30.
 */
@Slf4j
@Component
public class ObtainTokenProcess extends AutoNameProcess<ObtainTokenBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Resource(name = "fundcore")
    private RedisClient client;

    @Override
    protected ProcessResult doProcess(ProcessContext<ObtainTokenBo> processContext, ObtainTokenBo obtainTokenBo) {
        JSONObject dataJson = new JSONObject();
        dataJson.put(GwParamKeyConstant.DATA, new JSONObject());

        ObtainTokenResp obtainTokenResp = fundGatewayAdaptor.sendMsg(obtainTokenBo.getBank(), TransCodeEnum.OBTAIN_TOKEN, JSONObject.toJSONString(dataJson), ObtainTokenResp.class);
        if (null != obtainTokenResp && StatusEnum.SUCCESS == obtainTokenResp.getStatus()) {
            //成功后将token值重新放进redis中
            String tokenKey = String.join(":", "fundcore", "token", obtainTokenBo.getBank());
            client.getRedisOps().opsForValue().set(tokenKey,obtainTokenResp.getAccessToken(),obtainTokenBo.getTimeOut(),TimeUnit.SECONDS);
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("Token not obtained");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
