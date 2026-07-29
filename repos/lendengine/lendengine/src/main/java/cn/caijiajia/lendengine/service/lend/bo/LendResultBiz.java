package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.bo.PipelineHandleStrategy;
import cn.caijiajia.lendengine.bo.TransResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Auther: houjun
 * @Date: 2018/5/22 11:40
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendResultBiz {
    private Boolean isDLLend;
    private PayBo payBo;
    private TransResult transResult;
    private String taskSerial;
    private PipelineHandleStrategy handleStrategy;
}
