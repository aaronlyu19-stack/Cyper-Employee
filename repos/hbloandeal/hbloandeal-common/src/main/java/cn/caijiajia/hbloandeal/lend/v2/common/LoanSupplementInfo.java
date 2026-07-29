package cn.caijiajia.hbloandeal.lend.v2.common;

import lombok.*;

import java.util.List;

/**
 * @ClassName LoanSupplementInfo
 * @Description 贷中补件-列表页信息
 * @Author wangzhenbin
 * @Date 2020-04-15 10:50
 * @Version 1.0
 **/
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanSupplementInfo {

    private String title;

    private TopInfo topInfo;

    private BottomBtnInfo bottomBtnInfo;

    private List<SupplementInfoGroup> raiseCreditGroups;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopInfo {

        private String topDesc;

        private String topImageUrl;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BottomBtnInfo {

        private String title;

        private boolean available;

        private String jumpUrl;

        private boolean allowSkip;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SupplementInfoGroup {

        private String title;

        private List<Item> items;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {

        private String title;

        private String eventId;

        private String showEventID;

        private String clickEventID;

        private String jumpTitle;

        private String jumpUrl;

        private String imageUrl;

        private String desc;

        private boolean available;

        private boolean optional;

        private ExitInterceptInfo exitInterceptInfo;

        private ConfirmInfo confirmInfo;

        private String type;
    }
}
