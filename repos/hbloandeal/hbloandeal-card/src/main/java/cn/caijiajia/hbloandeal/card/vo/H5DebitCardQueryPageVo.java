package cn.caijiajia.hbloandeal.card.vo;

import cn.caijiajia.hbloandeal.card.bo.SupplierConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5绑卡页面查询信息返回
 *
 * @author hh～～
 * @date 2022/3/16 12:29 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5DebitCardQueryPageVo {

    @ApiModelProperty("用户姓名")
    private String name;

    @ApiModelProperty("用户身份证号")
    private String idNo;

    @ApiModelProperty("协议信息")
    private Object contract;

    @ApiModelProperty("ocr识别配置")
    private SupplierConfig supplierConfig;

}
