package cn.caijiajia.hbloandeal.lend.v2.confirmlend;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资方H5跳转信息（REQ-34771）
 *
 * <p>确认借款成功后，若资方需要用户跳转至H5页面完成确认，则返回该信息。
 * 为 null 表示不需要跳转。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FundH5RedirectInfo {

    /** 是否需要跳转资方H5 */
    private Boolean needRedirect;

    /** 资方H5跳转地址 */
    private String redirectUrl;
}
