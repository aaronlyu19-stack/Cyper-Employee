package cn.caijiajia.customercenter.feignclient;

import cn.caijiajia.customercenter.base.ServiceConstant;
import cn.caijiajia.customercenter.base.req.CustomerSupplementDto;
import cn.caijiajia.customercenter.base.req.CustomerSupplementQueryReq;
import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户补件接口
 *
 * @author 黄士民
 * @date 2024/7/27 14:16
 */
@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface CustomerSupplementFeignClient {

    /**
     * 提交补件信息
     *
     * @param supplementReq 补件信息请求
     * @return 结果
     */
    @PostMapping(value = "/customer/supplement")
    ResponseData<Boolean> submitSupplementData(@RequestBody @Valid CustomerSupplementDto supplementReq);

    /**
     * 更新补件信息
     *
     * @param supplementReq 补件信息请求
     * @return 修改结果
     */
    @PutMapping(value = "/customer/supplement")
    ResponseData<Boolean> updateSupplementData(@RequestBody @Valid CustomerSupplementDto supplementReq);

    /**
     * 查询补件信息
     *
     * @param uid  用户ID
     * @param type 补件类型
     * @return 补件信息列表
     */
    @GetMapping(value = "/customer/supplement")
    ResponseData<List<CustomerSupplementDto>> querySupplementInfo(@RequestParam("uid") String uid,
                                                                  @RequestParam(value = "type", required = false) String type,
                                                                  @RequestParam(value = "scene", required = false) String scene,
                                                                  @RequestParam(value = "secScene", required = false) String secScene);

    /**
     * 查询补件信息V2
     *
     * @param req 补件信息查询请求
     * @return 补件信息列表
     */
    @PostMapping(value = "/customer/supplement/v2")
    ResponseData<List<CustomerSupplementDto>> querySupplementInfoV2(@RequestBody @Valid CustomerSupplementQueryReq req);
}
