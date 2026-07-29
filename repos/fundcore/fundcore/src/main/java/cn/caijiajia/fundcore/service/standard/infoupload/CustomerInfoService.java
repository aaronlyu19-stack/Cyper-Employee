package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.fundcore.bo.common.CustomerInfoBo;
import cn.caijiajia.fundcore.bo.common.CustomerInfoResult;

/**
 * 客户资料上传
 * @author zengxiaojie
 */
public interface CustomerInfoService {

    /**
     * 客户资料上传
     * @param customerInfoBo
     * @return
     */
    CustomerInfoResult customerMaintain(CustomerInfoBo customerInfoBo);

}
