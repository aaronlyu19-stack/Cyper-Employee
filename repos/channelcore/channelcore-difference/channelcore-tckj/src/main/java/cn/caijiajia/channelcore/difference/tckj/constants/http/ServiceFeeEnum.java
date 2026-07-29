package cn.caijiajia.channelcore.difference.tckj.constants.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2022/10/27 18:20
 */
@Getter
@AllArgsConstructor
public enum ServiceFeeEnum {
    PLATFORM_SERVICE_FEE( "平台服务费"),
    LOAN_SERVICE_FEE( "贷款服务费"),
    ;

    private String desc;
}
