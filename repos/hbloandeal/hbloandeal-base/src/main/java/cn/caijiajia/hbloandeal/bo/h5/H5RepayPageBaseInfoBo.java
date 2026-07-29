package cn.caijiajia.hbloandeal.bo.h5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5还款页面基础信息
 *
 * @author hh～～
 * @date 2022/3/4 下午2:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5RepayPageBaseInfoBo {

    /**
     * 还款规则提示
     */
    private String repayRuleTips;

}
