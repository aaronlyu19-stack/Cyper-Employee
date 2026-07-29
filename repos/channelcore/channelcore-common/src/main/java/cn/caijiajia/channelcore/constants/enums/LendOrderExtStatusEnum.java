package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname public enum LendOrderExtStatusEnum {
 * @Description 借款扩展信息状态
 * @Date 2020/7/14 10:35
 * @Created by LZB
 */
@Getter
@AllArgsConstructor
public enum LendOrderExtStatusEnum {
    INIT("初始化"),
    FAIL("处理失败"),
    PROCESSING("处理中"),
    SUCCESS("处理成功");

    private String describe;
}