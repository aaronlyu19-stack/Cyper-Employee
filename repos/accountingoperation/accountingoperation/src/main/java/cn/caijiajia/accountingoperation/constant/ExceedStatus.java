package cn.caijiajia.accountingoperation.constant;

import java.util.ArrayList;
import java.util.List;

public enum ExceedStatus {
    M0("M0", 0),
    M1("M1", 1),
    M2("M2", 2),
    M3("M3", 3),
    M4("M4", 4),
    M5("M5", 5),
    M6("M6", 6),
    M7("M7", 7),
    EMPTY("空", 8),
    EXCEED("已逾期", 10),
    ALL("全部", 9),

    NO_EX_TO_IN_90("未逾期-逾期90天以内", 0),
    IN_90_TO_OUT_90("逾期90天以内-逾期90天以上", 1),
    OUT_90_TO_IN_90("逾期90天以上-逾期90天以内", 2),
    IN_90_TO_NO_EX("逾期90天以内-未逾期", 3),
    OUT_90_TO_NO_EX("逾期90天以上-未逾期", 4);

    private Integer order;

    private String description;

    ExceedStatus(String description, Integer order) {
        this.description = description;
        this.order = order;
    }

    public String getDescription() {
        return description;
    }

    public Integer getOrder() {
        return order;
    }

    public static List<String> getAccountChangeStatus() {
        List<String> res = new ArrayList<>();

        res.add(NO_EX_TO_IN_90.toString());
        res.add(IN_90_TO_OUT_90.toString());
        res.add(OUT_90_TO_IN_90.toString());
        res.add(IN_90_TO_NO_EX.toString());
        res.add(OUT_90_TO_NO_EX.toString());

        return res;
    }

    public static List<String> getAccountStatus() {
        List<String> res = new ArrayList<>();

        res.add(M0.toString());
        res.add(M1.toString());
        res.add(M2.toString());
        res.add(M3.toString());
        res.add(M4.toString());
        res.add(M5.toString());
        res.add(M6.toString());
        res.add(M7.toString());
        res.add(EMPTY.toString());

        return res;
    }
}