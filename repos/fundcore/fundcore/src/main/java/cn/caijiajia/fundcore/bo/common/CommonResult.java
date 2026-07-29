package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.StatusEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonResult implements IBaseResult {
    private StatusEnum status;
    private String retCode;
    private String retMsg;
    private Object result;
}
