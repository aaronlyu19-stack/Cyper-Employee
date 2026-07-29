package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.service.access.AccessService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * 撞库流程基础处理器
 *
 * @author 黄士民
 * @date 2025/1/13 20:04
 */
@Component
public abstract class BaseAccessProcess extends BaseProcess<AccessContext> {

    @Autowired
    protected AccessService accessService;
    @Autowired
    protected ChannelConfigService channelConfigService;

    protected ProcessResult acceptedExit(AccessBO accessBo, AccessConfig accessConfig, String message) {
        accessBo.setAccessStatus(AccessStatus.ACCEPTED);
        accessBo.setCode(ResponseEnum.ACCESS_SUCCESS);
        accessBo.setMsg(StringUtils.defaultIfBlank(message, ResponseEnum.ACCESS_SUCCESS.getMsg()));
        // 填充下次可重新撞库时间
        this.fillNextAccessTime(accessBo, accessConfig);
        accessService.updateAccessRecord(accessBo);
        return createErrorProcessResult(accessBo.getMsg());
    }

    @Override
    protected void handException(ProcessContext<AccessContext> processContext,
                                 AccessContext accessContext,
                                 Exception exception) {
        // 业务流结束
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        // 撞库拒绝
        AccessBO accessBO = accessContext.getAccessBO();
        accessBO.setAccessStatus(AccessStatus.REJECT);
        // 设置错误码
        super.setResultWithException(accessBO, exception);
        // 填充下次可重新撞库时间
        this.fillNextAccessTime(accessBO, accessContext.getAccessConfig());
        accessService.updateAccessRecord(accessBO);
    }

    /**
     * 处理撞库结果
     *
     * @param processContext 上下文对象
     * @param accessContext  撞库上下文
     * @return ProcessResult
     */
    protected ProcessResult handleAccessResult(ProcessContext<AccessContext> processContext, AccessContext accessContext) {
        // 业务流结束
        processContext.getFacts().put(BizFactConstant.END_FLAG.getCode(), Indicator.Y.name());
        // 填充下次可重新撞库时间
        AccessBO accessBO = accessContext.getAccessBO();
        this.fillNextAccessTime(accessBO, accessContext.getAccessConfig());
        return createSuccessProcessResult();
    }

    /**
     * 填充下次可重新撞库时间
     *
     * @param accessBO     撞库对象
     * @param accessConfig 撞库配置
     */
    private void fillNextAccessTime(AccessBO accessBO, AccessConfig accessConfig) {
        if (accessConfig != null) {
            // 获取下次可重新撞库时间
            Optional.ofNullable(AccessStatus.REJECT.equals(accessBO.getAccessStatus()) ? accessConfig.getNextAccessTimeAfterReject() : accessConfig.getNextAccessTimeAfterPass())
                    .map(Long::valueOf)
                    .map(add -> DateUtil.plus(add, ChronoUnit.DAYS, "yyyy-MM-dd HH:mm:ss"))
                    .ifPresent(accessBO::setNextAccessTime);
        }
    }
}
