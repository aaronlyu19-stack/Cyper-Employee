package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

@Getter
@AllArgsConstructor
public enum BatchDeductSubmitStatusEnum {
    //
    U("未提交"),
    F("提交失败"),
    S("提交成功");
    private String desc;

    // 终态
    public static List<String>  finalStatusList = Arrays.asList(BatchDeductSubmitStatusEnum.S.name(),
            BatchDeductSubmitStatusEnum.F.name());


    /**
     * 成功状态
     * @param status
     * @return
     */
    public static boolean isSuccess(String status){
        return BatchDeductSubmitStatusEnum.S.name().equals(status);
    }

    /**
     * 是否终态
     * @param status
     * @return
     */
    public static boolean isFinalStatus(String status){
        if(StringUtils.isBlank(status)){
            return false;
        }
        if(finalStatusList.contains(status)){
            return true;
        }
        return false;
    }

}
