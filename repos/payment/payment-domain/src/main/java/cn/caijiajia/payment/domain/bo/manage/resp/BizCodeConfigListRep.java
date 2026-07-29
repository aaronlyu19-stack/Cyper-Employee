package cn.caijiajia.payment.domain.bo.manage.resp;

import cn.caijiajia.payment.domain.bo.manage.mgr.BizCodeConfigShortInfoBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * Created by zengxiaojie on 2019/07/15.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BizCodeConfigListRep {

    private List<BizCodeConfigShortInfoBo> list;

    private Integer totalCount;

    private Integer pageNum;

}
