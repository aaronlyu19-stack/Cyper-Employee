package cn.caijiajia.customercenter.base.req.card;

import cn.caijiajia.customercenter.base.enums.BindRelationEnums;
import cn.caijiajia.customercenter.base.req.BaseReq;
import lombok.*;

import java.util.List;

/**
 * @author 黄昊
 * @date 2024/8/12 11:00 AM
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RemoveBindRelationReq extends BaseReq {

    /**
     * 需要移除绑定的类型
     */
    private List<BindRelationEnums> bindRelations;

    /**
     * 是否是移除所有关系，如果传true,会移除uid+bindRelations的所有绑定关系
     */
    private Boolean removeAll = false;

    /**
     * 如果需要移除绑定渠道，那么channel必传，如果不传会移除所有该uid绑定的所有渠道
     */
    private String bindChannel;

    /**
     * 如果是解绑资方，那么assetBank必传，不传会移除所有该uid绑定的所有渠道
     */
    private String assetBank;

    /**
     * assetId与assetBank成对，如果不传，则只会将assetBank加入查询条件
     */
    private String assetId;

    /**
     * 如果是解绑业务类型，那么businessType必传，不传会移除所有该uid绑定的所有渠道
     */
    private String businessType;

}
