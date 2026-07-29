package cn.caijiajia.accountingoperation.common.resp.accountadjust;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: D+N日内未按约定还款自动调增-相应对象
 * @author: xiajiyun
 * @createDate: 2022-03-15 4:58 下午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpireDayAutoAdjustResp {

    /**
     * 约定期(天)
     */
    private Integer expireDayAutoAdjust;

    /**
     * D+N日内未按约定还款自动调增-页面展现的话术
     */
    private String expireDayAutoAdjustDes;

    /**
     * 是否默认勾选：Y:-是，N-否，贷后部门该选项默认勾选，客服部门该选项默认不勾选
     */
    private String isCheckBox;

}
