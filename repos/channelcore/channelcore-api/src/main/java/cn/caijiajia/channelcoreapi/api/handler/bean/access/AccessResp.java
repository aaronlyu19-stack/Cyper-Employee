package cn.caijiajia.channelcoreapi.api.handler.bean.access;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.access.AccessStatus;
import cn.caijiajia.channelcoreapi.domain.riskbizcore.RiskAccessBO;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 撞库输出对象
 *
 * @author 黄士民
 * @date 2024/12/25 10:21
 */
@Getter
@Setter
@Accessors(chain = true)
public class AccessResp extends BaseResp {

    private static final long serialVersionUID = 6526131548276181107L;
    /**
     * 撞库流水号
     */
    private String channelAccessSerial;
    /**
     * 撞库结果
     */
    private AccessStatus accessStatus;
    /**
     * 下次可撞库时间
     */
    private String nextAccessTime;

    /**
     * 风险撞库结果
     */
    private RiskAccessBO riskAccessBO;
}
