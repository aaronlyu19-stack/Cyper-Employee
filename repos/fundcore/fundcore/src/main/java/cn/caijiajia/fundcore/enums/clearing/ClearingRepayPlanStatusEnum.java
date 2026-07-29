package cn.caijiajia.fundcore.enums.clearing;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/7/12
 * @desc 二清还款计划状态枚举
 **/
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ClearingRepayPlanStatusEnum {

    NOT_REPAY((byte) 1, StagePlanStatusEnum.LENDING),
    PART_REPAY((byte) 2, StagePlanStatusEnum.LENDING),
    ALL_REPAY((byte) 3, StagePlanStatusEnum.PAY_OFF);

    private byte code;

    private StagePlanStatusEnum planStatusEnum;

    private static final Map<Byte, ClearingRepayPlanStatusEnum> enumMap = new HashMap<>();

    static {
        Arrays.stream(ClearingRepayPlanStatusEnum.values()).forEach(e -> {
            enumMap.put(e.getCode(), e);
        });
    }

    public static ClearingRepayPlanStatusEnum planStatus2ClearingStatus(StagePlanStatusEnum status) {
        if (status == null) {
            return null;
        }
        if (StagePlanStatusEnum.PAY_OFF.equals(status)) {
            return ClearingRepayPlanStatusEnum.ALL_REPAY;
        }
        return ClearingRepayPlanStatusEnum.NOT_REPAY;
    }

    public static ClearingRepayPlanStatusEnum valueOfByCode(byte code) {
        return enumMap.get(code);
    }

}
