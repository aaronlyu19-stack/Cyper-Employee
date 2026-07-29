package cn.caijiajia.customercenter.sdk;

import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.feignclient.CustomerSupplementFeignClient;
import cn.caijiajia.personas.common.bo.SupplementInfoBo;
import cn.caijiajia.personas.common.req.UserSupplementInfoReq;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 客户补件接口
 *
 * @author 黄士民
 * @date 2024/7/29 17:33
 */
@Component
@Slf4j
public class CustomerSupplementFeignClientProxy {

    @Autowired
    private CustomerSupplementFeignClient customerSupplementFeignClient;

    /**
     * 查询补件信息V2接口，和V1接口区别在于将参数封装成了一个对象
     *
     * @param req 请求参数
     * @return 补件信息
     */
    public List<SupplementInfoBo> querySupplementInfoV2(UserSupplementInfoReq req) {
        return querySupplementInfoV2FromCC(req);
    }

    /**
     * 从新客户中心获取补件信息
     *
     * @param req 获取补件信息请求参数
     * @return 补件信息
     */
    private List<SupplementInfoBo> querySupplementInfoV2FromCC(UserSupplementInfoReq req) {
        CustomerSupplementQueryReq customerSupplementQueryReq = new CustomerSupplementQueryReq();
        BeanUtils.copyProperties(req, customerSupplementQueryReq);
        ResponseData<List<CustomerSupplementDto>> supplementInfoResult = customerSupplementFeignClient.querySupplementInfoV2(customerSupplementQueryReq);
        List<CustomerSupplementDto> customerSupplementDtoList = ProxyHelper.analysisCcResp(supplementInfoResult);
        if (CollectionUtils.isEmpty(customerSupplementDtoList)) {
            return Lists.newArrayList();
        }
        return PersonasRespConvertUtil.convertSupplementInfoList(customerSupplementDtoList);
    }

    /**
     * 查询补件信息
     *
     * @param uid      用户uid
     * @param type     类型
     * @param scene    场景
     * @param secScene 子场景
     * @return 补件信息
     */
    public List<SupplementInfoBo> querySupplementInfo(String uid, String type, String scene, String secScene) {
        return querySupplementInfoFromCC(uid, type, scene, secScene);
    }

    /**
     * 从新客户中心获取补件信息
     *
     * @param uid      用户uid
     * @param type     类型
     * @param scene    场景
     * @param secScene 子场景
     * @return 补件信息
     */
    private List<SupplementInfoBo> querySupplementInfoFromCC(String uid, String type, String scene, String secScene) {
        ResponseData<List<CustomerSupplementDto>> supplementInfoResult = customerSupplementFeignClient.querySupplementInfo(uid, type, scene, secScene);
        List<CustomerSupplementDto> customerSupplementDtoList = ProxyHelper.analysisCcResp(supplementInfoResult);
        if (CollectionUtils.isEmpty(customerSupplementDtoList)) {
            return Lists.newArrayList();
        }
        return PersonasRespConvertUtil.convertSupplementInfoList(customerSupplementDtoList);
    }

    /**
     * 提交客户补件信息
     *
     * @param customerSupplementDto 客户补件请求参数
     * @return 返回true/false
     */
    public ResponseData<Boolean> submitSupplementData(CustomerSupplementDto customerSupplementDto) {
        return customerSupplementFeignClient.submitSupplementData(customerSupplementDto);
    }

    /**
     * 更新补件信息
     *
     * @param supplementReq 补件信息请求
     * @return 修改结果
     */
    public ResponseData<Boolean> updateSupplementData(CustomerSupplementDto supplementReq) {
        return customerSupplementFeignClient.updateSupplementData(supplementReq);
    }

}
