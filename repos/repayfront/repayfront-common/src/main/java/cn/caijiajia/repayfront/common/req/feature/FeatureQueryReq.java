package cn.caijiajia.repayfront.common.req.feature;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Feature 查询请求
 *
 * @author repayfront-dev
 * @since 2026-03-04
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeatureQueryReq {

    /**
     * 搜索关键字
     */
    private String searchText;

    /**
     * 搜索类型
     */
    private String searchType;

    /**
     * 页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;
}