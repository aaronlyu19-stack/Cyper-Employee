package cn.caijiajia.accountingoperation.common.constants;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * date 2019/7/12
 * time 下午1:55
 *
 * @author lilongsheng
 */
@AllArgsConstructor
@Getter
public enum WorkOrderLockEnum {
    DOING("001", "调账处理中", "DOING"),
    SUCCESS("002", "调账成功", "SUCCESS"),
    FAIL("003", "调账失败", "FAIL");
    private String code;
    private String name;
    private String bizName;

    public List<String> getFinished() {
        return Lists.newArrayList(SUCCESS.getBizName(), FAIL.getBizName());
    }

    public static List<String> ADJUST_TRANS_LOG_STATUS = Lists.newArrayList(DOING.getBizName(), SUCCESS.getBizName());

}
