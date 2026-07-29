package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议内容类型
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbAgreementContentType {
    HTML("html"),
    PDF_BASE64("pdf转base64"),
    IMG_BASE64("图片转base64"),
    ;

    private String desc;

}
