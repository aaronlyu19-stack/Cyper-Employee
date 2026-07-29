package cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto;

import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto.ServiceFuseInfo;
import lombok.Data;

import java.util.List;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4Resp {

    private Integer minLend;

    private Integer maxLend;

    private List<RepayTypeBoV3> repayTypeList;

    private ServiceFuseInfo serviceFuseInfo;

    private ResultStatus resultStatus;

    private Boolean customerLimitSupport;

    public enum ResultStatus {
        /**
         * 正常响应
         */
        SUCCESS,
        /**
         * 没有配置
         */
        FAIL_NO_CONFIG,
        /**
         * 可用额度不足
         */
        FAIL_NO_LIMIT,
        ;
    }
}
