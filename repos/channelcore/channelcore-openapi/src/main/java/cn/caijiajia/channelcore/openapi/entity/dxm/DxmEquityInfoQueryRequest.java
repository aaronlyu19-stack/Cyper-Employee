package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.defaults.EquityInfoQueryRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DxmEquityInfoQueryRequest extends EquityInfoQueryRequest {
	private static final long serialVersionUID = 224109240112638760L;

     /**
     * 期数
     */
    @NotNull
    private Integer periods;

}
