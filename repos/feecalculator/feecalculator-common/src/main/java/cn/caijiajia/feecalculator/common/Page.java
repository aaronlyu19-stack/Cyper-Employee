package cn.caijiajia.feecalculator.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by gogogo on 17/12/2.
 */
@Data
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
