package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.domain.access.AccessStrategyOutBO;
import cn.caijiajia.channelcoreapi.service.access.AccessService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * 撞库校验
 *
 * @author 黄士民
 * @date 2024/12/25 11:02
 */
@Service
public class AccessCheck extends BaseAccessProcess {

    @Autowired
    private AccessService accessService;

    /**
     * 1.查询是否存在有效额度，即不存在有效额度，即可以发起撞库
     * 2.从资产车间，判断是否重复撞库，多少天内有失败记录直接失败
     *
     * @param processContext 业务流上下文
     * @param accessContext  撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccessContext> processContext, AccessContext accessContext) {
        AccessBO accessBo = accessContext.getAccessBO();
        final AccessConfig accessConfig = accessContext.getAccessConfig();

        // 从fact参数中取出策略返回值，并封装到上下文
        Map<String, Object> facts = processContext.getFacts();
        AccessStrategyOutBO accessStrategyOutBo = Optional.ofNullable(facts.get("access"))
                .map(out -> JSON.parseObject(JSON.toJSONString(out, SerializerFeature.DisableCircularReferenceDetect), AccessStrategyOutBO.class))
                .orElseGet(AccessStrategyOutBO::new);
        accessContext.setAccessStrategyOutBo(accessStrategyOutBo);

        // 从策略里判断是否白名单
        final Indicator skipAccess = accessStrategyOutBo.getSkipAccess();
        if (Indicator.isTrue(skipAccess)) {
            return acceptedExit(accessBo, accessConfig, "撞库白名单通过");
        }

        // 从策略里判断撞库是否降级
        accessService.checkAccessDegradation(accessBo, accessStrategyOutBo);

        // 判断用户是否已经有额度
        accessService.checkActiveLimit(accessBo);

        // 从资产配置中心获取校验配置，校验撞库失败记录、校验多少天内有失败记录
        accessService.checkRejectLogAndAccessRepeat(accessBo, accessConfig);

        // 从资产配置中心获取校验配置，校验撞库成功记录、校验多少天内有成功记录
        accessService.checkAcceptLogAndAccessRepeat(accessBo, accessConfig);

        // 如果策略返回的撞库类型不为空，以策略为准
        Optional.ofNullable(accessStrategyOutBo.getAccessType()).ifPresent(accessBo::setAccessType);
        accessService.updateAccessRecord(accessBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "撞库数据校验";
    }
}
