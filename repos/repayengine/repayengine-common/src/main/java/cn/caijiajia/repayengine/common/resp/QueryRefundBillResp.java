package cn.caijiajia.repayengine.common.resp;

import cn.caijiajia.repayengine.common.resp.base.BasePagingResp;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Getter
@Setter
public class QueryRefundBillResp extends BasePagingResp implements ILogExtend {
    List<RefundBillVo> refundBillVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = Maps.newHashMap();
        map.put("refundBillVoListSize", CollectionUtils.isEmpty(refundBillVoList) ? 0 : refundBillVoList.size());
        return map;
    }
}
