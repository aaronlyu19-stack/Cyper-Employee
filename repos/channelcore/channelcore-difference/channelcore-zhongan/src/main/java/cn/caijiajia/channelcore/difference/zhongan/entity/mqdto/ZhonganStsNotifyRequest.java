package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class ZhonganStsNotifyRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 3668043833110727856L;
	/** 渠道编码 **/
	@Builder.Default
	private String channelNo = "DL-ZAXD001";
	/** 供应商编码 **/
	@Builder.Default
	private String supplierNo = "HB";
}
