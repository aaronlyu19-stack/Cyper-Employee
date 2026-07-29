package cn.caijiajia.hbloandeal.borrow.bo;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplementItemInfo {

    private String title;

    private String jumpTitle;

    private String jumpUrl;

    private String forceDesc;

    private String optionalDesc;

    private String imageUrl;

    private String showEventId;

    private String clickEventId;

    private boolean available;
}
