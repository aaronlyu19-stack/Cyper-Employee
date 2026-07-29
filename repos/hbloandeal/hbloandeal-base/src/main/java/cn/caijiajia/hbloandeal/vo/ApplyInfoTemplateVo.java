package cn.caijiajia.hbloandeal.vo;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ApplyInfoTemplateVo {
    /**
     * 卡片主信息
     */
    private String primaryInfo;

    /**
     * 卡片次要信息
     */
    private String secondaryInfo;

    /**
     * 按钮名称
     * */
    private String buttonName;

    /**
     * 跳转路径
     * */
    private String buttonUrl;
}
