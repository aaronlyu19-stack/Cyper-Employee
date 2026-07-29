package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.hierarchy.HierarchyRepaymentReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.HierarchyReq;
import cn.caijiajia.accountingoperation.common.req.hierarchy.ListPageReq;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.GetHierarchyTableListResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyOrderResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.HierarchyRepaymentResp;
import cn.caijiajia.accountingoperation.common.resp.hierarchy.PageResultResp;
import cn.caijiajia.accountingoperation.service.hierarchy.HierarchyRepaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description:
 * User: SiYao
 * Date: 2020-10-23
 * Time: 10:27 上午
 *
 * @author liuxinkai
 */
@Api("还款入账顺序接口")
@RestController
@RequestMapping(value = "/hierarchy")
public class HierarchyController {

    @Autowired
    private HierarchyRepaymentService hierarchyRepaymentEntryService;

    /**
     * @param listPageReq 当前页
     * @return PageResultResp
     * @deprecated 分页列表查询接口
     */
    @ApiOperation("分页列表")
    @RequestMapping(value = "/hierarchylistPage", method = RequestMethod.POST)
    public PageResultResp hierarchylistPage(@RequestBody ListPageReq listPageReq) {
        return hierarchyRepaymentEntryService.hierarchylistPage(listPageReq);
    }

    /**
     * deprecated 通过ID查询数据接口
     *
     * @param hierarchyReq
     * @return HierarchyRepaymentEntryReq
     */
    @ApiOperation("通过ID查询")
    @RequestMapping(value = "/hierarchyFindById", method = RequestMethod.POST)
    public HierarchyRepaymentResp hierarchyFindById(@RequestBody HierarchyReq hierarchyReq) {
        return hierarchyRepaymentEntryService.hierarchyFindById(hierarchyReq);
    }

    /**
     * @param hierarchyRepaymentEntryReq
     * @deprecated 添加或更新还款入账顺序数据 接口
     */
    @ApiOperation("添加或更新还款入账顺序数据")
    @RequestMapping(value = "/saveAndUpdateHierarchy", method = RequestMethod.POST)
    public void saveAndUpdate(@RequestBody HierarchyRepaymentReq hierarchyRepaymentEntryReq) {
        hierarchyRepaymentEntryService.saveAndUpdate(hierarchyRepaymentEntryReq);
    }

    /**
     * @param hierarchyReq
     * @deprecated 根据ID删除还款入账顺序数据接口
     */
    @ApiOperation("根据ID删除还款入账顺序数据接口")
    @RequestMapping(value = "/deleteHierarchy", method = RequestMethod.POST)
    public void deleteHierarchy(@RequestBody HierarchyReq hierarchyReq) {
        hierarchyRepaymentEntryService.deleteHierarchy(hierarchyReq);
    }

    /**
     * @param hierarchyReq
     */
    @ApiOperation("根据code查询还款入账顺序数据接口")
    @RequestMapping(value = "/hierarchyFindByCode", method = RequestMethod.POST)
    public HierarchyRepaymentResp hierarchyFindByCode(@RequestBody HierarchyReq hierarchyReq) {
        return hierarchyRepaymentEntryService.hierarchyFindByCode(hierarchyReq);
    }

    /**
     * @return List<HierarchyOrderResp>
     * @deprecated 查询入账顺序列表接口
     */
    @ApiOperation("入账顺序列表")
    @RequestMapping(value = "/hierarchyOrderList", method = RequestMethod.GET)
    public HierarchyOrderResp hierarchyOrderList() {
        return hierarchyRepaymentEntryService.hierarchyOrderList();
    }


    @ApiOperation("启用or停用还款入账顺序")
    @RequestMapping(value = "/disableOrEnable", method = RequestMethod.POST)
    public void disableOrEnable(@RequestBody HierarchyReq hierarchyReq) {
        hierarchyRepaymentEntryService.disableOrEnable(hierarchyReq);
    }

    /**
     * @deprecated 查询还款入账顺序中有效的数据 接口
     */
    @ApiOperation("查询启用中的还款入账顺序数据接口")
    @RequestMapping(value = "/hierarchyTableList", method = RequestMethod.GET)
    public GetHierarchyTableListResp getHierarchyTableList() {

        return hierarchyRepaymentEntryService.hierarchyTableList();
    }

    /**
     * @deprecated 查询还款入账顺序中有效的数据 接口
     */
    @ApiOperation("产品工厂查询还款入账顺序数据接口")
    @RequestMapping(value = "/productHierarchyTableList", method = RequestMethod.GET)
    public GetHierarchyTableListResp getProductHierarchyTableList() {

        return hierarchyRepaymentEntryService.productHierarchyTableList();
    }

}
