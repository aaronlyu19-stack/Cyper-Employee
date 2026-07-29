package cn.caijiajia.fundcore.enums.cert;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 凭证生成方式，默认资方生成
 *
 * @author 黄士民
 * @date 2025/6/11 14:39
 */
@Getter
@AllArgsConstructor
public enum CertGenerationMethodEnum {

    HB_GEN("还呗生成"),

    FUND_GEN("资方生成"),

    ;

    private String desc;
}
