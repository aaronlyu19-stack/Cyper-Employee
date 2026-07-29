package cn.caijiajia.channelcoreapi.processor.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.AccessConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.access.AccessFactor;
import cn.caijiajia.channelcoreapi.constants.access.AccessStrategyConstant;
import cn.caijiajia.channelcoreapi.domain.access.AccessBO;
import cn.caijiajia.channelcoreapi.util.RandomUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 撞库入口
 * 1.获取撞库资产配置
 * 2.撞库策略开关放到facts
 *
 * @author 黄士民
 * @date 2024/12/25 10:57
 */
@Service
public class AccessPrepare extends BaseAccessProcess {

    /**
     * 1.获取资产配置中心撞库配置项
     * 2.判断是否需要执行撞库策略
     * 2.1 走策略，获取是否降级、撞库类型（轻、重）
     * 2.2 不走策略，获取配置中心的撞库类型
     * 3.初始化撞库记录
     *
     * @param processContext 业务流上下文
     * @param accessContext  撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccessContext> processContext, AccessContext accessContext) {
        // 基本参数校验
        final AccessBO accessBo = accessContext.getAccessBO();
        //初始化保存
        accessBo.setBizSerialNo(RandomUtil.uuid());
        accessService.initAccessRecord(accessBo);

        // 获取撞库资产配置
        final AccessConfig accessConfig = channelConfigService.getAccessConfig(accessContext.getChannel());
        ValidateUtil.checkArgument(accessConfig != null, ResponseEnum.SYS_ERROR, "撞库配置不能为空");
        ValidateUtil.validate(accessConfig);
        accessBo.setAccessType(accessConfig.getAccessType());
        accessBo.setAccessFactor(accessConfig.getAccessFactor());
        accessBo.setProductCode(accessConfig.getProductCode());
        accessBo.setAssetId(accessConfig.getAssetId());
        accessBo.setUserHashFromHbCustomerCenter(accessConfig.getUserHashFromHbCustomerCenter());
        accessContext.setAccessConfig(accessConfig);
        accessService.updateAccessRecord(accessBo);

        // 检查撞库要素
        this.checkAccessFactor(accessBo, accessConfig);

        // 从配置中获取是否走策略
        if (Indicator.isTrue(accessConfig.getAccessStrategy())) {
            this.buildAccessStrategyParam(processContext.getFacts(), accessBo);
            processContext.getFacts().put(BizFactConstant.ACCESS_STRATEGY.getCode(), Indicator.Y.name());
        }

        return createSuccessProcessResult();
    }

    /**
     * 检查撞库要素和参数是否匹配
     *
     * @param accessBo     撞库业务对象
     * @param accessConfig 撞库配置
     */
    private void checkAccessFactor(AccessBO accessBo, AccessConfig accessConfig) {
        final AccessFactor accessFactor = accessConfig.getAccessFactor();
        switch (accessFactor) {
            case MOBILE_MD5:
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accessBo.getMobileMd5()), "手机号md5不能为空");
                break;
            case CERTIFICATE_NO_MD5:
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accessBo.getIdNoMd5()), "身份证md5不能为空");
                break;
            case NAME_CERTIFICATE_NO_MD5:
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accessBo.getNameIdNoMd5()), "姓名+身份证md5不能为空");
                break;
            case MOBILE_MD5_AND_CERTIFICATE_NO_MD5:
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accessBo.getMobileMd5()), "手机号md5不能为空");
                ValidateUtil.checkArgument(StringUtils.isNotBlank(accessBo.getIdNoMd5()), "身份证md5不能为空");
                break;
            default:
        }
    }

    /**
     * 构建走策略需要的入参
     * 策略入参要从fact中取
     *
     * @param facts    撞库上下文参数
     * @param accessBo 撞库业务对象
     */
    private void buildAccessStrategyParam(Map<String, Object> facts, AccessBO accessBo) {
        facts.put(AccessStrategyConstant.CHANNEL, accessBo.getChannel());
        facts.put(AccessStrategyConstant.ID_NO_MD5, accessBo.getIdNoMd5());
        facts.put(AccessStrategyConstant.MOBILE_MD5, accessBo.getMobileMd5());
        facts.put(AccessStrategyConstant.NAME_ID_NO_MD5, accessBo.getNameIdNoMd5());
    }


    @Override
    public String getName() {
        return "撞库入口";
    }
}
