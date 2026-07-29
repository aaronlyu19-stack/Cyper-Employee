package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;

/**
 * date 2019/8/28
 * time 下午3:06
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum DealWithReasonEnum {
    DOCKING_LEND_REMITTANCE("001", "资方放款退汇", "DOCKING_LEND_REMITTANCE"),
    DOCKING_ORDER_ERROR("002", "资方订单状态有误", "DOCKING_ORDER_ERROR"),
    OTHER("003", "其他", "SUCCESS");
    private String code;
    private String name;
    private String bizName;

    public static String getDesc(String code){
        if (StringUtils.isBlank(code)){
            return null;
        }
        Optional<DealWithReasonEnum> optional = Arrays.stream(DealWithReasonEnum.values()).filter(it -> it.name().equals(code)).findFirst();
        return optional.map(DealWithReasonEnum::getName).orElse(null);
    }
}
