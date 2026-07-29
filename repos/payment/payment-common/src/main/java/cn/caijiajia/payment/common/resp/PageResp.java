package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PageResp<T> {


    private long totalPage;

    /**
     * 总记录数
     */
    private long total;

    private Integer pageNum;

    private List<T> data;
}
