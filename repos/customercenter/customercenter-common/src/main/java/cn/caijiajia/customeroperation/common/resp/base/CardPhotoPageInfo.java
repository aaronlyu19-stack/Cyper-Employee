package cn.caijiajia.customeroperation.common.resp.base;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 身份证照片分页信息
 *
 * @author 张能华
 * @date 2025/3/31 11:49
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardPhotoPageInfo<T> {

    private List<? extends T> dataList;
    private long total;
    private Integer queryCount; //历史查询次数 by uid
    private Integer queryAlertCount;// 查询次数预警



    public static <T> CardPhotoPageInfo<T> build(List<? extends T> dataList, long total) {
        return CardPhotoPageInfo.<T>builder().dataList(dataList).total(total).build();
    }
}
