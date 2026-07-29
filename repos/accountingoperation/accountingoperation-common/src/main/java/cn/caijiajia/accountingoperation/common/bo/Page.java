package cn.caijiajia.accountingoperation.common.bo;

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
    private long totalNum;

    private int totalPages;

    private List<T> list;
}
