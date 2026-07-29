package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 首期还款日限制配置
 * @author wangtingting
 * */

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RepayLimitConf {

    /** 天数限制 */
    private Integer limitDate;

    /** 提示话术 */
    private String message;

}
