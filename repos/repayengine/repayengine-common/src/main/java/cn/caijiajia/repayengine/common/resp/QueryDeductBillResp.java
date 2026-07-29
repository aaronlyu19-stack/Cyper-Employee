package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.resp.base.BasePagingResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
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
public class QueryDeductBillResp extends BasePagingResp implements ILogExtend {

    private List<DeductBillVo> deductBillVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("deductBillVoListSize", CollectionUtils.isEmpty(deductBillVoList) ? 0 : deductBillVoList.size());
        return map;
    }
}
