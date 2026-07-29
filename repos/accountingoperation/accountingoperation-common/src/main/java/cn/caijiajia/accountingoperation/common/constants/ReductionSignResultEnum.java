package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/12/27 16:42
 */
@Getter
@AllArgsConstructor
public enum ReductionSignResultEnum {

    FAIL("失败"),
    SUCCESS("成功");

    private String desc;
}
