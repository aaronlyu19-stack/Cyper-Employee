package cn.caijiajia.hbloandeal.common.bo.repay;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductRule {

    private String title;

    private String content;

    private String backgroundImageUrl;

    private String detailTitle;

    private String detailContent;

    private String amountStr;

    private String trackName;

    private String safeDetailContent;
}
