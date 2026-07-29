package cn.caijiajia.hbloandeal.lend.v3;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionItemInfo {

    private List<ItemInfo> items;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public  static class ItemInfo {

        private String name;

        private Integer order;
    }
}
