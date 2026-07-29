package cn.caijiajia.repayengine.common.api.resp;

import cn.caijiajia.repayengine.common.api.resp.base.BasePageResp;
import cn.caijiajia.repayengine.common.api.vo.RepayRecordVo;
import lombok.*;

import java.util.List;

/**
 * 还款记录
 *
 * @author: wuqingwu
 * @create: 2025/07/08 10:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayRecordResp extends BasePageResp {

    private List<RepayRecordVo> repayRecordVoList;
}
