package cn.caijiajia.channelcore.difference.zhongan.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
* 众安请求基类
* */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRequestBody extends RestFulRequestBody {
    private static final long serialVersionUID = -3967203667569987613L;
    private String productCode;
    private String channelNo;
    private String supplierNo;
    private String thirdUserNo;
    private String apiName;
    private String reqDate;
    private String reqNo;


}
