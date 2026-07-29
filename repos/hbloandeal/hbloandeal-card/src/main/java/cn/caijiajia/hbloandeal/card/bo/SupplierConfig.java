package cn.caijiajia.hbloandeal.card.bo;

import cn.caijiajia.hbloandeal.card.constant.CameraSupplierType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 供应商配置
 *
 * @author sjh
 * @date 2021/11/5 5:08 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierConfig {
    /**
     * 供应商类型优先级
     */
    private List<CameraSupplierType> supplierTypeOrder;


    @ApiModelProperty("次数")
    private Integer retryCount;
}
