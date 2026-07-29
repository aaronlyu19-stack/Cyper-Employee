package cn.caijiajia.fundcore.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.*;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter @Setter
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
