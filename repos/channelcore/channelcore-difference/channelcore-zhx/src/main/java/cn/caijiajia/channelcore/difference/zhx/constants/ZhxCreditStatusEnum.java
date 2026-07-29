package cn.caijiajia.channelcore.difference.zhx.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ZhxCreditStatusEnum {
    FUND_AUDITING("ZHX审核中"),
    FUND_DENIED("ZHX拒绝"),
    FUND_ACCEPTED("ZHX通过"),
    SUBMIT_FAIL("提交失败");

    private final String desc;
}
