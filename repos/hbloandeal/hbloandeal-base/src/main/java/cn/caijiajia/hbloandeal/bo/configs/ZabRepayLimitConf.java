package cn.caijiajia.hbloandeal.bo.configs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午10:06 2017/12/27
 * @Description:
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ZabRepayLimitConf {

    /** 天数限制 */
    private Integer limitDate;

    /** 提示话术 */
    private String message;

}
