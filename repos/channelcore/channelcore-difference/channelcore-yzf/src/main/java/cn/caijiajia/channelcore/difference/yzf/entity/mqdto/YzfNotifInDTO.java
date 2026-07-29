package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class YzfNotifInDTO implements Request {

	/**
     * 机构号
     **/
    private String institutionCode;
    /**
     * 机构类型
     **/
    private String institutionType;
    /**
     * 商户号
     **/
    private String merchantNo = "3178002070513786";
    /**
     * 产品编码
     **/
    private String productCode = "CLP_LOANS";
    /**
     * 合作方编码
     **/
    private String partnerCode = "HUANBEI";
    /**
     * 接口编码
     **/
    private String activityCode;
    /**
     * 参数
     **/
    private String parameters;
    /**
     * 签名
     **/
    private String sign;

}
