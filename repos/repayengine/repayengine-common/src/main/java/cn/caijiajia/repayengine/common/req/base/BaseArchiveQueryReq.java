package cn.caijiajia.repayengine.common.req.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;


/**
 * 归档查询基础请求，统一承载是否查询归档数据和用户标识。
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class BaseArchiveQueryReq extends BasePagingReq {

    @ApiModelProperty("是否查询归档数据，默认false")
    private Boolean queryArchivedData;

    @ApiModelProperty("用户标识")
    private String uid;
}
