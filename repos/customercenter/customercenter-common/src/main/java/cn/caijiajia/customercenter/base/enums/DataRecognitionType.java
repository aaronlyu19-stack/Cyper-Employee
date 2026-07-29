package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

/**
 * 数据识别类型
 *
 * @author 付晓飞
 * @date 2024/6/27 1:48 下午
 */
@Getter
public enum DataRecognitionType {

    // 通用识别类型
    MANUAL("手填"),
    // 证件号码识别类型
    OCR("OCR识别"),
    NFC("NFC识别"),
    // 号码识别类型
    SIM("获取本机手机"),
    // 地址识别类型
    LBS("通过定位获取")
    ;

    DataRecognitionType(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;
}
