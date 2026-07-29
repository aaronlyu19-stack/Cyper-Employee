package cn.caijiajia.channelcore.openapi.constant.ksqb;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 人脸核验供应商
 *
 * @author wuxiaoxing
 * @date 2024/5/9 15:55
 */
@Getter
@AllArgsConstructor
public enum KsqbFaceProvider {
    TENCENT("腾讯"),
    ALI("阿里"),
    ;

    private String desc;

}
