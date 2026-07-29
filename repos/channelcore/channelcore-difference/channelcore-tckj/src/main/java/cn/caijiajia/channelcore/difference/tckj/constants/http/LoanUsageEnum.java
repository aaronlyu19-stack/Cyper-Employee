package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 16:25
 */
@Getter
@AllArgsConstructor
public enum LoanUsageEnum {

    CODE_0("0", "个人日常消费"),
    CODE_2("2", "装修"),
    CODE_3("3", "旅游"),
    CODE_4("4", "教育"),
    CODE_5("5", "医疗"),
    ;
    private String code;

    private String desc;

}
