package cn.caijiajia.fundcore.service.gateway.fundgw;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.callback.CallBackBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.configuration.GwMapingConfigService;
import cn.caijiajia.fundcore.service.gateway.fundgw.resolve.DefaultResolveParamService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageResponseHead;
import cn.caijiajia.fundgwcommon.code.CommonCodes;
import cn.caijiajia.fundgwcommon.service.TransmissionAsyncCallback;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 网关异步回调接收类
 *
 * @Author wangjingyuan
 * @Date 2019-08-13 10:39
 * @Version 1.0
 **/
@Slf4j
@Service
public class FundGwCallback implements TransmissionAsyncCallback {

    @Autowired
    private GwMapingConfigService gwMapingConfigService;
    @Autowired
    private BankSupportCheckService bankSupportCheckService;
    @Autowired
    private DefaultResolveParamService resolveParamService;

    /**
     * 接收网关的异步回调内容
     *
     * @param gwMsgRequest
     * @param map
     * @return
     */
    @Override
    public GateWayMessageResponse callback(GateWayMessageRequest gwMsgRequest, Map<String, String> map) {
        log.info("接收到网关异步回调内容为：{}", JSONObject.toJSONString(gwMsgRequest));
        String appId = gwMsgRequest.getAppId();
        String interfaceId = gwMsgRequest.getInterfaceId();
        Tuple<String, TransCodeEnum> origTrans = gwMapingConfigService.getOrigTransInfo(appId, interfaceId);
        String bank = origTrans.getLeft();

        if (bankSupportCheckService.isAppSupportBank(bank)) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "应用不支持该资方业务");
        }
        // 查找决策流并执行
        handle(bank, origTrans.getRight(), gwMsgRequest);

        MessageResponseHead head = MessageResponseHead.builder()
                .code(CommonCodes.success.getCode())
                .desc(CommonCodes.success.getMessage()).build();
        return GateWayMessageResponse.builder().head(head).build();
    }

    /**
     * 执行业务处理
     *
     * @param bank
     * @param req
     */
    private void handle(String bank, TransCodeEnum transCode, GateWayMessageRequest req) {
        // 业务代码部分
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            // 获取解析参数
            CallBackBo mergeParam = resolveParamService.resolve(bank, transCode, req);
            // 执行回调
            BizFlowReq<Object> bizFlowReq = BizFlowReq.builder()
                    .bizKey(mergeParam.getBizKey())
                    .bizSerial(mergeParam.getBizSerial())
                    .requestParam(mergeParam.getCallbackParam())
                    .build();
            /*BizflowResp resp = bizFlowClient.callbackBizFlowAsyn(bizFlowReq, mergeParam.getBizReqType(), "MERGE");
            if (resp == null || resp.getResult() != BizFlowStatus.SUCCESS) {
                throw new CjjServerException(ErrorResponse.CALLBACK_ERROR_CODE, ErrorResponse.CALLBACK_ERROR_MSG);
            }*/
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

}
