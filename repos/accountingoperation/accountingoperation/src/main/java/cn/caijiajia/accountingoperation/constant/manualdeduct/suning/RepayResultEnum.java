package cn.caijiajia.accountingoperation.constant.manualdeduct.suning;

import cn.caijiajia.accountingoperation.common.constants.Constants;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.assertj.core.util.Lists;

import java.util.List;

/**
 * 苏宁还款结果
 */
@Getter
@AllArgsConstructor
public enum RepayResultEnum {
    SUCCESS("还款成功", Lists.newArrayList(Constants.Status.SUCCESS, Constants.Status.PART_SUCCESS)),
    PROCESSING("还款中", Lists.newArrayList(Constants.Status.INIT, Constants.Status.PROCESSING)),
    FAIL("还款失败", Lists.newArrayList(Constants.Status.INIT_ABORT, Constants.Status.FAILURE, Constants.Status.FAILURE_ABORT)),
    ;

    private String desc;
    private List<String> mapperStatus;
}
