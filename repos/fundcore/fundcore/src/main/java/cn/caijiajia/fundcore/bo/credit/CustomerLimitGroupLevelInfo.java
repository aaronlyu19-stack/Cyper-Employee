package cn.caijiajia.fundcore.bo.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 黄士民
 * @date 2024/10/22 17:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CustomerLimitGroupLevelInfo {

    /**
     * 授信总额度
     */
    private Integer limit;

    /**
     * 授信有效额度
     */
    private Integer availableLimit;
    /**
     * 子业务类型cash/bt
     */
    private String businessType;
    /**
     * 业务LV1层类型
     */
    private String parentBusinessType;


    /** 以下两个无用
     * 用户等级
     */
    private String userLevel;
    /**
     * 用户分组
     */
    private String userGroup;
}