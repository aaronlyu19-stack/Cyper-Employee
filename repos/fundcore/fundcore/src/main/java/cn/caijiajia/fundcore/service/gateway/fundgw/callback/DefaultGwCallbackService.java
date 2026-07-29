package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.annotation.SupportBizEnum;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.callback.TransNotifyReqBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.event.FundGwCallbackEvent;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FundGwCallbackHandler;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.CommonConstant.FUNDCORE_BIZ_TYPE;

/**
 * 默认回调处理
 *
 * @Author wangjingyuan
 * @Date 2019-12-13 16:14
 * @Version 1.0
 **/
@Slf4j
@Service
@Order
public class DefaultGwCallbackService implements FundGatewayCallbackService {
    private static final String NOTIFY_REQ = "notifyReq";

    @Autowired
    private Configs configs;
    @Autowired
    private List<FundGwCallbackHandler> handlers;

    /**
     * 处理逻辑
     *
     * @param req
     * @param headerMap
     * @return
     */
    @Override
    public String handle(GateWayMessageRequest req, Map<String, String> headerMap) {
        log.info("fundcore收到网关回调，请求参数：{}", JSONObject.toJSONString(req));
        try {
            FundGwCallbackEvent event = buildEvent(req);
            DbKeyThreadlocalStore.setBankThreadLocal(event.getBank().name());
            FundGwCallbackHandler concreteHandler = findConcreteHandler(event);
            log.info("DefaultGwCallbackService.handle() choose FundGwCallbackHandler:{}", concreteHandler.getClass().getName());
            return Optional.ofNullable(concreteHandler).map(handler -> handler.handle(event)).orElseGet(() -> defaultHandle(req, headerMap));
        } catch (Exception e) {
            log.warn("执行回调处理失败", e);
            throw CommonExceptionFactory.callbackHandleException;
        } finally {
            // 清空数据库源
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }


    protected Tuple<BankEnum, BizSupportEnum> analyzeInfo(GateWayMessageRequest req) {
        Tuple<BankEnum, BizSupportEnum> tupleByConfig = analyzeInfo(req.getAppId(), req.getInterfaceId());
        if (tupleByConfig == null) {
            TransNotifyReqBo transNotifyReqBo = JSONObject.parseObject(req.getMessageBody(), TransNotifyReqBo.class);
            if (transNotifyReqBo != null && transNotifyReqBo.getBank() != null && transNotifyReqBo.getNotifyReq() != null && transNotifyReqBo.getFundcoreBizType() != null) {
                return new Tuple(transNotifyReqBo.getBank(), transNotifyReqBo.getFundcoreBizType());
            }
            return null;
        }
        return tupleByConfig;
    }

    protected String getContent(GateWayMessageRequest req) {
        String messageBody = req.getMessageBody();
        JSONObject reqJson = JSONObject.parseObject(messageBody);
        if (reqJson.containsKey(FUNDCORE_BIZ_TYPE)) {
            return reqJson.getString(NOTIFY_REQ);
        } else {
            return messageBody;
        }
    }

    /**
     * 解析资方及业务内容
     *
     * @param appId
     * @param interfaceId
     * @return
     */
    private Tuple<BankEnum, BizSupportEnum> analyzeInfo(String appId, String interfaceId) {
        // 查找接口及应用对应的key
        Optional<String> configInfoOpt = configs.getFundGwMappingConfigMap().entrySet().stream()
                .filter(entry -> appId.equals(entry.getValue().getAppId()) && interfaceId.equals(entry.getValue().getInterfaceId()))
                .map(entry -> entry.getKey())
                .findAny();

        if (configInfoOpt.isPresent()) {
            String mapKey = configInfoOpt.get();
            Optional<BankEnum> curBankOpt = Arrays.stream(BankEnum.values())
                    .filter(bankEnum -> mapKey.startsWith(bankEnum.name()))
                    .max(Comparator.comparing(bankEnum -> bankEnum.name().length()));
            Optional<BizSupportEnum> curBizSupport = Arrays.stream(BizSupportEnum.values())
                    .filter(bizSupportEnum -> mapKey.endsWith(bizSupportEnum.name()))
                    .max(Comparator.comparing(bizSupportEnum -> bizSupportEnum.name().length()));
            if (curBankOpt.isPresent() && curBizSupport.isPresent()) {
                BankEnum curBank = curBankOpt.get();
                BizSupportEnum bizSupport = curBizSupport.get();
                return new Tuple(curBank, bizSupport);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }


    private FundGwCallbackHandler findConcreteHandler(FundGwCallbackEvent event) {
        Optional<FundGwCallbackHandler> curHandler = handlers.stream().filter(handler -> {
            SupportBank supportBank = handler.getClass().getAnnotation(SupportBank.class);
            SupportBizEnum supportBizEnum = handler.getClass().getAnnotation(SupportBizEnum.class);
            if (supportBank != null && supportBizEnum != null) {
                return (supportBank.value() == event.getBank() || Arrays.asList(supportBank.supportBanks()).contains(event.getBank()))
                        && Arrays.asList(supportBizEnum.supportBiz()).contains(event.getBizSupport());
            }
            return false;
        }).findFirst();
        return curHandler.isPresent() ? curHandler.get() : Optional.ofNullable(handlers.stream().filter(handler -> {
            SupportBizEnum supportBizEnum = handler.getClass().getAnnotation(SupportBizEnum.class);
            SupportBank supportBank = handler.getClass().getAnnotation(SupportBank.class);
            return supportBank == null && Arrays.asList(supportBizEnum.supportBiz()).contains(event.getBizSupport());
        }).findFirst()).map(concreteHandler -> concreteHandler.get()).orElse(null);
    }

    /**
     * 是否支持处理
     *
     * @param request
     * @return
     */
    @Override
    public boolean canHandle(GateWayMessageRequest request) {
        return true;
    }


    private FundGwCallbackEvent buildEvent(GateWayMessageRequest req) {
        Tuple<BankEnum, BizSupportEnum> info = analyzeInfo(req);
        if (info == null) {
            throw CommonExceptionFactory.callbackHandleException;
        }
        FundGwCallbackEvent event = new FundGwCallbackEvent();
        event.setContent(getContent(req));
        event.setBank(info.getLeft());
        event.setBizSupport(info.getRight());
        TransNotifyReqBo transNotifyReqBo = JSONObject.parseObject(req.getMessageBody(), TransNotifyReqBo.class);
        if (transNotifyReqBo != null) {
            event.setNotSaveRedis(transNotifyReqBo.getNotSaveRedis());
        }
        return event;
    }

}
