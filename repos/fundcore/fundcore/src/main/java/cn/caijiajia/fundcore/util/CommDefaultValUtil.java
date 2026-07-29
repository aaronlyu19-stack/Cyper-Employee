package cn.caijiajia.fundcore.util;

import java.util.Optional;

public class CommDefaultValUtil {

    public static Integer defaultInt(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    public static Integer defaultInt(String val) {
        return Integer.parseInt(Optional.ofNullable(val).orElse("0"));
    }
}
