package cn.caijiajia.hbloandeal.bo.layout;

import lombok.*;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LendLayoutComponent extends LendComponentParent {
    //组件类型
    private String componentType;

    //组件key
    private String componentKey;

    //组件顺序
    private Integer componentOrder;

    //组件名称
    private String componentName;

    //组件状态(0:未处理，1:处理完成)
    private String status;

    //组件对象
    private Object componentBo;

    //是否为灵活组件
    private boolean freeComponent;

    //组件数据(CMS链路返回数据)
    private LendLayoutComponentData componentData;
}
