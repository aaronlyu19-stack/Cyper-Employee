package cn.caijiajia.hbloandeal.common.constant;

/**
 * Created by roderickWang on 3/6/17.
 */
public enum ThirdPayType {
    WeChat("weChatServiceImpl"), WeChat_Pack("weChatPackServiceImpl"), WeChat_EnjoyPay("weChatEnjoyPayServiceImpl");
    private String name;

    ThirdPayType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
