package cn.caijiajia.accountingoperation.common.constants;


import cn.sunline.cls.param.enums.ReserveStatus;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum ReserveStatusEnum {

    INIT("已预约", false, ""),
    SYNC("同步成功", false, ""),
    MATCH("匹配成功", false, ""),
    ADJUST_PROCESSING("调账处理中", false, ""),
    ADJUST_APPROVING("调账审批中", false, ""),
    REPAY_PROCESSING("线下还款处理中", false, ""),
    DOCKING_PROCESSING("线下还款资金处理中", false, ""),
    DOCKING_SUCCESS("线下还款资金处理成功", false, ""),
    RE_SUCCESS("通知RE成功", false, ""),
    SUCCESS("成功", true, ""),
    FAIL("失败", true, "A100003"),
    INVALID("预约超时", true, "A100001"),
    OTHER_REPAY_FAIL("失败-他人代还", true, "A100004");
    private String desc;

    /**
     * 终态状态
     */
    private boolean finalStatus;

    /**
     * 映射数据字典code
     */
    private String msgCode;


    /**
     * 与预约信息匹配不成功场景状态
     *
     * @return
     */
    public static List<String> notSuccess() {
        return Arrays.stream(ReserveStatusEnum.values()).filter(it -> it != SUCCESS)
                .map(Enum::name).collect(Collectors.toList());
    }

    /**
     * 发送短信终态
     * @return
     */
    public static List<String> sendSmsStatus() {
        return Arrays.asList(ReserveStatusEnum.SUCCESS.name(), ReserveStatusEnum.FAIL.name(), ReserveStatusEnum.INVALID.name());
    }

    /**
     * 是否成功状态
     * @param status
     * @return
     */
    public static boolean isSuccess(String status){
        return ReserveStatusEnum.SUCCESS.name().equals(status);
    }

    /**
     * 是否失败状态
     * @param status
     * @return
     */
    public static boolean isFail(String status){
        return (ReserveStatusEnum.FAIL.name().equals(status) || ReserveStatusEnum.INVALID.name().equals(status));
    }


    /**
     * 映射状态枚举
     *
     * @param status
     * @return
     */
    public static ReserveStatusEnum valueFrom(String status) {
        return Arrays.stream(ReserveStatusEnum.values())
                .filter(reserveStatus -> reserveStatus.name().equals(status))
                .findFirst()
                .orElse(null);
    }

    /**
     * 预约中状态
     *
     * @return
     */
    public static List<String> reservingStatus() {
        return Lists.newArrayList(INIT.name(), SYNC.name(), MATCH.name());
    }
}
