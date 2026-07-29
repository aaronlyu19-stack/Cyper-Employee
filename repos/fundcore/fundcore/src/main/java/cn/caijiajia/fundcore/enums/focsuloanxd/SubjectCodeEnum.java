package cn.caijiajia.fundcore.enums.focsuloanxd;

import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 黄士民
 * @date 2024/9/26 15:59
 */
@Getter
@AllArgsConstructor
public enum SubjectCodeEnum {

    /**
     * 小贷主体路由
     */
    XIAODAI(BankEnum.FOCUS_LOAN_XD.name(), "小贷主体路由"),
//    ZHONGHEXIN(null, "中禾信主体路由"),

    ;


    /**
     * 资方
     */
    private String channel;

    private String desc;

    private static final Map<String, String> enumMap = new HashMap<>();

    static {
        Arrays.stream(SubjectCodeEnum.values()).forEach(e -> {
            enumMap.put(e.name(), e.getChannel());
        });
    }


    public static String valueOfByType(String subject) {
        return enumMap.get(subject);
    }


}
