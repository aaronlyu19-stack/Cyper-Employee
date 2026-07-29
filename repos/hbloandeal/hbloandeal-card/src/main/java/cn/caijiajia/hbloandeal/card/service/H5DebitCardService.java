package cn.caijiajia.hbloandeal.card.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.card.bo.H5DebitCardBindConfig;
import cn.caijiajia.hbloandeal.card.config.DebitConfig;
import cn.caijiajia.hbloandeal.card.constant.CardErrorConstant;
import cn.caijiajia.hbloandeal.card.vo.H5DebitCardQueryPageVo;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.util.util.StringUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.personas.common.req.CustomerInfoReq;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * h5 储蓄卡操作相关类
 *
 * @author hh～～
 * @date 2022/3/16 12:33 PM
 */
@Service
public class H5DebitCardService {

    @Resource
    private DebitConfig debitConfig;

    @Resource
    private CustomerSdkSupportService customerSdk;


    /**
     * 获取绑定储蓄卡页信息
     *
     * @param bank
     * @return
     */
    public H5DebitCardQueryPageVo h5DebitCardQueryPageInfo(String bank) {

        String uid = ParameterThreadLocal.getUid();
        // 客户中心sdk迁移
        CustomerInfoRes customerInfoRes = customerSdk.queryCustomerInfo(CustomerInfoReq.builder().uid(uid).queryAllStatus(true).build());
        if (customerInfoRes == null) {
            throw new CjjClientException(CardErrorConstant.USER_IDCAR_INFO_NOT_EXIST_ERROR_CODE, CardErrorConstant.USER_IDCAR_INFO_NOT_EXIST_ERROR_MSG);
        }
        H5DebitCardBindConfig h5DebitCardBindConfig = debitConfig.getH5DebitCardBindConfig();
        return H5DebitCardQueryPageVo.builder()
                .name(customerInfoRes.getName())
                .idNo(StringUtil.idCardEncrypt(customerInfoRes.getIdentificationNo()))
                .contract(h5DebitCardBindConfig.getContract())
                .supplierConfig(h5DebitCardBindConfig.getSupplierConfig())
                .build();
    }
}
