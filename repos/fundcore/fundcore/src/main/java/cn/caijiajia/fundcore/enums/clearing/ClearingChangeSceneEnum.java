package cn.caijiajia.fundcore.enums.clearing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author MJC
 * @create 2022/1/12
 * @desc 二清场景枚举
 **/
@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ClearingChangeSceneEnum {
    HIS_MIR("HIS_MIR","历史数据迁移"),
    LEND("LEND","放款"),
    DUE_ADJUST("DUE_ADJUST","应值调整"),
    REPAY("REPAY","应分润"),
    COMPENSATORY("COMPENSATORY","应代偿"),
    BUYBACK("BUYBACK","应回购"),
    SETTLEMENT("SETTLEMENT","实结算"),
    DATA_FIX("DATA_FIX","数据修复"),
    RE_EXCHANGE("RE_EXCHANGE","退汇"),
    RE_FUND("RE_FUND","资方退单"),
    TRANSFER_OUT("TRANSFER_OUT","债转转出"),
    TRANSFER_IN("TRANSFER_IN","债转转入"),

    ;

    /**
     * 场景编码
     */
    private String code;
    /**
     * 场景描述
     */
    private String desc;
}
