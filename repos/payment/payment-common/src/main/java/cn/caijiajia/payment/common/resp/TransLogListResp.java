package cn.caijiajia.payment.common.resp;

import cn.caijiajia.payment.common.bo.TransLogShortInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransLogListResp {

    private List<TransLogShortInfoBo> transLogList;

    private long totalPage;

    /**
     * 总记录数
     */
    private long total;

    private Integer pageNum;

}
