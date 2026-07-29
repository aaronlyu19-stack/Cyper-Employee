package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/11/22
 * time 上午11:26
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum  TuominEnum {
    IDCARD("001","身份证号","IDCARD"),

    CARD_NO("003","卡号","CARD_NO"),

    MOBILE("004","手机号","MOBILE"),

    PHONE("005","手机号","PHONE");

    private String code;
    private String name;
    private String bizName;
}
