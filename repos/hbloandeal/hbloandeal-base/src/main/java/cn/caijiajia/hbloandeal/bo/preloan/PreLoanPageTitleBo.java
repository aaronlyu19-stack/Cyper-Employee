package cn.caijiajia.hbloandeal.bo.preloan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 预借款页面标题
 *
 * @author gyk
 * @date 2022/8/26 11:49 AM
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PreLoanPageTitleBo {

    //标题
    private String title;

    //在线客服标题
    private String customerServiceText;

    //在线客服跳转链接
    private String customerServiceUrl;

    //公告栏文案
    private String noticeText;

    //公告栏跳转链接
    private String noticeUrl;
}
