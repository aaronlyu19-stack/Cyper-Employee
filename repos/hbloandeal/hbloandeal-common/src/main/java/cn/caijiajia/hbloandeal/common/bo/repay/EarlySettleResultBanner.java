package cn.caijiajia.hbloandeal.common.bo.repay;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EarlySettleResultBanner {

    private String deductContentMarkDown;

    private String deductBackgroundImageUrl;

    private Integer height;

    private Integer width;
}
