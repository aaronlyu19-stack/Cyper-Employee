package cn.caijiajia.fundcore.bo.bizFlow;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetBizFlow {
    private String bizSerial;
    private Integer order;
    private String name;
    private Boolean exec;
}
