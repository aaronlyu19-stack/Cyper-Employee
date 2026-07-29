package cn.caijiajia.hbloandeal.common.enums;

import java.util.Arrays;
import java.util.List;

/**
 * 银行卡角标样式
 */
public enum CardConerStyleEnums {

    HB_DEFAULT_CARD, EP_DEFAULT_CARD, NEED_SIGN_CARD;

    public static boolean containsStyle(String cornerMarkStyle) {
        List<String> style = Arrays.asList(HB_DEFAULT_CARD.name(), EP_DEFAULT_CARD.name(), NEED_SIGN_CARD.name());
        return style.contains(cornerMarkStyle);
    }}
