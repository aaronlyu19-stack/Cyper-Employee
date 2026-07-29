package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonPushQueryGwBo {
    private String bank;
    private ObtainTypeEnum obtainTypeEnum;
    private TransCodeEnum transCodeEnum;
    private Class<? extends CommonPushInfoResult> resultClass;
}
