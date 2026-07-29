package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/3/14
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayAmountComponent {
    private String amount;
    private String amountCaption;
    private List<RepayAmountComponent.Item> items;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item {
        private String name;
        private String value;
    }
}
