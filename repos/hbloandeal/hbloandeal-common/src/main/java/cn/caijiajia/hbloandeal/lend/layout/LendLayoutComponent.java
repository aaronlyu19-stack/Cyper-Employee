package cn.caijiajia.hbloandeal.lend.layout;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 借款组件数据
 *
 * @author gyk
 * @date 2022/8/2 2:39 PM
 */
@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LendLayoutComponent extends LendComponentParent {


    @ApiModelProperty("组件类型")
    private String componentType;

   @ApiModelProperty("组件key")
    private String componentKey;


   @ApiModelProperty("组件顺序")
    private Integer componentOrder;

    @ApiModelProperty("组件名称")
    private String componentName;

    @ApiModelProperty("组件状态(0:未处理，1:处理完成)")
    private String status;

    @ApiModelProperty("组件对象")
    private Object componentBo;

    @ApiModelProperty("是否为灵活组件")
    private boolean freeComponent;

    @ApiModelProperty("组件数据(CMS链路返回数据)")
    private LendLayoutComponentData componentData;
}
