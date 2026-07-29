package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemVo {
    private String itemKey;

    private String itemContent;

    private String description;

    private String imageIcon;
}
