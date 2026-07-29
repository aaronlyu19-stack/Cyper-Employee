package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.service.bo.common.AccessStrategyReduceConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.AccessStepEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.access.AccessStrategyInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.access.AccessStrategyService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.AccessType;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.StrategyConstants;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.ParamUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * <pre>
 * 撞库前置
 * 1. 检查是否只撞轻资产
 * 2. 是否执行撞库策略
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@Service("accessFront")
public class AccessFront extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private AccessStrategyService accessStrategyService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        List<String> accessTypeList = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.ACCESS_TYPE.getCode(), new TypeToken<List<String>>() {
        });
        // 判断是否只撞轻资产
        if (CollectionUtils.isNotEmpty(accessTypeList) && accessTypeList.contains(AccessType.LIGHT_ACCESS.name())) {
            processContext.addFact(BizFact.ACCESS_LIGHT_ONLY.getCode(), Indicator.Y.name());
        }
        AccessInBo accessInBo = bizContext.getAccessInBo();
        accessInBo.setBizSerialNo(UUID.randomUUID().toString());
        // 判断是否只撞重资产
        final boolean accessHeavyOnly = configsUtil.commonInGray(CommonGraySwitch.ACCESS_HEAVY_ONLY, ParameterThreadLocal.getRequestChannel(), accessInBo.getMd5());
        if (accessHeavyOnly) {
            processContext.addFact(BizFact.ACCESS_HEAVY_ONLY.getCode(), Indicator.Y.name());
        } else {
            if (CollectionUtils.isNotEmpty(accessTypeList) && accessTypeList.contains(AccessType.HEAVY_ACCESS.name())) {
                processContext.addFact(BizFact.ACCESS_HEAVY_ONLY.getCode(), Indicator.Y.name());
            }
        }

        // 判断是否执行撞库策略
        String channel = accessInBo.getChannel();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
        boolean accessStrategy = channelConfig.getAccessConfig().isAccessStrategy();
        if (accessStrategy) {
            String accessStage = Optional.ofNullable(accessInBo.getAccessStep()).map(AccessStepEnum::toString).orElse(null);
            AccessStrategyInBo accessStrategyInBo = new AccessStrategyInBo();
            accessStrategyInBo.setChannel(accessInBo.getChannel());
            accessStrategyInBo.setAccessStage(accessStage);
            accessStrategyInBo.setName(accessInBo.getName());
            accessStrategyInBo.setIdNoMD5(accessInBo.getMd5());
            accessStrategyInBo.setPhoneNoMD5(accessInBo.getMobileMd5());
            List<String> lightAccessList = channelConfig.getAccessConfig().getAccessLightList();
            accessStrategyInBo.setFundList(lightAccessList);

            // 撞库策略降级配置
            AccessStrategyReduceConfig accessStrategyReduceConfig = configsUtil.getChannelStrategyGrayConfig(channel, accessStage);
            if(Objects.nonNull(accessStrategyReduceConfig)){
                accessStrategyInBo.setReduceTime(accessStrategyReduceConfig.getReduceTime());
                // 0点～6点前累计准入撞库总量
                String assessZeroFuseTotal = accessStrategyService.getAssessZeroFuseTotal(accessStrategyReduceConfig.getAssessZeroFuseTotalDate(),
                        channel, accessStage);
                // 6点后～截止当前时间累计准入撞库总量
                String assessSixFuseTotal = accessStrategyService.getAssessSixFuseTotal(accessStrategyReduceConfig.getAssessSixFuseTotalDate(),
                        channel, accessStage);
                accessStrategyInBo.setAssessZeroFuseTotal(assessZeroFuseTotal);
                accessStrategyInBo.setAssessSixFuseTotal(assessSixFuseTotal);
                log.info("accessStrategyInBo = {}", JSON.toJSONString(accessStrategyInBo));
            }else {
                log.warn("执行撞库策略，但未配置【撞库策略降级配置】");
            }
            final Map<String, Object> param = ParamUtil.beanToMap(accessStrategyInBo);
            param.put(StrategyConstants.STRATEGY_PARAM_UID, accessInBo.getMd5());
            processContext.addFacts(param);
            processContext.addFact(BizFact.ACCESS_STRATEGY.getCode(), Indicator.Y.name());
        }
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_ACCESS_FRONT.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "撞库前置";
    }
}
