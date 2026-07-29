package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.resp.base.BasePagingResp;
import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-04-10
 */
@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryRepayApplyResp extends BasePagingResp implements ILogExtend {

    private List<RepayApplyVo> repayApplyVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("repayApplyVoListSize", CollectionUtils.isEmpty(repayApplyVoList) ? 0 : repayApplyVoList.size());
        return map;
    }
}
