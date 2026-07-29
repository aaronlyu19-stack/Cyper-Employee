package cn.caijiajia.accountingoperation.constant.manualdeduct;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 人工扣款结果状态
 */
@Getter
@AllArgsConstructor
public enum ManualDeductResultEnum{
    PREPARE_FAILURE("前置失败", true),
    SUBMIT_RE_FAILURE("提交repayEngine失败", true),
    HANDLING("处理中", false),
    FAILURE("失败", true),
    SUCCESS("成功",true),
    PART_SUCCESS("部分成功", true);

    private String desc;

    private boolean isEnd;


    /**
     * 获取非终态的状态
     * @return
     */
    public static List<String> getNotFinalStatus(){
        List<ManualDeductResultEnum> manualDeductResultEnums = Arrays.asList(ManualDeductResultEnum.values());
        return manualDeductResultEnums.stream()
                .filter(manualDeductResultEnum -> !manualDeductResultEnum.isEnd())
                .map(ManualDeductResultEnum::name)
                .collect(Collectors.toList());
    }


}
