package cn.caijiajia.hbloandeal.common.req.h5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * h5借款安全校验参数列表
 *
 * @author hh～～
 * @date 2022/3/1 下午5:41
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class H5LendSafeCheckReq {

    private String uid;

    private String loanLifeToken;

    private String step;

    private String otp;

    private String type;
}
