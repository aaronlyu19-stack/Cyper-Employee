package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5储蓄卡绑卡页面配置新消息
 *
 * @author hh～～
 * @date 2022/3/16 12:40 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5DebitCardBindConfig {

    @ApiModelProperty("协议相关信息")
    private Object contract;

    @ApiModelProperty("供应商配置")
    private SupplierConfig supplierConfig;

}
