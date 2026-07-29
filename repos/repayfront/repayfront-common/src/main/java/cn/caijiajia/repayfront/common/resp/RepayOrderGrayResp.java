package cn.caijiajia.repayfront.common.resp;

import cn.caijiajia.repayfront.common.vo.RefusedRepayPlanVo;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayOrderGrayResp implements ILogExtend {

    private List<RefusedRepayPlanVo> refusedRepayPlanVoList;

    @Override
    public Map<String, Object> logExtend() {
        Map<String,Object> extend = Maps.newHashMap();
        extend.put("refusedRepayPlanVoListSize", (refusedRepayPlanVoList == null ? 0 : refusedRepayPlanVoList.size()));
        if(CollectionUtils.isNotEmpty(refusedRepayPlanVoList)){
            for(RefusedRepayPlanVo refusedRepayPlanVo : refusedRepayPlanVoList){
                extend.put(String.valueOf(refusedRepayPlanVo.getCode()),refusedRepayPlanVo.getMsg());
            }
        }
        return extend;
    }
}
