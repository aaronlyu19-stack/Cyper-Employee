package cn.caijiajia.hbloandeal.bo.layout;

import lombok.Data;

@Data
public class LendComponentParent {

    private String ComponentBizKey;

    //父组件key
    private String parentComponentBizKey;

    //父组件顺序
    private Integer parentComponentOrder;

    //父组件类型
    private String parentComponentType;
}
