package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.common.resp
 * @BelongsProject: hbloandeal
 * @Description：跳转外部绑卡请求resp
 * @date 2/20/23 2:16 PM
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OutSideBindCardPageResp {

    /**
     * 是否跳转第三方
     */
    private Boolean jumpThirdPage;

    /**
     * 第三方页面链接
     */
    private String thirdPageUrl;

    /**
     * 跳转第三方页面描述
     */
    private String jumpThirdDesc;

}
