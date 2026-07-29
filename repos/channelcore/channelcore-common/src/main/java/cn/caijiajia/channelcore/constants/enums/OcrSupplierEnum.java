package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * ocr供应商
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/23
 */
@Getter
@AllArgsConstructor
public enum OcrSupplierEnum {

    /**
     * 商汤
     */
    SHANG_TANG("ST"),
    /**
     * 腾讯云
     */
    QCLOUD("TC"),

    ;

    private final String supplier;

    public static OcrSupplierEnum valueFrom(String supplier) {
        return Arrays.stream(OcrSupplierEnum.values())
                .filter(it -> it.getSupplier().equals(supplier))
                .findFirst()
                .orElse(QCLOUD);
    }
}
