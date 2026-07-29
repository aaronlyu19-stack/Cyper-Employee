package cn.caijiajia.channelcore.components.common.param;


import cn.caijiajia.channelcore.components.config.RestFulServices;
import cn.caijiajia.channelcore.components.service.convert.BaseRestFulService;
import cn.caijiajia.channelcore.constants.channelfront.FiledHandleTypeEnum;

/**
 * 字段映射渠道差异相关服务
 *
 * @author wuxiaoxing
 * @date 2023/4/26 16:15
 */
public interface IFieldHandleDifferenceService extends BaseRestFulService {

    /**
     * 参数转换
     *
     * @return 通用流程服务名
     * @see RestFulServices
     */
    @Override
    default String serviceId() {
        return RestFulServices.FIELD_HANDLE.getServiceId();
    }

    /**
     * 字段映射场景
     *
     * @return 字段映射场景
     * @see FiledHandleTypeEnum
     */
    String getHandleType();
}
