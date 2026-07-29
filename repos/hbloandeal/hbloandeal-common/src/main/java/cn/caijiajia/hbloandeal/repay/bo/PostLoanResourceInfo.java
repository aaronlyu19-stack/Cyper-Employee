package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 贷后资源位
 *
 * @author 陈敬轩
 * @date 2025/8/22 14:52
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostLoanResourceInfo {

    /**
     * 贷后资源位图片链接
     */
    private String postLoanRedirectUrl;

    /**
     * 贷后资源位跳转链接
     */
    private String postLoanImageUrl;

}
