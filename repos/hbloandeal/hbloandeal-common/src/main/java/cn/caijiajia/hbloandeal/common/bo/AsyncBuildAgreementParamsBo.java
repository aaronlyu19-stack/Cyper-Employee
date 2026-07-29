package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/9/6 3:39 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AsyncBuildAgreementParamsBo {
    private String uid;
    private String loanLifeToken;
    private String assetBank;
    private String bizType;
    private Integer lendAmount;
    private Integer stage;
    private String lendCardNo;
    private String repayCardNo;
    private String assetId;
    private String lendType;
}
