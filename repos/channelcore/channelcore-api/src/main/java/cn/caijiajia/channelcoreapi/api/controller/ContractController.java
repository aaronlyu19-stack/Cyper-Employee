package cn.caijiajia.channelcoreapi.api.controller;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.contract.ContractListQueryBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractViewBO;
import cn.caijiajia.channelcoreapi.service.contract.ContractViewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 用于贷前贷后协议预览接口
 *
 * @author 黄士民
 * @date 2025/3/3 11:45
 */
@Slf4j
@Controller("apiContractController")
public class ContractController {

    @Autowired
    private ContractViewService contractViewService;


    /**
     * 协议页面
     *
     * @param channel  渠道
     * @param token    token
     * @param request  请求
     * @param response 响应
     * @return 协议页面
     */
    @GetMapping(value = "/contract/page/{channel}")
    public String getContractListPage(@PathVariable("channel") String channel, @RequestParam("p_t") String token,
                                      HttpServletRequest request, HttpServletResponse response) {
        // 查询协议列表
        ContractListQueryBO contractListQueryBO = contractViewService.contractPageView(channel, token);
        noCache(response);
        request.setAttribute("contractList", contractListQueryBO.getContractInfoBOList());
        request.setAttribute("pageTitle", contractListQueryBO.getContractScene().getDesc());
        return "ftl/contract_list";
    }

    /**
     * 贷前协议预览
     *
     * @param channel  渠道
     * @param token    加密参数
     * @param request  请求
     * @param response 响应
     * @return 预览内容
     */
    @GetMapping(value = "/contract/preLoan/content/{channel}")
    public String preLoanContractPreview(@PathVariable("channel") String channel,
                                         @RequestParam("p_t") String token,
                                         HttpServletRequest request, HttpServletResponse response) {
        ContractViewBO contractViewBO = contractViewService.preLoanContractView(channel, token);
        if (contractViewBO == null || !ResponseEnum.SUCCESS.equals(contractViewBO.getCode())) {
            return "ftl/404";
        }
        // 这是标题
        request.setAttribute("pageTitle", contractViewBO.getPageTitle());
        // 这是协议内容
        request.setAttribute("contractContent", contractViewBO.getContractText());
        noCache(response);
        return "ftl/contract_html";
    }

    /**
     * 贷后协议预览
     *
     * @param channel  渠道
     * @param token    加密参数 输入文件流
     * @param response 响应
     */
    @GetMapping(value = "/contract/postLoan/content/{channel}")
    public String postLoanSignContract(@PathVariable("channel") String channel,
                                       @RequestParam("p_t") String token,
                                       HttpServletRequest request, HttpServletResponse response) {
        final ContractViewBO contractViewBO = contractViewService.postLoanSignContractView(channel, token);
        if (contractViewBO == null || !ResponseEnum.SUCCESS.equals(contractViewBO.getCode())) {
            return "ftl/404";
        }
        // 这是协议内容
        request.setAttribute("contractContent", contractViewBO.getContractText());
        noCache(response);
        return "ftl/contract_pdf";
    }

    /**
     * 贷后协议预览-图片
     *
     * @param channel  渠道
     * @param token    加密参数 输入文件流
     * @param response 响应
     */
    @GetMapping(value = "/contract/postLoan/pic/content/{channel}")
    public String postLoanSignContractPic(@PathVariable("channel") String channel,
                                          @RequestParam("p_t") String token,
                                          HttpServletRequest request, HttpServletResponse response) {
        final ContractViewBO contractViewBO = contractViewService.postLoanSignContractPictView(channel, token);
        if (contractViewBO == null || !ResponseEnum.SUCCESS.equals(contractViewBO.getCode())) {
            return "ftl/404";
        }
        // 这是协议内容
        request.setAttribute("base64Images", contractViewBO.getBase64Images());
        noCache(response);
        return "ftl/contract_pic";
    }

    /**
     * 贷后协议预览-pdf
     *
     * @param channel  渠道
     * @param token    加密参数 输入文件流
     * @param response 响应
     */
    @GetMapping(value = "/contract/postLoan/pdf/content/{channel}")
    public void postLoanSignContractPdf(@PathVariable("channel") String channel,
                                        @RequestParam("p_t") String token,
                                        HttpServletResponse response) {
        contractViewService.postLoanSignContractPdfView(channel, token, response);
    }

    /**
     * 响应头设置
     *
     * @param response 响应
     */
    private void noCache(HttpServletResponse response) {
        // 无指示浏览器不要缓存页面内容。
        response.setHeader("Cache-control", "no-cache, max-age=0, must-revalidate, no-store");
        // 用于兼容HTTP 1.0的缓存控制机制
        response.setHeader("Pragma", "no-cache");
        // 设置Expires头为0，表示资源已过期，浏览器不应缓存
        response.setDateHeader("Expires", 0);
        // 指定响应内容类型为HTML文档，字符集为UTF-8。
        response.setContentType("text/html;charset=utf-8");
    }

}
