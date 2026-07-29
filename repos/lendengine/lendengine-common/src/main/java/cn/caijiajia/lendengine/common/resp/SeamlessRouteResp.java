package cn.caijiajia.lendengine.common.resp;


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
public class SeamlessRouteResp {

    private String assetBank;
    private String assetProductId;
    private boolean blocked;
}
