package cn.caijiajia.fundcore.service.gateway.fundgw;

import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.common.IBaseResult;
import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.fundgw.FundGwConfigBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.config.GwConfig;
import cn.caijiajia.fundcore.service.gateway.fundgw.factory.FundgwSendMsgCustomFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.factory.IFundGwMatchFundGwConfigHandlerFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.factory.impl.DefaultMatchFundGwConfigService;
import cn.caijiajia.fundcore.service.gateway.fundgw.service.IFundgwSendMsgService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageRequestHead;
import cn.caijiajia.fundgwfeign.send.service.TransmissionSendService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 网关适配器
 *
 * @Author wangjingyuan
 * @Date 2019-05-07 11:55
 * @Version 1.0
 **/
@Slf4j
@Component
public class FundGatewayAdaptor {


    @Value("${fundCore.isNewStruct:false}")
    private boolean isNewStruct;
    @Autowired
    private GwConfig gwConfig;
    @Autowired
    private Configs config;
    @Autowired
    private TransmissionSendService transmissionSendService;
    @Autowired
    private FundgwSendMsgCustomFactory sendMsgCustomFactory;

    @Autowired
    private List<IFundGwMatchFundGwConfigHandlerFactory> fundGwMatchFundGwConfigHandlerFactories;

    @Autowired
    private DefaultMatchFundGwConfigService defaultMatchFundGwConfigService;


    /**
     * gw配置key连接符
     */
    private static final String KEY_JOIN = "_";

    /**
     * 网关接口id
     */
    private static final String GW_INTERFACE_ID = "interfaceId";

    /**
     * 网关appId
     */
    private static final String GW_APP_ID = "appId";


    /**
     * 网关客户端发送报文
     *
     * @param bankCode     资方code
     * @param businessType 业务类型
     * @param req          报文请求
     * @return <K> 网关返回需要转换的类
     */
    public <T extends IBaseResult> T sendMsg(@NotNull(message = "资方信息不能为空") String bankCode, TransCodeEnum businessType,
                                             String req, Class<T> clazz) {
        try {
            // fixme 众邦所有接口请求网关前，生成流水号，待前置
            IFundgwSendMsgService service = sendMsgCustomFactory.getFundgwSendMsgService(bankCode);
            req = service.preSendMsgHandle(bankCode, req);

            Tuple<String, String> fundGwConfig = getFundGwConfig(bankCode, businessType);
            return sendMessageToFundGw(fundGwConfig, req, clazz);
        } catch (Exception e) {
            log.warn(String.format("%s,%s调用网关异常", bankCode, businessType), e);
        }

        return null;
    }

    /**
     * 通过 FundGwBo 对象发送消息到网关
     *
     * @param fundGwBo 包含资方信息和业务类型的对象
     * @param req      要发送的报文请求
     * @param clazz    网关返回需要转换的类的 Class 对象
     * @param <T>      泛型类型，需继承自 IBaseResult
     * @return 转换后的网关响应对象，如果出现异常或通信失败则返回 null
     */
    public <T extends IBaseResult> T sendMsgByFundGwBo(FundGwBo fundGwBo, String req, Class<T> clazz) {
        // 获取匹配 FundGwConfig 的工厂
        IFundGwMatchFundGwConfigHandlerFactory matchFactory = getFundGwMatchInterfaceIdHandlerFactory(fundGwBo);
        // 通过工厂获取匹配的 FundGwConfig 对象
        FundGwConfigBo matchFundGwConfig = matchFactory.getMatchFundGwConfig(fundGwBo);
        if (matchFundGwConfig == null) {
            log.warn("网关请求参数:{},{},gw配置参数为空", fundGwBo.getBankCode(), fundGwBo.getBusinessType());
            return null;
        }
        String appId = matchFundGwConfig.getAppId();
        String interfaceId = matchFundGwConfig.getInterfaceId();

        GateWayMessageRequest gateWayMessageRequest = buildGwReq(interfaceId, appId, req);
        GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);

        if (!gwResp.getHead().isSuccess()) {
            log.warn("网关{},{},{}通信失败", interfaceId, appId, req);
            return null;
        }
        try {
            T resp = JSONObject.parseObject(gwResp.getMessageBody(), clazz);
            return resp;
        } catch (Exception e) {
            log.warn("{} message转换返回类异常,exception:{}", gwResp.getMessageBody(), e.getMessage());
        }
        return null;
    }

    /**
     * 获取匹配 FundGwBo 的 IFundGwMatchFundGwConfigHandlerFactory 实例
     * 遍历所有的 IFundGwMatchFundGwConfigHandlerFactory 实例，找到支持当前 FundGwBo 的工厂实例，
     * 如果没有找到，则使用默认的匹配服务实例。
     *
     * @param fundGwBo 包含资方信息和业务类型的对象，用于匹配合适的工厂实例
     * @return 匹配的 IFundGwMatchFundGwConfigHandlerFactory 实例，如果没有匹配到则返回默认实例
     */
    private IFundGwMatchFundGwConfigHandlerFactory getFundGwMatchInterfaceIdHandlerFactory(FundGwBo fundGwBo) {
        return fundGwMatchFundGwConfigHandlerFactories.stream()
                .filter(porter -> porter.support(fundGwBo))
                .findFirst()
                .orElseGet(() -> defaultMatchFundGwConfigService);
    }


    private <T extends IBaseResult> T sendMessageToFundGw(Tuple<String, String> fundGwConfig, String req, Class<T> clazz) {
        String interfaceId = fundGwConfig.getLeft();
        String appId = fundGwConfig.getRight();
        GateWayMessageRequest gateWayMessageRequest = buildGwReq(interfaceId, appId, req);
        GateWayMessageResponse gwResp = transmissionSendService.send(gateWayMessageRequest);

        if (!gwResp.getHead().isSuccess()) {
            log.warn("网关{},{},{}通信失败", interfaceId, appId, req);
            return null;
        }
        try {
            T resp = JSONObject.parseObject(gwResp.getMessageBody(), clazz);
            return resp;
        } catch (Exception e) {
            log.warn("{} message转换返回类异常,exception:{}", gwResp.getMessageBody(), e.getMessage());
        }
        return null;
    }

    /**
     * 读取配置的接口信息
     *
     * @param bankCode
     * @param businessType
     * @return
     */
    public Tuple<String, String> getFundGwConfig(String bankCode, TransCodeEnum businessType) {
        JSONObject fundGwConfig = getFundGwConfigByKey(bankCode, businessType);
        // 判断是否有资产包对应的值
        String assetIdByThreadLocal = AssetInfoThreadLocal.getAssetIdThreadLocal();
        JSONObject assetFundGwConfig = Strings.isNullOrEmpty(assetIdByThreadLocal) ? null : fundGwConfig.getJSONObject(assetIdByThreadLocal);
        if (assetFundGwConfig != null) {
            String interfaceId = assetFundGwConfig.getString(GW_INTERFACE_ID);
            String appId = assetFundGwConfig.getString(GW_APP_ID);
            if (Strings.isNullOrEmpty(interfaceId) || Strings.isNullOrEmpty(appId)) {
                log.warn("网关请求参数:{},{},gw配置参数为空", bankCode, businessType);
                return null;
            }
            return new Tuple<>(interfaceId, appId);
        } else {
            String interfaceId = (String) fundGwConfig.get(GW_INTERFACE_ID);
            String appId = (String) fundGwConfig.get(GW_APP_ID);
            if (Strings.isNullOrEmpty(interfaceId) || Strings.isNullOrEmpty(appId)) {
                log.warn("网关请求参数:{},{},gw配置参数为空", bankCode, businessType);
                return null;
            }
            return new Tuple<>(interfaceId, appId);
        }
    }

    /**
     * 封装网关请求报文
     *
     * @param interfaceId
     * @param appId
     * @param messageBody
     * @return
     */
    private GateWayMessageRequest buildGwReq(String interfaceId, String appId, String messageBody) {
        return GateWayMessageRequest.builder().appId(appId)
                .head(MessageRequestHead.builder().createDate(DateUtils.getCurrentTime(DateStyle.YYYY_MM_DD_HH_MM))
                        .msgDirect(gwConfig.getMsgDirect()).version(gwConfig.getVersion()).uid(UUID.randomUUID().toString())
                        .receiveSystem(gwConfig.getReceiveSystem()).sendSystem(gwConfig.getSendSystem())
                        .requestMsgId(UUID.randomUUID().toString()).build())
                .messageBody(messageBody)
                .interfaceId(interfaceId).build();
    }


    public JSONObject getFundGwConfigByKey(String bankCode, TransCodeEnum businessType) {
        Map<String, String> fundGwMapping = config.getFundGwMapping();
        if (MapUtils.isEmpty(fundGwMapping)) {
            log.warn("网关请求参数:{},{},找不到对应的gw映射", bankCode, businessType);
            return null;
        }

        return JSON.parseObject(fundGwMapping.get(bankCode + KEY_JOIN + businessType.name()));
    }

    public boolean containsFundGwConfigByKey(String bankCode, TransCodeEnum businessType) {
        Map<String, String> fundGwMapping = config.getFundGwMapping();
        if (MapUtils.isEmpty(fundGwMapping)) {
            log.warn("网关请求参数:{},{},找不到对应的gw映射", bankCode, businessType);
            return false;
        }

        return fundGwMapping.containsKey(bankCode + KEY_JOIN + businessType.name());
    }

}
