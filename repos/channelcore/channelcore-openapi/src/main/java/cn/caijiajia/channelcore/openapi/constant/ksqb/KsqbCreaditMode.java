package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbCreaditMode {
    COMPLETE("授信提供全部的信息"),
    SIMPLE("个人信息联系人信息后置借款环节"),
    ;

    private String desc;

}
