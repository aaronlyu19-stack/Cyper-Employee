package cn.caijiajia.customercenter.operation.controller;

import cn.caijiajia.customercenter.base.resp.base.ResponseData;
import cn.caijiajia.customercenter.base.util.ResponseUtil;
import cn.caijiajia.customercenter.operation.bo.QueryTreeBo;
import cn.caijiajia.customercenter.operation.service.CustomerViewService;
import cn.caijiajia.customeroperation.common.req.MainInfoViewChangeLogReq;
import cn.caijiajia.customeroperation.common.resp.CustomerChangeLogResp;
import cn.caijiajia.customeroperation.common.resp.CustomerInfoMaskResp;
import cn.caijiajia.customeroperation.common.resp.CustomerMainInfoViewResp;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 功能描述：客户中心视图
 *
 * @author 刘豪
 * @date 2024/6/20 19:29
 */
@Api(tags = "【运营系统】视图详情接口")
@RestController
@RequestMapping("/operation/views")
public class ViewDetailController {

    @Resource
    private CustomerViewService customerViewService;

    /**
     * 查询客户主信息视图。
     * 通过此接口，可以查询客户的主信息视图，支持多种查询条件，如UID、登录手机号、客户编号、证件号码等。
     * 默认证件类型为身份证，如果未指定证件类型。
     *
     * @param uid             用户UID，可选查询条件。
     * @param loginMobile     登录手机号，可选查询条件。
     * @param customerNo      客户编号，可选查询条件。
     * @param certificateNo   证件号码，可选查询条件。
     * @param certificateType 证件类型，可选查询条件，默认为身份证。
     * @return 返回查询到的客户主信息视图列表。
     */
    @GetMapping("/maininfo")
    @ApiOperation("客户信息视图九要素")
    public ResponseData<List<CustomerMainInfoViewResp>> queryMainInfoView(@RequestParam(required = false) String uid,
                                                                          @RequestParam(required = false) String loginMobile,
                                                                          @RequestParam(required = false) String customerNo,
                                                                          @RequestParam(required = false) String certificateNo,
                                                                          @RequestParam(required = false,
                                                                                  defaultValue = "身份证") String certificateType) {
        return ResponseUtil.success(customerViewService.queryCustomerMainInfoView(uid, loginMobile,
                customerNo,
                certificateNo, certificateType,"idcard"));

    }

    /**
     * 查询客户信息视图。
     * 通过此接口，可以查询客户的主信息视图，支持多种查询条件，如UID、登录手机号、客户编号、证件号码等。
     * 默认证件类型为身份证
     *
     * @param uid             用户UID，可选查询条件。
     * @param loginMobile     登录手机号，可选查询条件。
     * @param customerNo      客户编号，可选查询条件。
     * @param certificateNo   证件号码，可选查询条件。
     * @param certificateType 证件类型，可选查询条件，默认为身份证。
     * @param viewType        视图类型，可选查询条件，默认为 身份证idcard, 卡信息card, 地址信息 address,联系人 contact, 基本信息 basic
     * @return 返回查询到的客户主信息视图列表。
     */
    @GetMapping("/view")
    @ApiOperation("客户信息视图")
    public ResponseData<List<CustomerMainInfoViewResp>> queryMainInfoView(@RequestParam(required = false) String uid,
                                                                          @RequestParam(required = false) String loginMobile,
                                                                          @RequestParam(required = false) String customerNo,
                                                                          @RequestParam(required = false) String certificateNo,
                                                                          @RequestParam(required = false,
                                                                                  defaultValue = "idcard") String viewType,
                                                                          @RequestParam(required = false,
                                                                                  defaultValue = "身份证") String certificateType) {

        return ResponseUtil.success(customerViewService.queryCustomerMainInfoView(uid, loginMobile,
                customerNo,
                certificateNo, certificateType, viewType));

    }

    /**
     * 查询客户脱敏信息。
     * 通过此接口，可以查询客户的主信息视图，支持多种查询条件，如UID、登录手机号、客户编号、证件号码等。
     * 默认证件类型为身份证，如果未指定证件类型。
     *
     * @param uid             用户UID，可选查询条件。
     * @param loginMobile     登录手机号，可选查询条件。
     * @param customerNo      客户编号，可选查询条件。
     * @param certificateNo   证件号码，可选查询条件。
     * @param certificateType 证件类型，可选查询条件，默认为身份证。
     * @return 返回查询到的客户脱敏信息
     */
    @GetMapping("/customer/mask")
    @ApiOperation("查询客户信息脱敏处理")
    public ResponseData<CustomerInfoMaskResp> queryCustomerInfoMask(@RequestParam(required = false) String uid,
                                                                    @RequestParam(required = false) String loginMobile,
                                                                    @RequestParam(required = false) String customerNo,
                                                                    @RequestParam(required = false) String certificateNo,
                                                                    @RequestParam(required = false,
                                                                                  defaultValue = "身份证") String certificateType) {
        return ResponseUtil.success(customerViewService.queryCustomerMask(uid, loginMobile,
                customerNo,
                certificateNo, certificateType));

    }

    /**
     * 获取主信息枚举类型
     * <p>
     * 该方法通过GET请求映射到"/maininfo/enumType"路径，用于获取客户信息视图变更类型的枚举数据。
     * 返回的数据封装在ResponseData对象中，包含一个QueryTreeBo类型的对象。
     *
     * @return ResponseData<QueryTreeBo> - 包含客户信息视图变更类型枚举数据的响应对象。
     */
    @GetMapping("/maininfo/enumType")
    @ApiOperation("客户信息视图变更类型")
    public ResponseData<QueryTreeBo> mainInfoEnumType() {
        return ResponseUtil.success(customerViewService.getMainInfoEnumType());
    }

    /**
     * 查询主信息变更日志
     *
     * @param mainInfoViewChangeLogReq 查询请求对象，包含查询条件。
     * @return 返回查询结果的响应对象，其中包含分页信息和变更日志响应信息。
     * @ApiOperation 注解用于说明该接口的功能，此处表示进行客户信息视图变更查询。
     */
    @GetMapping("/maininfo/changelogs")
    @ApiOperation("客户信息视图变更查询")
    public ResponseData<CustomerPageInfo<CustomerChangeLogResp>> mainInfoChangeLogs(MainInfoViewChangeLogReq mainInfoViewChangeLogReq) {
        return ResponseUtil.success(customerViewService.mainInfoChangeLogs(mainInfoViewChangeLogReq));
    }

}
