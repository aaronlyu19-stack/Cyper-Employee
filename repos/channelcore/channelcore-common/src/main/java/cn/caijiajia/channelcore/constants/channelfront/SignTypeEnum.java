package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 16:56
 */
@Getter
@AllArgsConstructor
public enum SignTypeEnum {
    RSA,
    MD5,
    XYKD_MD5,
    DXM_RSA,
    MSXJ_SM2,
    ;
}
