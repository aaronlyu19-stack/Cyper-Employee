package cn.caijiajia.accountingoperation.common.constants.manualdeduct;

import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 人工扣款任务状态
 * @Date:Create: in 2024/4/3 17:21
 */
@Getter
@AllArgsConstructor
public enum ManualDeductTaskStatus {

    INIT("初始化", false),
    PROCESSING("处理中", false),
    FAILURE("失败", true),
    PART_SUCCESS("部分成功", true),
    SUCCESS("成功", true);


    private final String desc;

    private final boolean isTerminal;

    /**
     * 获取人工扣款任务终态
     * @return
     */
    public static List<ManualDeductTaskStatus> getManualDeductTaskTerminalStatus() {
        return Arrays.stream(ManualDeductTaskStatus.values()).filter(status -> status.isTerminal).collect(Collectors.toList());
    }

    /**
     * 获取人工扣款非任务终态
     * @return
     */
    public static List<ManualDeductTaskStatus> getManualDeductTaskNotTerminalStatus() {
        return Arrays.stream(ManualDeductTaskStatus.values()).filter(status -> !status.isTerminal).collect(Collectors.toList());
    }

    /**
     * 判断人工扣款任务是否终态
     * @param status
     * @return
     */
    public static boolean isTerminalStatus(String status) {
        return getManualDeductTaskTerminalStatus().stream().anyMatch(statusEnum -> statusEnum.name().equals(status));
    }

    public static ManualDeductTaskStatus convertDeductResult(ManualDeductResultEnum status) {
        ManualDeductTaskStatus manualDeductTaskStatus = null;
        switch (status) {
            case FAILURE:
                manualDeductTaskStatus = ManualDeductTaskStatus.FAILURE;
                break;
            case PART_SUCCESS:
                manualDeductTaskStatus = ManualDeductTaskStatus.PART_SUCCESS;
                break;
            case SUCCESS:
                manualDeductTaskStatus = ManualDeductTaskStatus.SUCCESS;
                break;
            default:
                manualDeductTaskStatus = ManualDeductTaskStatus.PROCESSING;
                break;
        }
        return manualDeductTaskStatus;

    }
}
