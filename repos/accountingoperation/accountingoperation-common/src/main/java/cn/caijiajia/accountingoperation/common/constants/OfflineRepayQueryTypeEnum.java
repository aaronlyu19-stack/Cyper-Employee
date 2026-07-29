package cn.caijiajia.accountingoperation.common.constants;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OfflineRepayQueryTypeEnum {

    ALL("全部"),
    EXCEED("逾期"),
    EARLY("提前结清");

    private String desc;


}
