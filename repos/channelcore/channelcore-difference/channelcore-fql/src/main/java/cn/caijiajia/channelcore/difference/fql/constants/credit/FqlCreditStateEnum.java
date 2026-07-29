package cn.caijiajia.channelcore.difference.fql.constants.credit;

import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 授信状态
 * @author: xiajiyun
 * @createDate: 2023-03-29 6:30 下午
 */
@Getter
@AllArgsConstructor
public enum FqlCreditStateEnum {

    SUCCESS(1000, "授信成功", RespChannelCoreCode.STATUS_S.getCode()),
    UNDER_CREDIT(1001, "授信中", RespChannelCoreCode.STATUS_P.getCode()),
    FAIL(1002, "授信失败", RespChannelCoreCode.STATUS_F.getCode()),
//    INVALID(1005, "授信过期"),
    ;

    private Integer value;

    private String desc;

    private String respChannelCoreCode;

}
