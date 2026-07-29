package cn.caijiajia.lendengine.controller.request;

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
public class CacheSeamlessRouteReq {

    private String uid;

    /**
     * 借款渠道
     */
    private String lendSource;

    /**
     * 业务类型
     */
    private String bizType;


}
