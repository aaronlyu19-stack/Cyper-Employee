package cn.caijiajia.lendengine.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 接口已删除
 *
 * @deprecated 接口已删除
 */
@Deprecated
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DecisionRouteReq {

    private String uid;

    private String bizType;         //业务类型

    private String lendSource;         //借款来源   默认APP

    private String decisionRouteKey;            //路由key 默认上海准入
}
