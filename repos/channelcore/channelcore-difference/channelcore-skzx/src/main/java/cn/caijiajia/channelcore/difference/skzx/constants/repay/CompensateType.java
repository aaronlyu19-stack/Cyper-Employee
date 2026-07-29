package cn.caijiajia.channelcore.difference.skzx.constants.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 代偿类型枚举
 * 借据发生代偿时必填
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/24
 */
@Getter
@AllArgsConstructor
public enum CompensateType {

    /**
     * 未代偿
     */
    NCP("NCP", "未代偿"),

    /**
     * 提前代偿
     */
    ECP("ECP", "提前代偿"),

    /**
     * 逾期代偿
     */
    OCP("OCP", "逾期代偿"),

    /**
     * 按期代偿
     */
    TCP("TCP", "按期代偿");

    /**
     * 代偿类型编码
     */
    private final String code;

    /**
     * 代偿类型描述
     */
    private final String caption;

    /**
     * 静态缓存Map,用于快速查找
     */
    private static final Map<String, CompensateType> CODE_MAP =
            Arrays.stream(values())
                    .collect(Collectors.toMap(CompensateType::getCode, Function.identity()));

    /**
     * 根据代偿类型编码获取枚举值
     * @param code 代偿类型编码
     * @return 对应的枚举值,如果不存在则返回null
     */
    public static CompensateType getByCode(String code) {
        return code == null ? null : CODE_MAP.get(code);
    }

    /**
     * 判断是否已代偿
     * @return true表示已代偿,false表示未代偿
     */
    public boolean isCompensated() {
        return this != NCP;
    }

}
