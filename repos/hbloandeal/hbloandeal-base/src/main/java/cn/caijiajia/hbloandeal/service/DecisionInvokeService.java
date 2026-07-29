package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.bo.CardFilterCacheInfoBo;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.henginesdk.api.HEngineInvokeClient;
import cn.caijiajia.henginesdk.common.DecisionInvokeRequest;
import cn.caijiajia.henginesdk.common.DecisionInvokeResponse;
import cn.caijiajia.henginesdk.common.DecisionResponse;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * @author: 黄昊
 * @date: 2025/11/7 4:18 PM
 * @description: 策略通过jar包直接调相关方法
 */

@Service
@Slf4j
public class DecisionInvokeService {

    @Autowired
    private Configs configs;

    @Autowired
    private HEngineInvokeClient hEngineInvokeClient;


    /**
     * 通用Hengine策略调用方法
     * <p>
     * 封装了Hengine决策引擎的调用流程，包括请求构建、策略执行和结果解析。
     * 通过传入不同的参数、目标类型和决策Key，可复用于各种策略场景。
     * </p>
     *
     * @param params      策略调用请求参数，包含业务相关的输入数据
     * @param clazz       期望返回的结果类型，用于将策略执行结果反序列化为具体的业务对象
     * @param decisionKey 决策Key，用于从配置中获取对应的Hengine策略
     * @param <T>         泛型类型，表示返回结果的类型
     * @return 策略执行结果对象，如果调用失败或结果无效则返回null
     *
     * @see #analysisDecisionResponse(DecisionResponse, Class) 结果解析方法
     */

    public  <T> T handleDecisionInvoke(Map<String, Object> params, Class<T> clazz, String decisionKey) {
        try {
            // 策略调用
            DecisionInvokeRequest req = new DecisionInvokeRequest();
            req.setRequestParams(params);
            req.setBizSerial(UUID.randomUUID().toString());
            req.setDecisionKey(configs.getHengineStrategyMap().get(decisionKey));
            DecisionResponse<DecisionInvokeResponse> decisionResponse = hEngineInvokeClient.invoke(req);

            // 结果解析
            return this.analysisDecisionResponse(decisionResponse, clazz);
        } catch (Exception e) {
            log.warn("策略:{}调用异常", decisionKey,e);
            return null;
        }
    }

    /**
     * 解析DecisionResponse并转换为指定类型
     * 参考文档：<a href="https://wiki.caijj.net/pages/viewpage.action?pageId=377490444">...</a>
     *
     * @param decisionResponse hengine决策响应
     * @param clazz            要转换的目标类型
     * @param <T>              泛型类型
     * @return 解析后的对象，如果解析失败或结果无效则返回null
     */
    public <T> T analysisDecisionResponse(DecisionResponse<DecisionInvokeResponse> decisionResponse, Class<T> clazz) {

        boolean availableResult = Objects.equals(decisionResponse.getSuccess(), true)
                && Objects.nonNull(decisionResponse.getData())
                && decisionResponse.getData().isHasValidVersion();
        if (availableResult) {
            log.info("analysisDecisionResponse执行结果：{}", decisionResponse.getData().getResultDocuments());
            return JSON.parseObject(decisionResponse.getData().getResultDocuments(), clazz);
        } else {
            return null;
        }
    }

}
