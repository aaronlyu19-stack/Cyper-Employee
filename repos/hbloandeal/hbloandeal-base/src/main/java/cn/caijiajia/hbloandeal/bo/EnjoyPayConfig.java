package cn.caijiajia.hbloandeal.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnjoyPayConfig {

    private String title;

    /**利率说明配置*/
    private String topTips = "·日利率低于万分之6.7";

    private String topPictureUrl;

    private String fourthJumpUrl;

    private String androidFourthImageUrl;

    private String iosFourthImageUrl;

    /**二维码是否展示*/
    private boolean codeCanHide = false;

    private String outAccountDateRichText;

    private String repayDateRichText;

}

