package cn.caijiajia.channelcore.difference.hello.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname ContractTypeEnum
 * @Description 协议类型
 * @Date 2020/9/23 11:46
 * @Created by lizhongbao
 */
@Getter
@AllArgsConstructor
public enum ContractTypeEnum {
    CONTRACT1(1, "授信相关协议"),
    CONTRACT2(2, "放款相关协议"),
    CONTRACT3(3, "绑卡相关协议");
    private int code;
    private String desc;
}
