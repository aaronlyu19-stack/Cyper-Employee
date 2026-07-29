package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轻资产路由无资方-贷超导流配置
 *
 * @author huanghao
 * @date 2026/03/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightRouteFailSuperLoanConfig {

    /**
     * 开关，"1"=开启，其他=关闭
     */
    private String enable;

    /**
     * 贷超H5半屏浮层页面链接
     */
    private String superLoanPageUrl;

    /**
     * 导流跳转时的Toast提示文案
     */
    private String redirectTipText;

    /**
     * 是否关闭当前页，"true"/"false"
     */
    private String toastDismissSelf;

    /**
     * 客户端埋点名称
     */
    private String trackName;

    /**
     * 判断配置是否有效：开关开启且H5链接非空
     */
    public boolean isEnabled() {
        return "1".equals(enable) && StringUtil.isNotEmpty(superLoanPageUrl);
    }
}
