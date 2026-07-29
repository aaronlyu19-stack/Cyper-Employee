package cn.caijiajia.fundcore.enums.cert;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CertFlowEnum {
    /**
     * 凭证申请
     */
    APPLY,
    /**
     * 凭证结果查询
     */
    QUERY,
    /**
     * 凭证下载
     */
    DOWNLOAD,
    /**
     * 凭证网关转存
     */
    FILE_GW,
    ;
}
