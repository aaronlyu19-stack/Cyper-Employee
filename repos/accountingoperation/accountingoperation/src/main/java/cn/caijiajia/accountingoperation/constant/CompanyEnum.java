package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/7/11
 * time 下午2:46
 *
 * @author lilongsheng
 */
@Getter
@AllArgsConstructor
public enum CompanyEnum {
    SHUHE("001", "数禾", "shuhe"),
    ZHIHE("002", "智禾", "zhihe");
    private String code;
    private String name;
    private String bizName;
}
