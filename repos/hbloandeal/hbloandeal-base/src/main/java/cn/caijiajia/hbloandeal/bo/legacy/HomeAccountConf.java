package cn.caijiajia.hbloandeal.bo.legacy;

import cn.caijiajia.hbloandeal.bo.constant.CardType;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:36 2018/5/2
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HomeAccountConf {

    /** 标签信息, 第一个key是业务类型 */
    private Map<String, Map<CardType, AccountTag>> tagInfo;

    /** 账户状态未知 */
    private Map<UserStatusEnum, AccountCard> unknownAccountCard;

    /** 账户类型已知卡片key是业务类型, 第二个key是卡片类型:主卡片,副卡片,未开通卡片 */
    private Map<String, Map<String, AccountCard>> accountCard;

    /** 提额安全页面 */
    private Map<String, UpLimitPage> upLimitPage;

    public enum CardBgKey{
        /** 卡片颜色为黄色「橙色」*/
        YELLOW,
        /** 卡片颜色为蓝色*/
        BLUE
    }
    @Data
    public static class AccountCard {
        /** 主信息 */
        private String primaryInfo;

        /** 次要信息 */
        private String secondaryInfo;

        /** 按钮话术 */
        private String buttonName;

        /** 按钮跳转链接 */
        private String buttonUrl;

        /** 布局方式 */
        private String layoutType;

        /** 卡片总体颜色枚举 */
        private String cardBgKey;

        /** 展示内容 */
        private String content;
    }

    @Data
    public static class AccountTag {
        /** 没有开通账户 */
        private TagInfo noAccount;

        /** 有重资产 */
        private TagInfo accountH;

        /** 只有轻资产 */
        private TagInfo accountL;
    }

    @Data
    public static class TagInfo {
        /** 标签内容 */
        private String content;

        /** 字体颜色 */
        private String fontColor;

        /** 背景颜色 */
        private String backgroundColor;
    }

    @Data
    public static class UpLimitPage {

        /** 是否可以提额 */
        private Boolean canUpLimit;

        /** 展示话术 */
        private String title;

        /** 跳转链接 */
        private String url;

        /** 图片链接 */
        private String imageUrl;

        /** 可以提额话术 */
        private String canUpLimitTip;

        /** 不可以提额话术 */
        private String noUpLimitTip;

    }
}
