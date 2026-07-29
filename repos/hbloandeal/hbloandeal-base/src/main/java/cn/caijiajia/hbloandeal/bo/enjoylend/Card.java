package cn.caijiajia.hbloandeal.bo.enjoylend;

import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by Terry on 2019/11/27.
 */
@Getter
@Setter
public class Card {
    /** 卡片主信息 */
    private String primaryInfo;

    /** 卡片次要信息 */
    private String secondaryInfo;

    /** 按钮话术 */
    private String buttonName;

    /** 按钮跳转链接 */
    private String buttonUrl;

    /** 首页布局方式 */
    private String layoutType;

    /** 卡片类型 */
    private CardType type;

    /** 卡片总体颜色枚举 */
    private String cardBgKey;

    /** 业务类型 */
    private BizTypeCode businessType;

    /** 卡片标签 */
    private Tag tag;

    /** 上拉展示内容: 后台使用 */
    private String content;

    private LargeLoanChannelInfo info;

    private String realBizType;

    private boolean noOpened;
}
