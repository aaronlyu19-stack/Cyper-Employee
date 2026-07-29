package cn.caijiajia.channelcoreapi.constants.contract;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 贷后协议预览类型
 *
 * @author wangtaotao
 * @date 2025/3/4 18:13
 */
@Getter
@AllArgsConstructor
public enum PostLoanContractViewType {

    /**
     * html页面,内嵌pdf
     */
    HTML,
    /**
     * 直接pdf文件写到响应流中(下载)
     */
    PDF,
    /**
     * html页面,内嵌pdf文件转成的图片
     */
    PIC
}
