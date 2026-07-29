package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

/**
 * @author shehong
 * @date 2019/3/14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PoundageInfo {
    private Integer discountAmount;
    private String discountAmountStr;
    private Integer originalAmount;
    private String originalAmountStr;
    private String label;
    private String prepayTipMessage;
}
