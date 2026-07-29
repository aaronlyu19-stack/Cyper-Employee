package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.config.AccessConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * <pre>
 * 检查撞库类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@Service("checkAccessType")
public class CheckAccessType extends BaseChannelProcess {

    @Resource
    private ConfigsUtil configsUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        AccessInBo accessInBo = bizContext.getAccessInBo();
        PreconditionUtil.checkArgument(accessInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        // 获取渠道配置
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(accessInBo.getChannel());
        PreconditionUtil.checkArgument(channelConfig != null && channelConfig.getAccessConfig() != null, () -> {
            log.error("撞库->渠道未配置:{}。。", accessInBo.getChannel());
            return new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        });
        if (StringUtils.isBlank(accessInBo.getProductId()) && channelConfig.getChannelBaseConfig() != null) {
            accessInBo.setProductId(channelConfig.getChannelBaseConfig().getProductId());
        }
        AccessConfig accessConfig = channelConfig.getAccessConfig();
        List<String> accessTypeList = accessConfig.getAccessTypeList();
        PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(accessTypeList), () -> {
            log.error("撞库->渠道accessTypeList未配置:{}。。", accessInBo.getChannel());
            return new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        });

        processContext.addFact(BizFact.ACCESS_TYPE.getCode(), accessTypeList);
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_CHECK_ACCESS_TYPE.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "检查撞库类型";
    }
}
