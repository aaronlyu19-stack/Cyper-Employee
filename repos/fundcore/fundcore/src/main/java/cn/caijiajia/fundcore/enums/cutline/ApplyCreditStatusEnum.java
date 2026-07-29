package cn.caijiajia.fundcore.enums.cutline;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 贷前授信审核状态枚举
 *
 * @Author chenyeting
 * @Date 2022-11-21 15:18
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum ApplyCreditStatusEnum {

    AUDITING("审核中"),
    ACCEPTED("通过"),
    NOT_FOUND("未找到"),
    FAILED("未找到"),
    DENIED("拒绝");


    private String status;


}
