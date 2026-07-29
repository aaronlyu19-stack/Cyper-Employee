package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto;

import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.ServiceFuseResultType;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class ServiceFuseInfo {

    /**
     * 服务熔断结果类型
     */
    private ServiceFuseResultType resultType;

    /**
     * 服务熔断结果描述
     */
    private String resultDesc;
}
