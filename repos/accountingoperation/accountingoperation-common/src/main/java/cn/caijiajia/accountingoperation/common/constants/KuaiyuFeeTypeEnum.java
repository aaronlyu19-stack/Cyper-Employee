package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/11/8
 * time 下午5:04
 *
 * @author lilongsheng
 */
@Getter
@AllArgsConstructor
public enum KuaiyuFeeTypeEnum {
    SERVICE_FEE("001", "快鱼服务费", "SERVICE_FEE"),
    WARRANTY_FEE("002", "快鱼担保费", "WARRANTY_FEE"),
    OTHER("003", "其他未标注费用类型", "OTHER");

    private String code;
    private String name;
    private String bizName;
}
