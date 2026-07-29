package cn.caijiajia.hbloandeal.lend.v2.trialscheme;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 异步获取协议请求req
 *
 * @author hh～～
 * @date 2022/9/6 2:58 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AsyncBuildAgreementReq {

    private String loanLifeToken;

    private String asyncAgreementKey;

    private Boolean userAction;

}
