package cn.caijiajia.channelcoreapi.constants.loan;

import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 凭证类型:LOAN-放款凭证 COMPENSATION-代偿凭证
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/19
 */
@Getter
@AllArgsConstructor
public enum CertificateType {

    /**
     * 放款凭证
     */
    LOAN,

    /**
     * 代偿凭证
     */
    COMPENSATION,

    /**
     * 回购凭证
     */
    BUYBACK,

    ;

    /**
     * 根据名称获取枚举
     *
     * @param name 名称
     * @return 枚举,如果未找到则返回 null
     */
    public static CertificateType getByName(String name) {
        if (name == null) {
            return null;
        }
        try {
            return CertificateType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
