package cn.caijiajia.channelcore.difference.ppd.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 拍拍贷图片
 * 
 * @author xun.wang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdImageRequest extends RestFulRequestBody {

	private static final long serialVersionUID = 7419020802633337080L;

	private String imgKey;

	private String imgUrl;
	
	private String orderNo;

	private PhotoTypeEnum photoTypeEnum;

	public static PPdImageRequest build(String imgKey,String imgUrl,String orderNo , PhotoTypeEnum photoTypeEnum){
		return new PPdImageRequest(imgKey,imgUrl,orderNo,photoTypeEnum);
	}
}
