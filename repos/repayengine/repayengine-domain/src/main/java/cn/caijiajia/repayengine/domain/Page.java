package cn.caijiajia.repayengine.domain;

import lombok.*;

import java.util.List;

/**
 * Created by gogogo on 17/12/2.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Page<T> {
    private long totalNumbers;
    private int pageSize;
    private int currentPage;
    private int totalPages;
    private List<T> items;
}
